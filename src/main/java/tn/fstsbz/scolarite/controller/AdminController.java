package tn.fstsbz.scolarite.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import tn.fstsbz.scolarite.model.*;
import tn.fstsbz.scolarite.repository.*;
import tn.fstsbz.scolarite.service.ScolariteService;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UtilisateurRepository utilisateurRepository;
    private final MatiereRepository matiereRepository;
    private final NoteRepository noteRepository;
    private final ScolariteService scolariteService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String classe,
                            @RequestParam(required = false) String search,
                            Authentication auth,
                            Model model) {
        Utilisateur admin = utilisateurRepository.findByEmailIgnoreCase(auth.getName()).orElseThrow();
        var classement = scolariteService.getClassementGlobal(classe);

        if (search != null && !search.isBlank()) {
            String q = search.toLowerCase();
            classement = classement.stream()
                    .filter(r -> ((Utilisateur) r.get("etudiant")).getNomComplet().toLowerCase().contains(q)
                              || ((Utilisateur) r.get("etudiant")).getEmail().toLowerCase().contains(q))
                    .toList();
        }

        model.addAttribute("admin", admin);
        model.addAttribute("nbEtudiants", utilisateurRepository.countByRole(Role.ETUDIANT));
        model.addAttribute("nbEnseignants", utilisateurRepository.countByRole(Role.ENSEIGNANT));
        model.addAttribute("nbMatieres", matiereRepository.count());
        model.addAttribute("nbNotes", noteRepository.count());
        model.addAttribute("classement", classement);
        model.addAttribute("etudiants", utilisateurRepository.findByRole(Role.ETUDIANT));
        model.addAttribute("enseignants", utilisateurRepository.findByRole(Role.ENSEIGNANT));
        model.addAttribute("matieres", matiereRepository.findAll());
        model.addAttribute("selectedClasse", classe != null ? classe : "");
        model.addAttribute("search", search != null ? search : "");
        return "admin-dashboard";
    }

    @PostMapping("/etudiants/ajouter")
    public String ajouterEtudiant(@RequestParam String nomComplet,
                                  @RequestParam String email,
                                  @RequestParam String password,
                                  @RequestParam String classe) {
        if (!utilisateurRepository.existsByEmailIgnoreCase(email.trim())) {
            utilisateurRepository.save(Utilisateur.builder()
                    .nomComplet(nomComplet.trim())
                    .email(email.trim().toLowerCase())
                    .password(passwordEncoder.encode(password))
                    .role(Role.ETUDIANT)
                    .classe(classe)
                    .build());
        }
        return "redirect:/admin/dashboard?added=true";
    }

    @PostMapping("/enseignants/ajouter")
    public String ajouterEnseignant(@RequestParam String nomComplet,
                                    @RequestParam String email,
                                    @RequestParam String password,
                                    @RequestParam String specialite) {
        if (!utilisateurRepository.existsByEmailIgnoreCase(email.trim())) {
            utilisateurRepository.save(Utilisateur.builder()
                    .nomComplet(nomComplet.trim())
                    .email(email.trim().toLowerCase())
                    .password(passwordEncoder.encode(password))
                    .role(Role.ENSEIGNANT)
                    .specialite(specialite)
                    .build());
        }
        return "redirect:/admin/dashboard?added=true";
    }

    @PostMapping("/matieres/ajouter")
    public String ajouterMatiere(@RequestParam String nom,
                                 @RequestParam Double coefficient,
                                 @RequestParam Integer semestre,
                                 @RequestParam String classe,
                                 @RequestParam(required = false) Long enseignantId) {
        Utilisateur ens = (enseignantId != null)
                ? utilisateurRepository.findById(enseignantId).orElse(null)
                : null;
        matiereRepository.save(Matiere.builder()
                .nom(nom.trim())
                .coefficient(coefficient)
                .semestre(semestre)
                .classe(classe)
                .enseignant(ens)
                .build());
        return "redirect:/admin/dashboard?added=true";
    }

    @PostMapping("/utilisateurs/supprimer/{id}")
    @Transactional
    public String supprimerUtilisateur(@PathVariable Long id) {
        utilisateurRepository.findById(id).ifPresent(u -> {
            if (u.getRole() == Role.ETUDIANT) {
                noteRepository.deleteByEtudiant(u);
            } else if (u.getRole() == Role.ENSEIGNANT) {
                for (Matiere m : matiereRepository.findByEnseignant(u)) {
                    m.setEnseignant(null);
                    matiereRepository.save(m);
                }
            }
            utilisateurRepository.delete(u);
        });
        return "redirect:/admin/dashboard?deleted=true";
    }

    @PostMapping("/matieres/supprimer/{id}")
    @Transactional
    public String supprimerMatiere(@PathVariable Long id) {
        matiereRepository.findById(id).ifPresent(m -> {
            noteRepository.deleteByMatiere(m);
            matiereRepository.delete(m);
        });
        return "redirect:/admin/dashboard?deleted=true";
    }

    @GetMapping("/bulletin/{etudiantId}")
    public String voirBulletinAdmin(@PathVariable Long etudiantId, Model model) {
        Utilisateur etudiant = utilisateurRepository.findById(etudiantId).orElseThrow();
        var notes = noteRepository.findByEtudiant(etudiant);
        double moy = scolariteService.calculerMoyenneGenerale(etudiant, null);
        model.addAttribute("etudiant", etudiant);
        model.addAttribute("notes", notes);
        model.addAttribute("moyenne", moy);
        model.addAttribute("mention", scolariteService.getMention(moy));
        model.addAttribute("rang", scolariteService.getRangEtudiant(etudiant));
        model.addAttribute("totalClasse", utilisateurRepository.findByRoleAndClasse(Role.ETUDIANT, etudiant.getClasse()).size());
        return "bulletin";
    }
}
