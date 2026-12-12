package tn.fstsbz.scolarite.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import tn.fstsbz.scolarite.model.*;
import tn.fstsbz.scolarite.repository.*;
import tn.fstsbz.scolarite.service.ScolariteService;
import java.util.List;

@Controller
@RequestMapping("/etudiant")
@RequiredArgsConstructor
public class EtudiantController {

    private final UtilisateurRepository utilisateurRepository;
    private final NoteRepository noteRepository;
    private final ScolariteService scolariteService;

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "1") Integer semestre,
                            Authentication auth,
                            Model model) {
        Utilisateur etudiant = utilisateurRepository.findByEmailIgnoreCase(auth.getName()).orElseThrow();
        List<Note> allNotes = noteRepository.findByEtudiant(etudiant);
        List<Note> notesSemestre = allNotes.stream()
                .filter(n -> n.getMatiere().getSemestre().equals(semestre))
                .toList();

        double moyenne = scolariteService.calculerMoyenneGenerale(etudiant, semestre);
        long valides = notesSemestre.stream().filter(n -> n.getMoyenne() >= 10.0).count();
        long rattrapage = notesSemestre.size() - valides;
        int rang = scolariteService.getRangEtudiant(etudiant);
        int totalClasse = utilisateurRepository.findByRoleAndClasse(Role.ETUDIANT, etudiant.getClasse()).size();

        model.addAttribute("etudiant", etudiant);
        model.addAttribute("semestre", semestre);
        model.addAttribute("notes", notesSemestre);
        model.addAttribute("moyenne", moyenne);
        model.addAttribute("mention", scolariteService.getMention(moyenne));
        model.addAttribute("valides", valides);
        model.addAttribute("totalMatieres", notesSemestre.size());
        model.addAttribute("rattrapage", rattrapage);
        model.addAttribute("rang", rang);
        model.addAttribute("totalClasse", totalClasse);
        return "etudiant-dashboard";
    }

    @GetMapping("/bulletin")
    public String bulletin(@RequestParam(required = false) Integer semestre,
                           Authentication auth,
                           Model model) {
        Utilisateur etudiant = utilisateurRepository.findByEmailIgnoreCase(auth.getName()).orElseThrow();
        List<Note> notes = noteRepository.findByEtudiant(etudiant);
        if (semestre != null) {
            notes = notes.stream().filter(n -> n.getMatiere().getSemestre().equals(semestre)).toList();
        }
        double moyenne = scolariteService.calculerMoyenneGenerale(etudiant, semestre);
        model.addAttribute("etudiant", etudiant);
        model.addAttribute("notes", notes);
        model.addAttribute("moyenne", moyenne);
        model.addAttribute("mention", scolariteService.getMention(moyenne));
        model.addAttribute("rang", scolariteService.getRangEtudiant(etudiant));
        model.addAttribute("totalClasse", utilisateurRepository.findByRoleAndClasse(Role.ETUDIANT, etudiant.getClasse()).size());
        return "bulletin";
    }
}
