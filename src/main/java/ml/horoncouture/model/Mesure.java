
package ml.horoncouture.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Mesure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sexe;
    private String typeVetement;
    private LocalDate dateMesure;

    @ManyToOne
    private Client client;

    @OneToMany(
        mappedBy = "mesure",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<MesureValeur> valeurs = new ArrayList<>();

    public Mesure() {
    }

    public Long getId() {
        return id;
    }

    public String getSexe() {
        return sexe;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
    }

    public String getTypeVetement() {
        return typeVetement;
    }

    public void setTypeVetement(String typeVetement) {
        this.typeVetement = typeVetement;
    }

    public LocalDate getDateMesure() {
        return dateMesure;
    }

    public void setDateMesure(LocalDate dateMesure) {
        this.dateMesure = dateMesure;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public List<MesureValeur> getValeurs() {
        return valeurs;
    }

    public void setValeurs(List<MesureValeur> valeurs) {
        this.valeurs = valeurs;
    }
}
