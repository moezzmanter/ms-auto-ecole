-- Migration V3 : Ajout d'une colonne remarque (évolution Flyway)
ALTER TABLE seance
    ADD COLUMN remarque VARCHAR(255) DEFAULT NULL;
