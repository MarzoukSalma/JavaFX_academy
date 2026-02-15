package ma.examen.model;

public class Filiere {
    private int id;
    private String code;
    private String nom; // Correspond à "nom" dans le diagramme PDF (parfois appelé intitule)

    public Filiere() {
    }

    public Filiere(int id, String code, String nom) {
        this.id = id;
        this.code = code;
        this.nom = nom;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    // Crucial pour l'affichage dans les ComboBox JavaFX !
    @Override
    public String toString() {
        return this.nom; // Affiche juste le nom (ex: "Génie Informatique")
    }
}