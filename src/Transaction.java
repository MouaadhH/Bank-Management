import java.io.Serializable;
import java.time.LocalDateTime;

public class Transaction implements Serializable {

    private int idTransaction;
    private String numeroCompte;
    private String typeOp;
    private double montant;
    private LocalDateTime dateOp;
    private String compteDest;

    public Transaction(int idTransaction, String numeroCompte, String typeOp,
                       double montant, LocalDateTime dateOp, String compteDest) {
        this.idTransaction = idTransaction;
        this.numeroCompte = numeroCompte;
        this.typeOp = typeOp;
        this.montant = montant;
        this.dateOp = dateOp;
        this.compteDest = compteDest;
    }

    // Getters
    public int getIdTransaction() { return idTransaction; }
    public String getNumeroCompte() { return numeroCompte; }
    public String getTypeOp() { return typeOp; }
    public double getMontant() { return montant; }
    public LocalDateTime getDateOp() { return dateOp; }
    public String getCompteDest() { return compteDest; }

    // Setters
    public void setIdTransaction(int idTransaction) { this.idTransaction = idTransaction; }
    public void setNumeroCompte(String numeroCompte) { this.numeroCompte = numeroCompte; }
    public void setTypeOp(String typeOp) { this.typeOp = typeOp; }
    public void setMontant(double montant) { this.montant = montant; }
    public void setDateOp(LocalDateTime dateOp) { this.dateOp = dateOp; }
    public void setCompteDest(String compteDest) { this.compteDest = compteDest; }
}