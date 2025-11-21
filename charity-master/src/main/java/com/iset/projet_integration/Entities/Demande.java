package com.iset.projet_integration.Entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Date;

@Document(collection = "demandes")
public class Demande {

    @Id
    private String id;

    private String contenu;
    private TypeDemande typeDemande;
    private EtatDemande etat = EtatDemande.EN_ATTENTE;
    private String imageUrl;
    private String videoUrl;
    private Date dateCreation = new Date();

    // Statistiques
    private int helpCount;
    private int likesCount;
    private int commentsCount;
    private int sharesCount;

    // Référence à l'utilisateur
    @DBRef
    private User user;

    public enum TypeDemande {
        DONATION,
        VOLONTAIRE,
        AIDE,
        FINANCE
    }

    public enum EtatDemande {
        EN_ATTENTE,
        ACCEPTEE,
        REFUSEE
    }

    public Demande() {}

    public Demande(String contenu, TypeDemande typeDemande, User user) {
        this.contenu = contenu;
        this.typeDemande = typeDemande;
        this.user = user;
    }

    // Getters & Setters
    public String getId() { return id; }
    public String getContenu() { return contenu; }
    public TypeDemande getTypeDemande() { return typeDemande; }
    public EtatDemande getEtat() { return etat; }
    public String getImageUrl() { return imageUrl; }
    public String getVideoUrl() { return videoUrl; }
    public Date getDateCreation() { return dateCreation; }
    public int getHelpCount() { return helpCount; }
    public int getLikesCount() { return likesCount; }
    public int getCommentsCount() { return commentsCount; }
    public int getSharesCount() { return sharesCount; }
    public User getUser() { return user; }

    public void setId(String id) { this.id = id; }
    public void setContenu(String contenu) { this.contenu = contenu; }
    public void setTypeDemande(TypeDemande typeDemande) { this.typeDemande = typeDemande; }
    public void setEtat(EtatDemande etat) { this.etat = etat; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
    public void setHelpCount(int helpCount) { this.helpCount = helpCount; }
    public void setLikesCount(int likesCount) { this.likesCount = likesCount; }
    public void setCommentsCount(int commentsCount) { this.commentsCount = commentsCount; }
    public void setSharesCount(int sharesCount) { this.sharesCount = sharesCount; }
    public void setUser(User user) { this.user = user; }
}