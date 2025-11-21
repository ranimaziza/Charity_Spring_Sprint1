package com.iset.projet_integration.Service;

import com.iset.projet_integration.Entities.Demande;
import com.iset.projet_integration.Entities.Notification;
import com.iset.projet_integration.Entities.User;
import com.iset.projet_integration.Repository.DemandeRepository;
import com.iset.projet_integration.Repository.NotificationRepository;
import com.iset.projet_integration.Repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DemandeService {

    private final DemandeRepository demandeRepository;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public DemandeService(DemandeRepository demandeRepository,
                          NotificationRepository notificationRepository,
                          UserRepository userRepository) {
        this.demandeRepository = demandeRepository;
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    // 🔹 Ajouter une demande
    public Demande creerDemande(Demande demande) {
        demande.setEtat(Demande.EtatDemande.EN_ATTENTE);
        Demande saved = demandeRepository.save(demande);

        List<User> admins = userRepository.findByRole(User.Role.ADMIN);

        if (!admins.isEmpty()) {
            User admin = admins.get(0);

            Notification notif = new Notification(
                    "Nouvelle demande reçue de " + demande.getUser().getIdentifiant(),
                    convertToNotificationType(demande.getTypeDemande()),
                    Notification.StatutNotification.EN_ATTENTE,
                    demande.getUser(),
                    admin,
                    saved
            );
            notificationRepository.save(notif);
        } else {
            System.out.println("⚠️ Aucun administrateur trouvé pour envoyer la notification !");
        }

        return saved;
    }

    public List<Demande> listerDemandes() {
        return demandeRepository.findAll();
    }

    public void traiterDemande(String demandeId, String action) {
        Demande demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée avec l'ID: " + demandeId));

        User needy = demande.getUser();

        if (action.equalsIgnoreCase("accepter")) {
            demande.setEtat(Demande.EtatDemande.ACCEPTEE);
            demandeRepository.save(demande);

            Notification notifNeedy = new Notification(
                    "Votre demande a été acceptée ✅",
                    convertToNotificationType(demande.getTypeDemande()),
                    Notification.StatutNotification.ACCEPTEE,
                    needy,
                    needy,
                    demande
            );
            notificationRepository.save(notifNeedy);

            List<User> donateurs = userRepository.findByRole(User.Role.DONNATEUR);
            for (User don : donateurs) {
                Notification notifDon = new Notification(
                        "Nouvelle demande acceptée : " + demande.getContenu(),
                        convertToNotificationType(demande.getTypeDemande()),
                        Notification.StatutNotification.ACCEPTEE,
                        needy,
                        don,
                        demande
                );
                notificationRepository.save(notifDon);
            }

            System.out.println("✅ Demande " + demandeId + " acceptée");

        } else if (action.equalsIgnoreCase("refuser")) {
            List<User> admins = userRepository.findByRole(User.Role.ADMIN);
            User admin = admins.isEmpty() ? needy : admins.get(0);

            List<Notification> notificationsLiees = notificationRepository.findAll().stream()
                    .filter(notif -> notif.getDemande() != null &&
                            notif.getDemande().getId().equals(demandeId))
                    .collect(Collectors.toList());

            if (!notificationsLiees.isEmpty()) {
                notificationRepository.deleteAll(notificationsLiees);
                System.out.println("🗑️ " + notificationsLiees.size() + " notifications supprimées");
            }

            Notification notifRefus = new Notification(
                    "Votre demande '" + demande.getContenu() + "' a été refusée ❌",
                    convertToNotificationType(demande.getTypeDemande()),
                    Notification.StatutNotification.REFUSEE,
                    admin,
                    needy,
                    null
            );
            notificationRepository.save(notifRefus);

            demandeRepository.delete(demande);

            System.out.println("✅ Demande " + demandeId + " refusée et supprimée");
        } else {
            throw new IllegalArgumentException("Action non valide : " + action);
        }
    }

    private Notification.TypeNotification convertToNotificationType(Demande.TypeDemande typeDemande) {
        switch (typeDemande) {
            case DONATION: return Notification.TypeNotification.NOURRITURE;
            case VOLONTAIRE: return Notification.TypeNotification.LOGEMENT;
            case AIDE: return Notification.TypeNotification.VETEMENT;
            case FINANCE: return Notification.TypeNotification.SANTE;
            default: return Notification.TypeNotification.EDUCATION;
        }
    }

    public List<Demande> getDemandesByUser(User user) {
        return demandeRepository.findByUser(user);
    }

    public List<Demande> getDemandesByEtat(Demande.EtatDemande etat) {
        return demandeRepository.findByEtat(etat);
    }

    public Demande getDemandeById(String id) {
        return demandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée avec l'ID: " + id));
    }

    public Demande updateDemande(String id, Demande demandeDetails) {
        Demande demande = getDemandeById(id);
        demande.setContenu(demandeDetails.getContenu());
        demande.setTypeDemande(demandeDetails.getTypeDemande());
        demande.setImageUrl(demandeDetails.getImageUrl());
        demande.setVideoUrl(demandeDetails.getVideoUrl());
        return demandeRepository.save(demande);
    }

    public void deleteDemande(String id) {
        List<Notification> notificationsLiees = notificationRepository.findAll().stream()
                .filter(notif -> notif.getDemande() != null &&
                        notif.getDemande().getId().equals(id))
                .collect(Collectors.toList());
        if (!notificationsLiees.isEmpty()) {
            notificationRepository.deleteAll(notificationsLiees);
        }
        demandeRepository.deleteById(id);
    }

    public Demande updateDemandeNeedy(String demandeId, User user, Demande demandeDetails) {
        Demande demande = getDemandeById(demandeId);
        if (!demande.getUser().getId().equals(user.getId()))
            throw new RuntimeException("⚠️ Vous n'êtes pas autorisé à modifier cette demande.");
        if (demande.getEtat() != Demande.EtatDemande.EN_ATTENTE)
            throw new RuntimeException("⚠️ Vous ne pouvez modifier une demande que si elle est EN_ATTENTE.");
        demande.setContenu(demandeDetails.getContenu());
        demande.setTypeDemande(demandeDetails.getTypeDemande());
        demande.setImageUrl(demandeDetails.getImageUrl());
        demande.setVideoUrl(demandeDetails.getVideoUrl());
        return demandeRepository.save(demande);
    }

    public void deleteDemandeNeedy(String demandeId, User user) {
        Demande demande = getDemandeById(demandeId);
        if (!demande.getUser().getId().equals(user.getId()))
            throw new RuntimeException("⚠️ Vous n'êtes pas autorisé à supprimer cette demande.");
        if (demande.getEtat() != Demande.EtatDemande.EN_ATTENTE)
            throw new RuntimeException("⚠️ Vous ne pouvez supprimer une demande que si elle est EN_ATTENTE.");
        List<Notification> notificationsLiees = notificationRepository.findAll().stream()
                .filter(notif -> notif.getDemande() != null &&
                        notif.getDemande().getId().equals(demandeId))
                .collect(Collectors.toList());
        if (!notificationsLiees.isEmpty()) {
            notificationRepository.deleteAll(notificationsLiees);
        }
        demandeRepository.delete(demande);
    }


    // ❤️ Like
    public Demande ajouterLike(String demandeId) {
        Demande demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));
        demande.setLikesCount(demande.getLikesCount() + 1);
        return demandeRepository.save(demande);
    }

    // 🔁 Share
    public Demande ajouterShare(String demandeId) {
        Demande demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));
        demande.setSharesCount(demande.getSharesCount() + 1);
        return demandeRepository.save(demande);
    }
}
