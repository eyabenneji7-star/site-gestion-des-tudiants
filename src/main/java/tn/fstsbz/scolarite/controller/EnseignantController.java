package tn.fstsbz.scolarite.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import tn.fstsbz.scolarite.model.*;
import tn.fstsbz.scolarite.repository.*;
import java.util.*;

@Controller
@RequestMapping("/enseignant")
@RequiredArgsConstructor
public class EnseignantController {

    private final UtilisateurRepository utilisateurRepository;
    private final MatiereRepository matiereRepository;
    private final NoteRepository noteRepository;

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) Long matiereId,
                            Authentication auth,
                            Model model) {
        Utilisateur prof = utilisateurRepository.findByEmailIgnoreCase(auth.getName()).orElseThrow();
        List<Matiere> matieres = matiereRepository.findByEnseignant(prof);
        if (matieres.isEmpty()) {
            matieres = matiereRepository.findAll();
        }

        Matiere selectedMatiere = null;
        if (matiereId != null) {
            selectedMatiere = matiereRepository.findById(matiereId).orElse(null);
        }
        if (selectedMatiere == null && !matieres.isEmpty()) {
            selectedMatiere = matieres.get(0);
        }

        List<Map<String, Object>> lignes = new ArrayList<>();
        if (selectedMatiere != null) {
            List<Utilisateur> etudiants = utilisateurRepository.findByRoleAndClasse(Role.ETUDIANT, selectedMatiere.getClasse());
            for (Utilisateur etu : etudiants) {
                Note note = noteRepository.findByEtudiantAndMatiere(etu, selectedMatiere)
                        .orElse(Note.builder().etudiant(etu).matiere(selectedMatiere).build());
                Map<String, Object> map = new HashMap<>();
                map.put("etudiant", etu);
                map.put("note", note);
                lignes.add(map);
            }
        }

        model.addAttribute("prof", prof);
        model.addAttribute("matieres", matieres);
        model.addAttribute("selectedMatiere", selectedMatiere);
        model.addAttribute("lignes", lignes);
        return "enseignant-dashboard";
    }

    @PostMapping("/notes/enregistrer")
    public String enregistrerNote(@RequestParam Long etudiantId,
                                  @RequestParam Long matiereId,
                                  @RequestParam(required = false) Double ds,
                                  @RequestParam(required = false) Double tp,
                                  @RequestParam(required = false) Double examen) {
        Utilisateur etu = utilisateurRepository.findById(etudiantId).orElseThrow();
        Matiere mat = matiereRepository.findById(matiereId).orElseThrow();

        Note note = noteRepository.findByEtudiantAndMatiere(etu, mat)
                .orElse(Note.builder().etudiant(etu).matiere(mat).build());

        note.setDs(ds != null ? ds : 0.0);
        note.setTp(tp != null ? tp : 0.0);
        note.setExamen(examen != null ? examen : 0.0);
        noteRepository.save(note);

        return "redirect:/enseignant/dashboard?matiereId=" + matiereId + "&saved=true";
    }
}
