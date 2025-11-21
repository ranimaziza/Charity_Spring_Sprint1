package com.iset.projet_integration.Entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;

@Document(collection = "users")
public class User {

    @Id
    private String id; // MongoDB utilise String pour l'ID

    private String identifiant;
    private String email;
    private String password;
    private String photoUrl;
    private Role role = Role.NEEDY;

    // Références aux autres collections
    @DBRef
    private List<Demande> demandes;

    @DBRef
    private List<Notification> notificationsEnvoyees;

    @DBRef
    private List<Notification> notificationsRecues;

    public enum Role {
        ADMIN,
        NEEDY,
        DONNATEUR,
        ASSOCIATION
    }

    public User() {}

    public User(String identifiant, String email, String password, Role role) {
        this.identifiant = identifiant;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // Getters & Setters
    public String getId() { return id; }
    public String getIdentifiant() { return identifiant; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getPhotoUrl() { return photoUrl; }
    public Role getRole() { return role; }
    public List<Demande> getDemandes() { return demandes; }
    public List<Notification> getNotificationsEnvoyees() { return notificationsEnvoyees; }
    public List<Notification> getNotificationsRecues() { return notificationsRecues; }

    public void setId(String id) { this.id = id; }
    public void setIdentifiant(String identifiant) { this.identifiant = identifiant; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public void setRole(Role role) { this.role = role; }
    public void setDemandes(List<Demande> demandes) { this.demandes = demandes; }
    public void setNotificationsEnvoyees(List<Notification> notificationsEnvoyees) { this.notificationsEnvoyees = notificationsEnvoyees; }
    public void setNotificationsRecues(List<Notification> notificationsRecues) { this.notificationsRecues = notificationsRecues; }
}