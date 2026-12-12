package tn.fstsbz.scolarite.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fstsbz.scolarite.model.Matiere;
import tn.fstsbz.scolarite.model.Note;
import tn.fstsbz.scolarite.model.Utilisateur;
import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByEtudiant(Utilisateur etudiant);
    List<Note> findByMatiere(Matiere matiere);
    Optional<Note> findByEtudiantAndMatiere(Utilisateur etudiant, Matiere matiere);
    void deleteByEtudiant(Utilisateur etudiant);
    void deleteByMatiere(Matiere matiere);
}
