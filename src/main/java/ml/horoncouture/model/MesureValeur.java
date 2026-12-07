
package ml.horoncouture.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class MesureValeur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomMesure;
    private Double valeurCm;

    @ManyToOne
    private Mesure mesure;

    public MesureValeur() {
    }

    public Long getId() {
        return id;
    }

    public String getNomMesure() {
        return nomMesure;
    }

    public void setNomMesure(String nomMesure) {
        this.nomMesure = nomMesure;
    }

    public Double getValeurCm() {
        return valeurCm;
    }

    public void setValeurCm(Double valeurCm) {
        this.valeurCm = valeurCm;
    }

    public Mesure getMesure() {
        return mesure;
    }

    public void setMesure(Mesure mesure) {
        this.mesure = mesure;
    }
}
