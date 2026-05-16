import java.io.Serializable;
import java.time.LocalDate;

public class Compte implements Serializable {

    private String numeroCompte;
    private int idUtilisateur;
    private double solde;
    private LocalDate dateCreation;
    private boolean actif;

    public Compte(String numeroCompte, int idUtilisateur, double solde,
                  LocalDate dateCreation, boolean actif) {
        this.numeroCompte = numeroCompte;
        this.idUtilisateur = idUtilisateur;
        this.solde = solde;
        this.dateCreation = dateCreation;
        this.actif = actif;
    }

    // Getters
    public String getNumeroCompte() { return numeroCompte; }
    public int getIdUtilisateur() { return idUtilisateur; }
    public double getSolde() { return solde; }
    public LocalDate getDateCreation() { return dateCreation; }
    public boolean isActif() { return actif; }

    // Setters
    public void setNumeroCompte(String numeroCompte) { this.numeroCompte = numeroCompte; }
    public void setIdUtilisateur(int idUtilisateur) { this.idUtilisateur = idUtilisateur; }
    public void setSolde(double solde) { this.solde = solde; }
    public void setDateCreation(LocalDate dateCreation) { this.dateCreation = dateCreation; }
    public void setActif(boolean actif) { this.actif = actif; }
}