package com.autoecole.auth.configuration;

import com.autoecole.auth.entities.AppRole;
import com.autoecole.auth.entities.AppUser;
import com.autoecole.auth.service.IServiceAuthentication;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Initialise les comptes de démonstration au premier démarrage
 * avec des mots de passe encodés dynamiquement via BCryptPasswordEncoder :
 *   - admin / admin123  (rôles : ADMIN, USER)
 *   - user1 / user123   (rôle : USER)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityDataSeeder implements CommandLineRunner {

    private final IServiceAuthentication authService;

    @Override
    public void run(String... args) {
        ensureRole("ADMIN");
        ensureRole("USER");

        if (authService.loadAppUserByUsername("admin") == null) {
            AppUser admin = new AppUser();
            admin.setUsername("admin");
            admin.setEmail("admin@autoecole.tn");
            admin.setPassword("admin123");
            authService.createAppUser(admin);
            authService.addRoleToUser("admin", "ADMIN");
            authService.addRoleToUser("admin", "USER");
            log.info("Compte de démonstration créé : admin / admin123 (ADMIN, USER)");
        }

        if (authService.loadAppUserByUsername("user1") == null) {
            AppUser user = new AppUser();
            user.setUsername("user1");
            user.setEmail("user1@autoecole.tn");
            user.setPassword("user123");
            authService.createAppUser(user);
            authService.addRoleToUser("user1", "USER");
            log.info("Compte de démonstration créé : user1 / user123 (USER)");
        }
    }

    private void ensureRole(String roleName) {
        try {
            AppRole role = new AppRole();
            role.setRole(roleName);
            authService.createAppRole(role);
        } catch (IllegalArgumentException ignored) {
            // Le rôle existe déjà (créé par la migration Flyway V2)
        }
    }
}
