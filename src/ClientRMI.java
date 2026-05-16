import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Scanner;

public class ClientRMI {

    // Single instance — shared across the whole app
    private static ClientRMI instance;
    private IBanqueService service;
    private boolean connected = false;

    // Private constructor — use getInstance() instead
    private ClientRMI() {}

    // Get the single shared instance
    public static ClientRMI getInstance() {
        if (instance == null) {
            instance = new ClientRMI();
        }
        return instance;
    }

    // Connect to the RMI server
    public void connect(String host) throws Exception {
        try {
            Registry registry = LocateRegistry.getRegistry(host, 1099);
            service = (IBanqueService) registry.lookup("BanqueService");
            connected = true;
            System.out.println("Connected to RMI server at " + host);
        } catch (Exception e) {
            connected = false;
            System.err.println("Failed to connect: " + e.getMessage());
            throw e;
        }
    }

    // Get the service — used by every controller
    public IBanqueService getService() throws Exception {
        if (service == null || !connected) {
            throw new Exception("Non connecté au serveur RMI.");
        }
        return service;
    }

    // Check connection status
    public boolean isConnected() {
        return connected;
    }

    // Disconnect cleanly
    public void disconnect() {
        service = null;
        connected = false;
        System.out.println("Disconnected from RMI server.");
    }

    // ==================== MAIN ====================

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ClientRMI client = ClientRMI.getInstance();

        System.out.println("===================================");
        System.out.println("     CLIENT BANQUE RMI");
        System.out.println("===================================");

        // --- Connection ---
        System.out.print("Entrez l'adresse du serveur (ex: localhost): ");
        String host = sc.nextLine().trim();
        if (host.isEmpty()) host = "localhost";

        try {
            client.connect(host);
        } catch (Exception e) {
            System.err.println("Connexion impossible. Arrêt du client.");
            return;
        }

        // --- Authentication ---
        boolean auth = false;
        while (!auth) {
            System.out.print("Login: ");
            String login = sc.nextLine();
            System.out.print("Mot de passe: ");
            String mdp = sc.nextLine();

            try {
                IBanqueService srv = client.getService();
                auth = srv.authentifier(login, mdp);
                if (auth) {
                    System.out.println("Authentification réussie !");
                } else {
                    System.out.println("Login ou mot de passe incorrect.");
                }
            } catch (RemoteException e) {
                System.err.println("Erreur: " + e.getMessage());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // --- Main Menu ---
        boolean running = true;
        while (running) {
            System.out.println("\n----------- MENU -----------");
            System.out.println("1. Consulter solde");
            System.out.println("2. Déposer");
            System.out.println("3. Retirer");
            System.out.println("4. Virement");
            System.out.println("5. Historique des transactions");
            System.out.println("6. Lister les comptes");
            System.out.println("7. Créer un compte");
            System.out.println("8. Supprimer un compte");
            System.out.println("0. Quitter");
            System.out.print("Choix: ");

            String choix = sc.nextLine();

            try {
                IBanqueService srv = client.getService();

                switch (choix) {
                    case "1": // Consulter solde
                        System.out.print("Numéro de compte: ");
                        String nc = sc.nextLine();
                        double solde = srv.consulterSolde(nc);
                        System.out.println("Solde actuel: " + solde + " DH");
                        break;

                    case "2": // Déposer
                        System.out.print("Numéro de compte: ");
                        String ncDep = sc.nextLine();
                        System.out.print("Montant à déposer: ");
                        double montantDep = Double.parseDouble(sc.nextLine());
                        if (srv.deposer(ncDep, montantDep)) {
                            System.out.println("Dépôt effectué avec succès.");
                        }
                        break;

                    case "3": // Retirer
                        System.out.print("Numéro de compte: ");
                        String ncRet = sc.nextLine();
                        System.out.print("Montant à retirer: ");
                        double montantRet = Double.parseDouble(sc.nextLine());
                        if (srv.retirer(ncRet, montantRet)) {
                            System.out.println("Retrait effectué avec succès.");
                        }
                        break;

                    case "4": // Virement
                        System.out.print("Compte source: ");
                        String src = sc.nextLine();
                        System.out.print("Compte destination: ");
                        String dest = sc.nextLine();
                        System.out.print("Montant: ");
                        double montantVir = Double.parseDouble(sc.nextLine());
                        if (srv.virement(src, dest, montantVir)) {
                            System.out.println("Virement effectué avec succès.");
                        }
                        break;

                    case "5": // Historique
                        System.out.print("Numéro de compte: ");
                        String ncHist = sc.nextLine();
                        List<Transaction> historique = srv.getHistorique(ncHist);
                        System.out.println("----- Historique -----");
                        if (historique.isEmpty()) {
                            System.out.println("Aucune transaction trouvée.");
                        } else {
                            for (Transaction t : historique) {
                                System.out.println(
                                        "[" + t.getDateOp() + "] " +
                                                t.getTypeOp() + " | " +
                                                t.getMontant() + " DH" +
                                                (t.getCompteDest() != null ? " -> " + t.getCompteDest() : "")
                                );
                            }
                        }
                        break;

                    case "6": // Lister comptes
                        List<Compte> comptes = srv.listerComptes();
                        System.out.println("----- Liste des comptes actifs -----");
                        if (comptes.isEmpty()) {
                            System.out.println("Aucun compte trouvé.");
                        } else {
                            for (Compte c : comptes) {
                                System.out.println(
                                        c.getNumeroCompte() + " | " +
                                                "UserID: " + c.getIdUtilisateur() + " | " +
                                                "Solde: " + c.getSolde() + " DH | " +
                                                "Créé le: " + c.getDateCreation()
                                );
                            }
                        }
                        break;

                    case "7": // Créer compte
                        System.out.print("ID du titulaire (utilisateur): ");
                        String titulaire = sc.nextLine();
                        System.out.print("Solde initial: ");
                        double soldeInit = Double.parseDouble(sc.nextLine());
                        if (srv.creerCompte(titulaire, soldeInit)) {
                            System.out.println("Compte créé avec succès.");
                        }
                        break;

                    case "8": // Supprimer compte
                        System.out.print("Numéro de compte à supprimer: ");
                        String ncSup = sc.nextLine();
                        if (srv.supprimerCompte(ncSup)) {
                            System.out.println("Compte désactivé avec succès.");
                        }
                        break;

                    case "0": // Quitter
                        running = false;
                        break;

                    default:
                        System.out.println("Choix invalide.");
                }

            } catch (NumberFormatException e) {
                System.err.println("Montant invalide.");
            } catch (RemoteException e) {
                System.err.println("Erreur RMI: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("Erreur: " + e.getMessage());
            }
        }

        client.disconnect();
        System.out.println("Au revoir !");
        sc.close();
    }
}