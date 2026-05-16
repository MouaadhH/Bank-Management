import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServeurPrincipal {
    public static void main(String[] args) {
        try {
            BanqueServiceImpl service = new BanqueServiceImpl();

            Registry registry = LocateRegistry.createRegistry(1099);

            registry.rebind("BanqueService", service);

            System.out.println("Serveur RMI démarré sur le port 1099...");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}