package tn.fstsbz.scolarite.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.fstsbz.scolarite.model.*;
import tn.fstsbz.scolarite.repository.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScolariteService {

    private final UtilisateurRepository utilisateurRepository;
    private final MatiereRepository matiereRepository;
    private final NoteRepository noteRepository;

    public double calculerMoyenneGenerale(Utilisateur etudiant, Integer semestre) {
        List<Note> notes = noteRepository.findByEtudiant(etudiant);
        if (semestre != null) {
            notes = notes.stream()
                    .filter(n -> Objects.equals(n.getMatiere().getSemestre(), semestre))
                    .collect(Collectors.toList());
        }
        if (notes.isEmpty()) return 0.0;

        double totalPoints = 0.0;
        double totalCoeff = 0.0;
        for (Note n : notes) {
            double coeff = n.getMatiere().getCoefficient() != null ? n.getMatiere().getCoefficient() : 1.0;
            totalPoints += n.getMoyenne() * coeff;
            totalCoeff += coeff;
        }
        if (totalCoeff == 0) return 0.0;
        return Math.round((totalPoints / totalCoeff) * 100.0) / 100.0;
    }

    public String getMention(double moyenne) {
        if (moyenne >= 16.0) return "Très Bien";
        if (moyenne >= 14.0) return "Bien";
        if (moyenne >= 12.0) return "Assez Bien";
        if (moyenne >= 10.0) return "Passable";
        return "Insuffisant";
    }

    public List<Map<String, Object>> getClassementGlobal(String classeFilter) {
        List<Utilisateur> etudiants = (classeFilter != null && !classeFilter.isBlank())
                ? utilisateurRepository.findByRoleAndClasse(Role.ETUDIANT, classeFilter)
                : utilisateurRepository.findByRole(Role.ETUDIANT);

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Utilisateur e : etudiants) {
            double moy = calculerMoyenneGenerale(e, null);
            List<Note> notes = noteRepository.findByEtudiant(e);
            String dsList = notes.isEmpty() ? "-" : notes.stream()
                    .map(n -> n.getDs() != null ? String.valueOf(n.getDs()) : "-")
                    .collect(Collectors.joining(" / "));
            String tpList = notes.isEmpty() ? "-" : notes.stream()
                    .map(n -> n.getTp() != null ? String.valueOf(n.getTp()) : "-")
                    .collect(Collectors.joining(" / "));
            String exList = notes.isEmpty() ? "-" : notes.stream()
                    .map(n -> n.getExamen() != null ? String.valueOf(n.getExamen()) : "-")
                    .collect(Collectors.joining(" / "));

            Map<String, Object> row = new HashMap<>();
            row.put("etudiant", e);
            row.put("moyenne", moy);
            row.put("statut", moy >= 10.0 ? "Validé" : "Rattrapage");
            row.put("ds", dsList);
            row.put("tp", tpList);
            row.put("examen", exList);
            rows.add(row);
        }

        rows.sort((a, b) -> Double.compare((Double) b.get("moyenne"), (Double) a.get("moyenne")));
        for (int i = 0; i < rows.size(); i++) {
            rows.get(i).put("rang", i + 1);
        }
        return rows;
    }

    public int getRangEtudiant(Utilisateur etudiant) {
        List<Map<String, Object>> classement = getClassementGlobal(etudiant.getClasse());
        for (Map<String, Object> row : classement) {
            Utilisateur u = (Utilisateur) row.get("etudiant");
            if (u.getId().equals(etudiant.getId())) {
                return (int) row.get("rang");
            }
        }
        return 1;
    }
}
