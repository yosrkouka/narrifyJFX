package models;

public class User {
    private int id;
    private String nom;
    private String Lastname;

    private String mdp;
    private String numTel;
    private String adr;
    private String pdp;

    // Constructors
    public User() {}

    public User(int id, String nom, String Lastname, String email, String mdp, String numTel, String adr, String pdp) {
        this.id = id;
        this.nom = nom;
        this.Lastname = Lastname;

        this.mdp = mdp;
        this.numTel = numTel;
        this.adr = adr;
        this.pdp = pdp;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getLastname() {
        return Lastname;
    }
    public void setLastname(String Lastname) {
        this.Lastname = Lastname;
    }



    public String getMdp() {
        return mdp;
    }

    public void setMdp(String mdp) {
        this.mdp = mdp;
    }

    public String getNumTel() {
        return numTel;
    }

    public void setNumTel(String numTel) {
        this.numTel = numTel;
    }

    public String getAdr() {
        return adr;
    }

    public void setAdr(String adr) {
        this.adr = adr;
    }

    public String getPdp() {
        return pdp;
    }

    public void setPdp(String pdp) {
        this.pdp = pdp;
    }

    @Override
    public String toString() {
        return nom + " " + Lastname ;
    }
}
