-- Migration V2 : Insertion des rôles de base ADMIN et USER
INSERT INTO app_role (role) VALUES ('ADMIN');
INSERT INTO app_role (role) VALUES ('USER');
