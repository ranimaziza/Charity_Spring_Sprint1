package com.iset.projet_integration.Controller;

import com.iset.projet_integration.Entities.Commentaire;
import com.iset.projet_integration.Entities.Demande;
import com.iset.projet_integration.Entities.User;
import com.iset.projet_integration.Repository.CommentaireRepository;
import com.iset.projet_integration.Repository.UserRepository;
import com.iset.projet_integration.Service.DemandeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/demandes")
@CrossOrigin(origins = "*")
public class DemandeController {

    private final DemandeService demandeService;
    private final UserRepository userRepository;
    private final CommentaireRepository commentaireRepository;

    public DemandeController(DemandeService demandeService,UserRepository userRepository, CommentaireRepository commentaireRepository) {
        this.userRepository = userRepository;
        this.demandeService = demandeService;
        this.commentaireRepository = commentaireRepository;

    }


    // 🔹 Ajouter un commentaire à une demande
    @PostMapping("/{id}/comment")
    public List<Commentaire> addComment(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {

        String contenuCommentaire = body.get("contenu");
        if (contenuCommentaire == null || contenuCommentaire.isEmpty()) {
            throw new RuntimeException("Contenu du commentaire vide");
        }

        Demande demande = demandeService.getDemandeById(id);
        Commentaire commentaire = new Commentaire();
        commentaire.setContenu(contenuCommentaire);
        commentaire.setDemande(demande);

        commentaireRepository.save(commentaire);

        // Retourner tous les commentaires de cette demande
        return commentaireRepository.findByDemandeId(id);
    }
    // 🔹 Ajouter une demande
    @PostMapping("/ajouter")
    public Demande ajouterDemande(@RequestBody Demande demande) {
        return demandeService.creerDemande(demande);
    }

    // 🔹 Lister toutes les demandes
    @GetMapping("/liste")
    public List<Demande> getAllDemandes() {
        return demandeService.listerDemandes();
    }

    // 🔹 Récupérer une demande par ID
    @GetMapping("/{id}")
    public Demande getDemandeById(@PathVariable String id) {
        return demandeService.getDemandeById(id);
    }

    // 🔹 Action Admin : accepter ou refuser une demande
    @PutMapping("/{id}/statut")
    public String traiterDemande(@PathVariable String id, @RequestParam String action) {
        demandeService.traiterDemande(id, action);
        return "Action '" + action + "' effectuée avec succès sur la demande " + id;
    }

    // 🔹 Mettre à jour une demande
    @PutMapping("/{id}")
    public Demande updateDemande(@PathVariable String id, @RequestBody Demande demande) {
        return demandeService.updateDemande(id, demande);
    }

    // 🔹 Supprimer une demande
    @DeleteMapping("/{id}")
    public String deleteDemande(@PathVariable String id) {
        demandeService.deleteDemande(id);
        return "Demande " + id + " supprimée avec succès";
    }

    // 🔹 Récupérer les demandes par état
    @GetMapping("/etat/{etat}")
    public List<Demande> getDemandesByEtat(@PathVariable String etat) {
        return demandeService.getDemandesByEtat(Demande.EtatDemande.valueOf(etat.toUpperCase()));
    }

    // 🔹 Modifier une demande (si EN_ATTENTE)
    @PutMapping("/needy/{id}")
    public Demande updateDemandeNeedy(@PathVariable String id,
                                      @RequestBody Demande demande,
                                      @RequestParam String userId) {
        // Récupérer le user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        return demandeService.updateDemandeNeedy(id, user, demande);
    }

    // 🔹 Supprimer une demande (si EN_ATTENTE)
    @DeleteMapping("/needy/{id}")
    public String deleteDemandeNeedy(@PathVariable String id,
                                     @RequestParam String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        demandeService.deleteDemandeNeedy(id, user);
        return "Demande supprimée avec succès";
    }


    // ❤️ Like
    @PutMapping("/{id}/like")
    public Demande ajouterLike(@PathVariable String id) {
        return demandeService.ajouterLike(id);
    }

    // 🔁 Share
    @PutMapping("/{id}/share")
    public Demande ajouterShare(@PathVariable String id) {
        return demandeService.ajouterShare(id);
    }
}