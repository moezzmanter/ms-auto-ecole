-- Migration V1 : Création de la table seance
CREATE TABLE seance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    date_seance DATETIME(6) NOT NULL,
    type_seance VARCHAR(30) NOT NULL,
    statut VARCHAR(30) NOT NULL,
    candidat_id INT NOT NULL,
    moniteur_id INT NOT NULL
) ENGINE=InnoDB;
