import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.security.MessageDigest;

public class BanqueServiceImpl extends UnicastRemoteObject implements IBanqueService {

    private Connection connexion;

    // CONNECTION
    public BanqueServiceImpl() throws RemoteException {
        String url = "jdbc:sqlserver://localhost:1433;" +
                "databaseName=banque_db;" +
                "integratedSecurity=true;" +
                "encrypt=true;" +
                "trustServerCertificate=true";
        try {
            connexion = DriverManager.getConnection(url);
            System.out.println("Connected to database.");
        } catch (Exception e) {
            System.err.println(" DB Connection Error: " + e.getMessage());
            e.printStackTrace();
        }
    }


    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Hashing error", e);
        }
    }


    //Log a transaction into TRANSACTION table

    private void logTransaction(String numeroCompte, String typeOp, double montant, String compteDest)
            throws SQLException {
        String sql = "INSERT INTO TRANSACTIONN " +
                "(numero_compte, type_op, montant, date_op, compte_dest) " +
                "VALUES (?, ?, ?, ?, ?)";
        PreparedStatement ps = connexion.prepareStatement(sql);
        ps.setString(1, numeroCompte);
        ps.setString(2, typeOp);
        ps.setDouble(3, montant);
        ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
        ps.setString(5, compteDest);
        ps.executeUpdate();
        ps.close();
    }


    // 1. AUTHENTIFIER

    @Override
    public boolean authentifier(String login, String motDePasse)
            throws RemoteException {
        try {
            String sql = "SELECT mot_de_passe FROM UTILISATEUR WHERE login = ?";
            PreparedStatement ps = connexion.prepareStatement(sql);
            ps.setString(1, login);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                return false; // login not found
            }

            String storedHash = rs.getString(1);
            String inputHash  = hashPassword(motDePasse);

            ps.close();
            return storedHash.equals(inputHash);

        } catch (SQLException e) {
            throw new RemoteException("Erreur authentification: " + e.getMessage());
        }
    }


    // 2. CONSULTER SOLDE

    @Override
    public double consulterSolde(String numeroCompte) throws RemoteException {
        try {
            String sql = "SELECT solde FROM COMPTE WHERE numero_compte = ? AND actif = 1";
            PreparedStatement ps = connexion.prepareStatement(sql);
            ps.setString(1, numeroCompte);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                // Account does not exist
                throw new RemoteException("Compte introuvable: " + numeroCompte);
            }

            double solde = rs.getDouble(1);
            ps.close();
            return solde;

        } catch (SQLException e) {
            throw new RemoteException("Erreur consulterSolde: " + e.getMessage());
        }
    }


    // 3. DEPOSER
    @Override
    public boolean deposer(String numeroCompte, double montant)
            throws RemoteException {
        if (montant <= 0) {
            throw new RemoteException("Le montant doit être positif.");
        }

        try {

            String sql = "UPDATE COMPTE SET solde = solde + ? " +
                    "WHERE numero_compte = ? AND actif = 1";
            PreparedStatement ps = connexion.prepareStatement(sql);
            ps.setDouble(1, montant);
            ps.setString(2, numeroCompte);

            int rows = ps.executeUpdate();
            ps.close();

            if (rows == 0) {
                throw new RemoteException("Compte introuvable: " + numeroCompte);
            }


            logTransaction(numeroCompte, "DEPOT", montant, null);
            return true;

        } catch (SQLException e) {
            throw new RemoteException("Erreur deposer: " + e.getMessage());
        }
    }

    // 4. RETIRER
    @Override
    public boolean retirer(String numeroCompte, double montant)
            throws RemoteException {
        if (montant <= 0) {
            throw new RemoteException("Le montant doit être positif.");
        }

        try {
            // First check current balance
            double soldeActuel = consulterSolde(numeroCompte);

            if (soldeActuel < montant) {
                throw new RemoteException("Solde insuffisant. Solde actuel: " + soldeActuel);
            }


            String sql = "UPDATE COMPTE SET solde = solde - ? " +
                    "WHERE numero_compte = ? AND actif = 1";
            PreparedStatement ps = connexion.prepareStatement(sql);
            ps.setDouble(1, montant);
            ps.setString(2, numeroCompte);

            int rows = ps.executeUpdate();
            ps.close();

            if (rows == 0) {
                throw new RemoteException("Compte introuvable: " + numeroCompte);
            }

            // Log the operation
            logTransaction(numeroCompte, "RETRAIT", montant, null);
            return true;

        } catch (SQLException e) {
            throw new RemoteException("Erreur retirer: " + e.getMessage());
        }
    }


    // 5. VIREMENT
    @Override
    public boolean virement(String compteSource, String compteDest, double montant)
            throws RemoteException {
        if (montant <= 0) {
            throw new RemoteException("Le montant doit être positif.");
        }

        try {

            connexion.setAutoCommit(false);

            // Check source balance
            double soldeSource = consulterSolde(compteSource);
            if (soldeSource < montant) {
                connexion.rollback();
                connexion.setAutoCommit(true);
                throw new RemoteException("Solde insuffisant pour le virement.");
            }

            // Debit source account
            String sqlDebit = "UPDATE COMPTE SET solde = solde - ? " +
                    "WHERE numero_compte = ? AND actif = 1";
            PreparedStatement psDebit = connexion.prepareStatement(sqlDebit);
            psDebit.setDouble(1, montant);
            psDebit.setString(2, compteSource);
            int rowsDebit = psDebit.executeUpdate();
            psDebit.close();

            // Credit destination account
            String sqlCredit = "UPDATE COMPTE SET solde = solde + ? " +
                    "WHERE numero_compte = ? AND actif = 1";
            PreparedStatement psCredit = connexion.prepareStatement(sqlCredit);
            psCredit.setDouble(1, montant);
            psCredit.setString(2, compteDest);
            int rowsCredit = psCredit.executeUpdate();
            psCredit.close();

            if (rowsDebit == 0 || rowsCredit == 0) {
                // One account not found — cancel everything
                connexion.rollback();
                connexion.setAutoCommit(true);
                throw new RemoteException("Un des comptes est introuvable.");
            }

            // Log for source account
            logTransaction(compteSource, "VIREMENT", montant, compteDest);
            // Log for destination account
            logTransaction(compteDest, "VIREMENT", montant, compteSource);


            connexion.commit();
            connexion.setAutoCommit(true);
            return true;

        } catch (SQLException e) {
            try {
                connexion.rollback();
                connexion.setAutoCommit(true);
            } catch (SQLException ignored) {}
            throw new RemoteException("Erreur virement: " + e.getMessage());
        }
    }


    // 6. GET HISTORIQUE
    @Override
    public List<Transaction> getHistorique(String numeroCompte)
            throws RemoteException {
        List<Transaction> liste = new ArrayList<>();

        try {
            String sql = "SELECT id_transaction, numero_compte, type_op, " +
                    "montant, date_op, compte_dest " +
                    "FROM TRANSACTIONN " +
                    "WHERE numero_compte = ? " +
                    "ORDER BY date_op DESC";
            PreparedStatement ps = connexion.prepareStatement(sql);
            ps.setString(1, numeroCompte);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Transaction t = new Transaction(
                        rs.getInt("id_transaction"),
                        rs.getString("numero_compte"),
                        rs.getString("type_op"),
                        rs.getDouble("montant"),
                        rs.getTimestamp("date_op").toLocalDateTime(),
                        rs.getString("compte_dest") // can be null
                );
                liste.add(t);
            }

            ps.close();
            return liste;

        } catch (SQLException e) {
            throw new RemoteException("Erreur getHistorique: " + e.getMessage());
        }
    }


    // 7. CREER COMPTE
    @Override
    public boolean creerCompte(String titulaire, double soldeInitial)
            throws RemoteException {
        try {
            // Generate account number: CPT + timestamp
            String numeroCompte = "CPT" + System.currentTimeMillis();

            String sql = "INSERT INTO COMPTE " +
                    "(numero_compte, id_utilisateur, solde, date_creation, actif) " +
                    "VALUES (?, ?, ?, GETDATE(), 1)";
            PreparedStatement ps = connexion.prepareStatement(sql);
            ps.setString(1, numeroCompte);
            ps.setString(2, titulaire); // titulaire = id_utilisateur here
            ps.setDouble(3, soldeInitial);

            int rows = ps.executeUpdate();
            ps.close();
            return rows > 0;

        } catch (SQLException e) {
            throw new RemoteException("Erreur creerCompte: " + e.getMessage());
        }
    }


    // 8. SUPPRIMER COMPTE
    @Override
    public boolean supprimerCompte(String numeroCompte) throws RemoteException {
        try {
            // Soft delete — just set actif = 0, never delete real data
            String sql = "UPDATE COMPTE SET actif = 0 " +
                    "WHERE numero_compte = ?";
            PreparedStatement ps = connexion.prepareStatement(sql);
            ps.setString(1, numeroCompte);

            int rows = ps.executeUpdate();
            ps.close();

            if (rows == 0) {
                throw new RemoteException("Compte introuvable: " + numeroCompte);
            }

            return true;

        } catch (SQLException e) {
            throw new RemoteException("Erreur supprimerCompte: " + e.getMessage());
        }
    }


    // 9. LISTER COMPTES
    @Override
    public List<Compte> listerComptes() throws RemoteException {
        List<Compte> liste = new ArrayList<>();

        try {
            String sql = "SELECT numero_compte, id_utilisateur, " +
                    "solde, date_creation, actif " +
                    "FROM COMPTE WHERE actif = 1";
            PreparedStatement ps = connexion.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Compte c = new Compte(
                        rs.getString("numero_compte"),
                        rs.getInt("id_utilisateur"),
                        rs.getDouble("solde"),
                        rs.getDate("date_creation").toLocalDate(),
                        rs.getBoolean("actif")
                );
                liste.add(c);
            }

            ps.close();
            return liste;

        } catch (SQLException e) {
            throw new RemoteException("Erreur listerComptes: " + e.getMessage());
        }
    }
}