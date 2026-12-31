package com.autoecole.auth.service;

import com.autoecole.auth.entities.AppRole;
import com.autoecole.auth.entities.AppUser;

import java.util.List;

public interface IServiceAuthentication {
    AppUser createAppUser(AppUser appUser);
    AppRole createAppRole(AppRole appRole);
    Boolean addRoleToUser(String username, String roleName);
    AppUser loadAppUserByUsername(String username);
    List<AppUser> getAllUsers();
}
