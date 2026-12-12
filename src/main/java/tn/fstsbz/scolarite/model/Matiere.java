package tn.fstsbz.scolarite.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "matieres")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Matiere {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private Double coefficient;

    @Column(nullable = false)
    private Integer semestre;

    @Column(nullable = false)
    private String classe;

    @ManyToOne
    @JoinColumn(name = "enseignant_id")
    private Utilisateur enseignant;
}
