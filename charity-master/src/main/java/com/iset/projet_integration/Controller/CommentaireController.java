package com.iset.projet_integration.Controller;


import com.iset.projet_integration.Entities.Commentaire;
import com.iset.projet_integration.Entities.User;
import com.iset.projet_integration.Service.CommentaireService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commentaires")
@CrossOrigin(origins = "*")
public class CommentaireController {

    @Autowired
    private CommentaireService commentaireService;

    @PostMapping("/{demandeId}")
    public Commentaire ajouterCommentaire(
            @PathVariable String demandeId,
            @RequestParam String contenu,
            @RequestBody User user) {

        return commentaireService.ajouterCommentaire(demandeId, contenu, user);
    }

    // 🔹 Récupérer tous les commentaires d’une demande
    @GetMapping("/demande/{demandeId}")
    public List<Commentaire> getCommentairesByDemande(@PathVariable String demandeId) {
        return commentaireService.getCommentairesByDemande(demandeId);
    }
}

