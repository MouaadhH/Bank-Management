import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IBanqueService extends Remote {
    // Authentification
    boolean authentifier(String login, String motDePasse) throws RemoteException;
    // Opérations sur les comptes
    double consulterSolde(String numeroCompte) throws RemoteException;
    boolean deposer(String numeroCompte, double montant) throws RemoteException;
    boolean retirer(String numeroCompte, double montant) throws RemoteException;
    boolean virement(String compteSource, String compteDest,
                     double montant) throws RemoteException;
    // Historique
    List getHistorique(String numeroCompte) throws RemoteException;
    // Gestion des comptes (admin)
    boolean creerCompte(String titulaire, double soldeInitial) throws RemoteException;
    boolean supprimerCompte(String numeroCompte) throws RemoteException;
    List listerComptes() throws RemoteException;
}