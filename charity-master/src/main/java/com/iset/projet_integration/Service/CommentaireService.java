package com.iset.projet_integration.Service;


import com.iset.projet_integration.Entities.Commentaire;
import com.iset.projet_integration.Entities.Demande;
import com.iset.projet_integration.Entities.User;
import com.iset.projet_integration.Repository.CommentaireRepository;
import com.iset.projet_integration.Repository.DemandeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentaireService {

    @Autowired
    private CommentaireRepository commentaireRepository;

    @Autowired
    private DemandeRepository demandeRepository;

    public Commentaire ajouterCommentaire(String demandeId, String contenu, User user) {
        Demande demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        // Créer le commentaire
        Commentaire commentaire = new Commentaire(contenu, user, demande);

        // Incrémenter le compteur dans Demande
        demande.setCommentsCount(demande.getCommentsCount() + 1);
        demandeRepository.save(demande);

        return commentaireRepository.save(commentaire);
    }

    public List<Commentaire> getCommentairesByDemande(String demandeId) {
        return commentaireRepository.findAll().stream()
                .filter(c -> c.getDemande() != null && c.getDemande().getId().equals(demandeId))
                .toList();
    }
}

