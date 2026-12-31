-- Migration V1 : Création des tables vehicule_ecole et moniteur
CREATE TABLE vehicule_ecole (
    id INT AUTO_INCREMENT PRIMARY KEY,
    matricule VARCHAR(30) NOT NULL UNIQUE,
    marque VARCHAR(80) NOT NULL,
    modele VARCHAR(80) NOT NULL,
    boite_vitesse VARCHAR(20) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE moniteur (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    telephone VARCHAR(30) DEFAULT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    specialite VARCHAR(50) NOT NULL,
    vehicule_id INT DEFAULT NULL,
    CONSTRAINT fk_moniteur_vehicule FOREIGN KEY (vehicule_id) REFERENCES vehicule_ecole(id) ON DELETE SET NULL
) ENGINE=InnoDB;
