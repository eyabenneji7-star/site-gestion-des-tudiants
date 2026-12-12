package tn.fstsbz.scolarite.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fstsbz.scolarite.model.Matiere;
import tn.fstsbz.scolarite.model.Utilisateur;
import java.util.List;

public interface MatiereRepository extends JpaRepository<Matiere, Long> {
    List<Matiere> findByEnseignant(Utilisateur enseignant);
    List<Matiere> findByClasseAndSemestre(String classe, Integer semestre);
    List<Matiere> findByClasse(String classe);
}
