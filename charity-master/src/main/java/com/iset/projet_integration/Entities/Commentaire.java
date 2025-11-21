package com.iset.projet_integration.Entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Date;

@Document(collection = "commentaires")
public class Commentaire {

    @Id
    private String id;

    private String contenu;
    private Date dateCreation = new Date();

    @DBRef
    private User user;

    @DBRef
    private Demande demande;

    public Commentaire() {}

    public Commentaire(String contenu, User user, Demande demande) {
        this.contenu = contenu;
        this.user = user;
        this.demande = demande;
    }

    public String getId() { return id; }
    public String getContenu() { return contenu; }
    public Date getDateCreation() { return dateCreation; }
    public User getUser() { return user; }
    public Demande getDemande() { return demande; }

    public void setContenu(String contenu) { this.contenu = contenu; }
    public void setUser(User user) { this.user = user; }
    public void setDemande(Demande demande) { this.demande = demande; }
}

