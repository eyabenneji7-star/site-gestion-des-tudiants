package tn.fstsbz.scolarite.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "notes", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"etudiant_id", "matiere_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Note {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "etudiant_id")
    private Utilisateur etudiant;

    @ManyToOne(optional = false)
    @JoinColumn(name = "matiere_id")
    private Matiere matiere;

    private Double ds;
    private Double tp;
    private Double examen;

    public double getMoyenne() {
        double d = (ds != null) ? ds : 0.0;
        double e = (examen != null) ? examen : 0.0;
        double moy;
        if (tp != null && tp > 0) {
            moy = d * 0.2 + tp * 0.2 + e * 0.6;
        } else {
            moy = d * 0.3 + e * 0.7;
        }
        return Math.round(moy * 100.0) / 100.0;
    }

    public String getStatut() {
        return getMoyenne() >= 10.0 ? "Validé" : "Rattrapage";
    }
}
