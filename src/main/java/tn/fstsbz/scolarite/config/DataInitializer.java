package tn.fstsbz.scolarite.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tn.fstsbz.scolarite.model.*;
import tn.fstsbz.scolarite.repository.*;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final MatiereRepository matiereRepository;
    private final NoteRepository noteRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (utilisateurRepository.count() > 0) {
            return;
        }

        utilisateurRepository.save(Utilisateur.builder()
                .nomComplet("Administrateur FSTSBZ")
                .email("admin@fstsbz.tn")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .build());

        Utilisateur profJava = utilisateurRepository.save(Utilisateur.builder()
                .nomComplet("Karim Mansouri")
                .email("prof.java@fstsbz.tn")
                .password(passwordEncoder.encode("prof123"))
                .role(Role.ENSEIGNANT)
                .specialite("Génie Logiciel & Java")
                .build());

        Utilisateur profBd = utilisateurRepository.save(Utilisateur.builder()
                .nomComplet("Sonia Trabelsi")
                .email("prof.bd@fstsbz.tn")
                .password(passwordEncoder.encode("prof123"))
                .role(Role.ENSEIGNANT)
                .specialite("Bases de Données & SOA")
                .build());

        Utilisateur eya = utilisateurRepository.save(Utilisateur.builder()
                .nomComplet("Eya Ben Neji")
                .email("eya@fstsbz.tn")
                .password(passwordEncoder.encode("eya123"))
                .role(Role.ETUDIANT)
                .classe("LSI2")
                .build());

        Utilisateur ahmed = utilisateurRepository.save(Utilisateur.builder()
                .nomComplet("Ahmed Gharbi")
                .email("ahmed@fstsbz.tn")
                .password(passwordEncoder.encode("123456"))
                .role(Role.ETUDIANT)
                .classe("LSI2")
                .build());

        Utilisateur maram = utilisateurRepository.save(Utilisateur.builder()
                .nomComplet("Maram Ben Neji")
                .email("maram@fstsbz.tn")
                .password(passwordEncoder.encode("123456"))
                .role(Role.ETUDIANT)
                .classe("LSI2")
                .build());

        Utilisateur sarra = utilisateurRepository.save(Utilisateur.builder()
                .nomComplet("Sarra Jlassi")
                .email("sarra@fstsbz.tn")
                .password(passwordEncoder.encode("123456"))
                .role(Role.ETUDIANT)
                .classe("SI3")
                .build());

        Utilisateur maysa = utilisateurRepository.save(Utilisateur.builder()
                .nomComplet("Maysa Rhaiem")
                .email("maysa@fstsbz.tn")
                .password(passwordEncoder.encode("123456"))
                .role(Role.ETUDIANT)
                .classe("LSI2")
                .build());

        Matiere mWeb = matiereRepository.save(Matiere.builder()
                .nom("Développement Web & Java")
                .coefficient(3.0)
                .semestre(1)
                .classe("LSI2")
                .enseignant(profJava)
                .build());

        Matiere mBd = matiereRepository.save(Matiere.builder()
                .nom("Bases de Données Avancées")
                .coefficient(2.5)
                .semestre(1)
                .classe("LSI2")
                .enseignant(profBd)
                .build());

        Matiere mGl = matiereRepository.save(Matiere.builder()
                .nom("Génie Logiciel & Agile")
                .coefficient(2.0)
                .semestre(1)
                .classe("LSI2")
                .enseignant(profJava)
                .build());

        Matiere mSoa = matiereRepository.save(Matiere.builder()
                .nom("Architecture SOA & Microservices")
                .coefficient(2.0)
                .semestre(1)
                .classe("LSI2")
                .enseignant(profBd)
                .build());

        Matiere mSec = matiereRepository.save(Matiere.builder()
                .nom("Sécurité Informatique")
                .coefficient(2.5)
                .semestre(2)
                .classe("LSI2")
                .enseignant(profJava)
                .build());

        Matiere mSi3 = matiereRepository.save(Matiere.builder()
                .nom("Systèmes Décisionnels & BI")
                .coefficient(3.0)
                .semestre(1)
                .classe("SI3")
                .enseignant(profBd)
                .build());

        noteRepository.save(Note.builder().etudiant(eya).matiere(mWeb).ds(16.5).tp(19.0).examen(17.5).build());
        noteRepository.save(Note.builder().etudiant(eya).matiere(mBd).ds(15.0).tp(16.0).examen(16.5).build());
        noteRepository.save(Note.builder().etudiant(eya).matiere(mGl).ds(14.5).tp(17.0).examen(15.5).build());
        noteRepository.save(Note.builder().etudiant(eya).matiere(mSoa).ds(14.0).tp(15.0).examen(14.5).build());
        noteRepository.save(Note.builder().etudiant(eya).matiere(mSec).ds(16.0).tp(18.0).examen(17.0).build());

        noteRepository.save(Note.builder().etudiant(maram).matiere(mWeb).ds(16.0).tp(18.0).examen(16.5).build());
        noteRepository.save(Note.builder().etudiant(maram).matiere(mBd).ds(14.5).tp(15.0).examen(15.0).build());
        noteRepository.save(Note.builder().etudiant(maram).matiere(mGl).ds(15.0).tp(16.0).examen(14.5).build());
        noteRepository.save(Note.builder().etudiant(maram).matiere(mSoa).ds(13.5).tp(14.0).examen(14.0).build());

        noteRepository.save(Note.builder().etudiant(ahmed).matiere(mWeb).ds(14.0).tp(15.0).examen(13.5).build());
        noteRepository.save(Note.builder().etudiant(ahmed).matiere(mBd).ds(13.0).tp(14.0).examen(12.5).build());
        noteRepository.save(Note.builder().etudiant(ahmed).matiere(mGl).ds(14.5).tp(15.0).examen(14.0).build());
        noteRepository.save(Note.builder().etudiant(ahmed).matiere(mSoa).ds(12.0).tp(13.0).examen(12.5).build());

        noteRepository.save(Note.builder().etudiant(maysa).matiere(mWeb).ds(13.5).tp(14.0).examen(13.0).build());
        noteRepository.save(Note.builder().etudiant(maysa).matiere(mBd).ds(12.5).tp(13.0).examen(12.0).build());

        noteRepository.save(Note.builder().etudiant(sarra).matiere(mSi3).ds(15.5).tp(17.0).examen(16.0).build());
    }
}
