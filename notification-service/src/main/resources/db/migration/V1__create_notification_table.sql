-- Migration V1 : Création de la table notification
CREATE TABLE notification (
    id INT AUTO_INCREMENT PRIMARY KEY,
    seance_id INT NOT NULL,
    event_type VARCHAR(30) NOT NULL,
    destinataire_email VARCHAR(150) NOT NULL,
    sujet VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    email_envoye BOOLEAN NOT NULL DEFAULT FALSE,
    lu BOOLEAN NOT NULL DEFAULT FALSE,
    date_creation DATETIME(6) NOT NULL
) ENGINE=InnoDB;
