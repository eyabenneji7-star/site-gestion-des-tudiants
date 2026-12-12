package tn.fstsbz.scolarite.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import tn.fstsbz.scolarite.model.Role;
import tn.fstsbz.scolarite.model.Utilisateur;
import tn.fstsbz.scolarite.repository.UtilisateurRepository;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/inscription")
    public String inscriptionPage() {
        return "inscription";
    }

    @PostMapping("/inscription")
    public String traiterInscription(@RequestParam String nomComplet,
                                     @RequestParam String email,
                                     @RequestParam String password,
                                     @RequestParam Role role,
                                     @RequestParam(required = false) String classe,
                                     @RequestParam(required = false) String specialite,
                                     Model model) {
        String cleanEmail = email.trim().toLowerCase();
        if (utilisateurRepository.existsByEmailIgnoreCase(cleanEmail)) {
            model.addAttribute("error", "Cet email est déjà utilisé !");
            return "inscription";
        }

        Utilisateur user = Utilisateur.builder()
                .nomComplet(nomComplet.trim())
                .email(cleanEmail)
                .password(passwordEncoder.encode(password))
                .role(role)
                .classe(role == Role.ETUDIANT ? (classe != null && !classe.isBlank() ? classe : "LSI2") : null)
                .specialite(role == Role.ENSEIGNANT ? (specialite != null && !specialite.isBlank() ? specialite : "Informatique") : null)
                .build();

        utilisateurRepository.save(user);
        return "redirect:/login?registered=true";
    }

    @GetMapping("/mot-de-passe-oublie")
    public String forgotPasswordPage() {
        return "mot-de-passe-oublie";
    }

    @PostMapping("/mot-de-passe-oublie")
    public String resetPassword(@RequestParam String email,
                                @RequestParam String nouveauPassword,
                                Model model) {
        var optUser = utilisateurRepository.findByEmailIgnoreCase(email.trim());
        if (optUser.isEmpty()) {
            model.addAttribute("error", "Aucun compte trouvé avec cet email.");
            return "mot-de-passe-oublie";
        }
        Utilisateur u = optUser.get();
        u.setPassword(passwordEncoder.encode(nouveauPassword));
        utilisateurRepository.save(u);
        return "redirect:/login?reset=true";
    }
}
