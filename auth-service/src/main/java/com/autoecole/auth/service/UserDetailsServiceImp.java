package com.autoecole.auth.service;

import com.autoecole.auth.entities.AppRole;
import com.autoecole.auth.entities.AppUser;
import com.autoecole.auth.repositories.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Pont entre Spring Security et notre base de données d'utilisateurs (AppUser).
 * Appelé automatiquement par DaoAuthenticationProvider lors du login.
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImp implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur '" + username + "' introuvable."));

        String[] roles = appUser.getRoles().stream()
                .map(AppRole::getRole)
                .toArray(String[]::new);

        return User.withUsername(appUser.getUsername())
                .password(appUser.getPassword())
                .roles(roles)
                .build();
    }
}
