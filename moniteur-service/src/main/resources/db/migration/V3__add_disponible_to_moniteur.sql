-- Migration V3 : Ajout de la colonne disponible (démonstration d'évolution Flyway)
ALTER TABLE moniteur
    ADD COLUMN disponible BOOLEAN NOT NULL DEFAULT TRUE;
