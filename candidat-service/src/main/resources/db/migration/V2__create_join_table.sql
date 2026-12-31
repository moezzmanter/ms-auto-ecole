-- Migration V2 : Table de jointure ManyToMany entre candidat et categorie_permis
CREATE TABLE candidat_categories (
    candidat_id INT NOT NULL,
    categorie_id INT NOT NULL,
    PRIMARY KEY (candidat_id, categorie_id),
    CONSTRAINT fk_cc_candidat FOREIGN KEY (candidat_id) REFERENCES candidat(id) ON DELETE CASCADE,
    CONSTRAINT fk_cc_categorie FOREIGN KEY (categorie_id) REFERENCES categorie_permis(id) ON DELETE CASCADE
) ENGINE=InnoDB;
