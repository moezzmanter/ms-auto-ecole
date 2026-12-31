-- Migration V4 : Ajout d'une nouvelle colonne (démonstration d'évolution Flyway)
ALTER TABLE candidat
    ADD COLUMN adresse VARCHAR(255) NOT NULL DEFAULT 'Sousse, Tunisie';
