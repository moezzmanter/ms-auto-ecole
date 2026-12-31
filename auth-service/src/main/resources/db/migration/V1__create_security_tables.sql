-- Migration V1 : Création des tables de sécurité (AppUser, AppRole, table de jointure)
CREATE TABLE app_role (
    id INT AUTO_INCREMENT PRIMARY KEY,
    role VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE app_user (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE app_user_roles (
    app_user_id INT NOT NULL,
    roles_id INT NOT NULL,
    PRIMARY KEY (app_user_id, roles_id),
    CONSTRAINT fk_app_user_roles_user FOREIGN KEY (app_user_id) REFERENCES app_user(id) ON DELETE CASCADE,
    CONSTRAINT fk_app_user_roles_role FOREIGN KEY (roles_id) REFERENCES app_role(id) ON DELETE CASCADE
) ENGINE=InnoDB;
