package tn.fstsbz.scolarite.soap;

import lombok.RequiredArgsConstructor;
import org.springframework.ws.server.endpoint.annotation.*;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import tn.fstsbz.scolarite.model.Utilisateur;
import tn.fstsbz.scolarite.repository.UtilisateurRepository;
import tn.fstsbz.scolarite.service.ScolariteService;

import javax.xml.parsers.DocumentBuilderFactory;

@Endpoint
@RequiredArgsConstructor
public class EtudiantSoapEndpoint {

    private static final String NAMESPACE_URI = "http://fstsbz.tn/scolarite/soap";

    private final UtilisateurRepository utilisateurRepository;
    private final ScolariteService scolariteService;

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getMoyenneRequest")
    @ResponsePayload
    public Element handleGetMoyenne(@RequestPayload Element request) throws Exception {
        String email = request.getElementsByTagNameNS(NAMESPACE_URI, "email").item(0).getTextContent().trim();

        Utilisateur etu = utilisateurRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RuntimeException("Étudiant introuvable : " + email));

        double moy = scolariteService.calculerMoyenneGenerale(etu, null);
        String mention = scolariteService.getMention(moy);
        String statut = moy >= 10.0 ? "Validé" : "Rattrapage";

        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element response = doc.createElementNS(NAMESPACE_URI, "tns:getMoyenneResponse");

        appendChild(doc, response, "nomComplet", etu.getNomComplet());
        appendChild(doc, response, "classe", etu.getClasse() != null ? etu.getClasse() : "-");
        appendChild(doc, response, "moyenne", String.valueOf(moy));
        appendChild(doc, response, "mention", mention);
        appendChild(doc, response, "statut", statut);

        return response;
    }

    private void appendChild(Document doc, Element parent, String tag, String value) {
        Element el = doc.createElementNS(NAMESPACE_URI, "tns:" + tag);
        el.setTextContent(value);
        parent.appendChild(el);
    }
}
