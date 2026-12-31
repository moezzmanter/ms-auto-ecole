package com.autoecole.auth.service;

import com.autoecole.auth.entities.AppRole;
import com.autoecole.auth.entities.AppUser;
import com.autoecole.auth.repositories.AppRoleRepository;
import com.autoecole.auth.repositories.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Service métier d'authentification.
 * Gère l'unicité des utilisateurs/rôles, le hashage BCrypt des mots de passe
 * et l'affectation des rôles.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ServiceAuthentication implements IServiceAuthentication {

    private final AppUserRepository appUserRepository;
    private final AppRoleRepository appRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AppUser createAppUser(AppUser appUser) {
        if (appUserRepository.findByUsername(appUser.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Le username '" + appUser.getUsername() + "' existe déjà.");
        }
        if (appUserRepository.findByEmail(appUser.getEmail()).isPresent()) {
            throw new IllegalArgumentException("L'email '" + appUser.getEmail() + "' est déjà utilisé.");
        }
        // Hachage sécurisé du mot de passe avec BCrypt avant persistance
        appUser.setPassword(passwordEncoder.encode(appUser.getPassword()));
        if (appUser.getRoles() == null) {
            appUser.setRoles(new ArrayList<>());
        }
        return appUserRepository.save(appUser);
    }

    @Override
    public AppRole createAppRole(AppRole appRole) {
        if (appRoleRepository.findByRole(appRole.getRole()).isPresent()) {
            throw new IllegalArgumentException("Le rôle '" + appRole.getRole() + "' existe déjà.");
        }
        appRole.setRole(appRole.getRole().toUpperCase());
        return appRoleRepository.save(appRole);
    }

    @Override
    public Boolean addRoleToUser(String username, String roleName) {
        AppUser user = appUserRepository.findByUsername(username).orElse(null);
        AppRole role = appRoleRepository.findByRole(roleName.toUpperCase()).orElse(null);
        if (user == null || role == null) {
            return false;
        }
        boolean alreadyAssigned = user.getRoles().stream()
                .anyMatch(r -> r.getRole().equalsIgnoreCase(role.getRole()));
        if (!alreadyAssigned) {
            user.getRoles().add(role);
            appUserRepository.save(user);
        }
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public AppUser loadAppUserByUsername(String username) {
        return appUserRepository.findByUsername(username).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppUser> getAllUsers() {
        return appUserRepository.findAll();
    }
}
