package com.football.service;

import com.football.dto.LoginRequest;
import com.football.dto.LoginResponse;
import com.football.dto.RegisterRequest;
import com.football.exception.AuthenticationException;
import com.football.model.User;
import com.football.model.Role;
import com.football.repository.UserRepository;
import com.football.util.JWTUtil;
import com.football.util.PasswordUtil;
import com.football.config.Transactional;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service de gestion de l'authentification.
 * Gère la connexion, l'inscription et la validation des utilisateurs.
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024
 */
@ApplicationScoped
@Transactional
public class AuthService {

    private static final Logger LOGGER = Logger.getLogger(AuthService.class.getName());

    @Inject
    private UserRepository userRepository;

    private static final class TestUser {
        String username;
        String password;
        String email;
        String firstName;
        String lastName;
        Role role;
        Long id;
        
        TestUser(Long id, String username, String password, String email, 
                String firstName, String lastName, Role role) {
            this.id = id;
            this.username = username;
            this.password = password;
            this.email = email;
            this.firstName = firstName;
            this.lastName = lastName;
            this.role = role;
        }
    }
    
    private static final TestUser[] TEST_USERS = {
        new TestUser(1L, "admin", "admin123", "admin@football.com", "Admin", "System", Role.ADMIN),
        new TestUser(2L, "coach", "coach123", "coach@football.com", "John", "Coach", Role.COACH),
        new TestUser(3L, "player", "player123", "player@football.com", "Mike", "Player", Role.PLAYER)
    };

    /**
     * Authentifie un utilisateur et génère un token JWT.
     * Essaie d'abord les utilisateurs de test, puis la DB.
     * 
     * @param loginRequest Les identifiants de connexion
     * @return LoginResponse contenant le token JWT et les informations utilisateur
     * @throws AuthenticationException si les identifiants sont invalides
     */
    public LoginResponse login(@Valid LoginRequest loginRequest) {
        LOGGER.log(Level.INFO, "[MOCK AUTH] Tentative de connexion pour: {0}", loginRequest.getUsername());
        
        // Vérification des utilisateurs de test
        for (TestUser testUser : TEST_USERS) {
            if (testUser.username.equals(loginRequest.getUsername()) && 
                testUser.password.equals(loginRequest.getPassword())) {
                
                LOGGER.log(Level.INFO, "[MOCK AUTH] Utilisateur de test authentifié: {0}", testUser.username);
                
                String token = JWTUtil.generateToken(testUser.id, testUser.username, testUser.role);
                
                return new LoginResponse(
                    token,
                    testUser.id,
                    testUser.username,
                    testUser.email,
                    testUser.firstName + " " + testUser.lastName,
                    testUser.role
                );
            }
        }
        
        // Authentification via la DB
        try {
            LOGGER.log(Level.INFO, "[DB AUTH] Tentative d'authentification via DB");
            Optional<User> userOptional = userRepository.findByUsername(loginRequest.getUsername());
            
            if (userOptional.isEmpty()) {
                throw new AuthenticationException("Nom d'utilisateur ou mot de passe incorrect");
            }

            User user = userOptional.get();

            if (!user.getActive()) {
                throw new AuthenticationException("Ce compte a été désactivé");
            }

            if (!PasswordUtil.checkPassword(loginRequest.getPassword(), user.getPassword())) {
                throw new AuthenticationException("Nom d'utilisateur ou mot de passe incorrect");
            }

            String token = JWTUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

            return new LoginResponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole()
            );
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "[DB AUTH] Échec d'authentification DB: {0}", e.getMessage());
            throw new AuthenticationException("Nom d'utilisateur ou mot de passe incorrect");
        }
    }

    /**
     * Inscrit un nouvel utilisateur dans le système.
     * 
     * @param registerRequest Les informations d'inscription
     * @return LoginResponse contenant le token JWT et les informations utilisateur
     * @throws AuthenticationException si le nom d'utilisateur ou l'email existe déjà
     */
    public LoginResponse register(@Valid RegisterRequest registerRequest) {
        LOGGER.log(Level.INFO, "Tentative d'inscription pour: {0}", registerRequest.getUsername());

        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            LOGGER.log(Level.WARNING, "Nom d'utilisateur déjà utilisé: {0}", registerRequest.getUsername());
            throw new AuthenticationException("Ce nom d'utilisateur est déjà utilisé");
        }

        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            LOGGER.log(Level.WARNING, "Email déjà utilisé: {0}", registerRequest.getEmail());
            throw new AuthenticationException("Cet email est déjà utilisé");
        }

        if (!PasswordUtil.isStrongPassword(registerRequest.getPassword())) {
            throw new AuthenticationException(
                "Le mot de passe doit contenir au moins 8 caractères, " +
                "une majuscule, une minuscule et un chiffre"
            );
        }

        String hashedPassword = PasswordUtil.hashPassword(registerRequest.getPassword());

        // On prend directement le Role depuis le DTO
        Role userRole = registerRequest.getRole();

        User newUser = new User(
            registerRequest.getUsername(),
            hashedPassword,
            registerRequest.getEmail(),
            registerRequest.getFirstName(),
            registerRequest.getLastName(),
            userRole
        );

        User savedUser = userRepository.create(newUser);

        LOGGER.log(Level.INFO, "Inscription réussie pour: {0}", savedUser.getUsername());

        String token = JWTUtil.generateToken(savedUser.getId(), savedUser.getUsername(), savedUser.getRole());

        return new LoginResponse(
            token,
            savedUser.getId(),
            savedUser.getUsername(),
            savedUser.getEmail(),
            savedUser.getFullName(),
            savedUser.getRole()
        );
    }

    /**
     * Valide un token JWT et retourne l'utilisateur associé.
     * 
     * @param token Le token JWT à valider
     * @return L'utilisateur associé au token
     * @throws AuthenticationException si le token est invalide
     */
    public User validateToken(String token) {
        if (!JWTUtil.validateToken(token)) {
            throw new AuthenticationException("Token invalide ou expiré");
        }

        String username = JWTUtil.getUsernameFromToken(token);
        Optional<User> userOptional = userRepository.findByUsername(username);

        if (userOptional.isEmpty()) {
            throw new AuthenticationException("Utilisateur non trouvé");
        }

        return userOptional.get();
    }
}
