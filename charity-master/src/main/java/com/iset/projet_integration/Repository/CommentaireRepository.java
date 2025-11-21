package com.iset.projet_integration.Repository;


import com.iset.projet_integration.Entities.Commentaire;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentaireRepository extends MongoRepository<Commentaire, String> {
    // Récupérer tous les commentaires d'une demande
    List<Commentaire> findByDemandeId(String demandeId);

    // Optionnel : trier par date de création
    List<Commentaire> findByDemandeIdOrderByDateCreationDesc(String demandeId);
}

