package tn.fstsbz.scolarite.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fstsbz.scolarite.model.Role;
import tn.fstsbz.scolarite.model.Utilisateur;
import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<Utilisateur> findByRole(Role role);
    List<Utilisateur> findByRoleAndClasse(Role role, String classe);
    long countByRole(Role role);
}
