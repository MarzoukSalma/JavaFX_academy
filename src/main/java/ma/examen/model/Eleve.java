package ma.examen.model;

public class Eleve {
    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String matricule;

    // Relation Many-to-One : Un élève appartient à une Filière
    private Filiere filiere;
    // Pour simplifier l'insert si on a que l'ID, on peut ajouter int filiereId,
    // mais garder l'objet Filiere est plus "Objet".

    public Eleve() {
    }

    public Eleve(int id, String nom, String prenom, String email, String matricule, Filiere filiere) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.matricule = matricule;
        this.filiere = filiere;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }

    public Filiere getFiliere() { return filiere; }
    public void setFiliere(Filiere filiere) { this.filiere = filiere; }

    @Override
    public String toString() {
        return nom + " " + prenom;
    }
}