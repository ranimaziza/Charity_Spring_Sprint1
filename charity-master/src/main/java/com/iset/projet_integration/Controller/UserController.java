package com.iset.projet_integration.Controller;

import com.iset.projet_integration.Entities.User;
import com.iset.projet_integration.Repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // 🔹 Créer un nouvel utilisateur
    @PostMapping("/ajouter")
    public User ajouter(@RequestBody User user) {
        // Vérifier si l'email existe déjà
        if (userRepository.findByEmail(user.getEmail()) != null) {
            throw new RuntimeException("Un utilisateur avec cet email existe déjà");
        }
        return userRepository.save(user);
    }

    // 🔹 Lister tous les utilisateurs
    @GetMapping("/liste")
    public List<User> liste() {
        return userRepository.findAll();
    }

    // 🔹 Récupérer un utilisateur par ID
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable String id) {
        Optional<User> user = userRepository.findById(id);
        return user.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 🔹 Récupérer un utilisateur par email
    @GetMapping("/email/{email}")
    public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
        User user = userRepository.findByEmail(email);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // 🔹 Filtrer les utilisateurs par rôle
    @GetMapping("/role/{role}")
    public List<User> getUsersByRole(@PathVariable String role) {
        try {
            User.Role userRole = User.Role.valueOf(role.toUpperCase());
            return userRepository.findByRole(userRole);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Rôle invalide: " + role);
        }
    }

    // 🔹 Mettre à jour un utilisateur
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable String id, @RequestBody User userDetails) {
        Optional<User> userOptional = userRepository.findById(id);

        if (userOptional.isPresent()) {
            User user = userOptional.get();

            // Mettre à jour les champs
            user.setIdentifiant(userDetails.getIdentifiant());
            user.setEmail(userDetails.getEmail());
            user.setPassword(userDetails.getPassword());
            user.setPhotoUrl(userDetails.getPhotoUrl());
            user.setRole(userDetails.getRole());

            User updatedUser = userRepository.save(user);
            return ResponseEntity.ok(updatedUser);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // 🔹 Mettre à jour le rôle d'un utilisateur
    @PatchMapping("/{id}/role")
    public ResponseEntity<User> updateUserRole(@PathVariable String id, @RequestParam String role) {
        Optional<User> userOptional = userRepository.findById(id);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            try {
                User.Role newRole = User.Role.valueOf(role.toUpperCase());
                user.setRole(newRole);
                User updatedUser = userRepository.save(user);
                return ResponseEntity.ok(updatedUser);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Rôle invalide: " + role);
            }
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // 🔹 Mettre à jour le profil utilisateur (sans le rôle)
    @PutMapping("/{id}/profil")
    public ResponseEntity<User> updateUserProfile(@PathVariable String id, @RequestBody User userDetails) {
        Optional<User> userOptional = userRepository.findById(id);

        if (userOptional.isPresent()) {
            User user = userOptional.get();

            // Mettre à jour uniquement les informations de profil
            user.setIdentifiant(userDetails.getIdentifiant());
            user.setEmail(userDetails.getEmail());
            user.setPhotoUrl(userDetails.getPhotoUrl());

            // Ne pas mettre à jour le mot de passe ici (faire un endpoint séparé)

            User updatedUser = userRepository.save(user);
            return ResponseEntity.ok(updatedUser);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // 🔹 Supprimer un utilisateur
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable String id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return ResponseEntity.ok("Utilisateur " + id + " supprimé avec succès");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // 🔹 Vérifier si un email existe
    @GetMapping("/verifier-email/{email}")
    public ResponseEntity<Boolean> checkEmailExists(@PathVariable String email) {
        User user = userRepository.findByEmail(email);
        return ResponseEntity.ok(user != null);
    }

    // 🔹 Compter le nombre d'utilisateurs par rôle
    @GetMapping("/count/role/{role}")
    public ResponseEntity<Long> countUsersByRole(@PathVariable String role) {
        try {
            User.Role userRole = User.Role.valueOf(role.toUpperCase());
            List<User> users = userRepository.findByRole(userRole);
            return ResponseEntity.ok((long) users.size());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Rôle invalide: " + role);
        }
    }

    // 🔹 Compter le nombre total d'utilisateurs
    @GetMapping("/count")
    public ResponseEntity<Long> countAllUsers() {
        long count = userRepository.count();
        return ResponseEntity.ok(count);
    }

    // 🔹 Rechercher des utilisateurs par identifiant (like)
    @GetMapping("/rechercher/{identifiant}")
    public List<User> searchUsersByIdentifiant(@PathVariable String identifiant) {
        return userRepository.findAll().stream()
                .filter(user -> user.getIdentifiant() != null &&
                        user.getIdentifiant().toLowerCase().contains(identifiant.toLowerCase()))
                .collect(java.util.stream.Collectors.toList());
    }

    // 🔹 Authentification simple (pour démo)
    @PostMapping("/authentifier")
    public ResponseEntity<User> authentifier(@RequestParam String email, @RequestParam String password) {
        User user = userRepository.findByEmail(email);
        if (user != null && user.getPassword().equals(password)) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.status(401).build();
        }
    }
}