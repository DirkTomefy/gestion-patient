USE gestion_patient;

DROP TABLE IF EXISTS ligne_ordonnance;
DROP TABLE IF EXISTS ordonnance;
DROP TABLE IF EXISTS parametre;
DROP TABLE IF EXISTS consultation;
DROP TABLE IF EXISTS medicament;
DROP TABLE IF EXISTS etablissement;

CREATE TABLE etablissement (
    id      BIGINT       NOT NULL AUTO_INCREMENT,
    nom     VARCHAR(150) NOT NULL,
    adresse VARCHAR(255) NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE medicament (
    id      BIGINT       NOT NULL AUTO_INCREMENT,
    libelle VARCHAR(150) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_medicament_libelle (libelle)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE consultation (
    id               BIGINT   NOT NULL AUTO_INCREMENT,
    patient_id       BIGINT   NOT NULL,
    medecin_id       BIGINT   NOT NULL,
    etablissement_id BIGINT   NOT NULL,
    date_heure       DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY fk_consultation_patient (patient_id),
    KEY fk_consultation_medecin (medecin_id),
    KEY fk_consultation_etablissement (etablissement_id),
    CONSTRAINT fk_consultation_patient
        FOREIGN KEY (patient_id) REFERENCES patient (id) ON DELETE CASCADE,
    CONSTRAINT fk_consultation_medecin
        FOREIGN KEY (medecin_id) REFERENCES medecin (id),
    CONSTRAINT fk_consultation_etablissement
        FOREIGN KEY (etablissement_id) REFERENCES etablissement (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE parametre (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    consultation_id     BIGINT       NOT NULL,
    pouls               INT          NOT NULL,
    temperature         DECIMAL(4,1) NOT NULL,
    tension_systolique  DECIMAL(3,1) NOT NULL,
    tension_diastolique DECIMAL(3,1) NOT NULL,
    poids               DECIMAL(5,1) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_parametre_consultation (consultation_id),
    CONSTRAINT fk_parametre_consultation
        FOREIGN KEY (consultation_id) REFERENCES consultation (id) ON DELETE CASCADE,
    CONSTRAINT ck_parametre_tension CHECK (tension_diastolique < tension_systolique)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ordonnance (
    id              BIGINT NOT NULL AUTO_INCREMENT,
    consultation_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_ordonnance_consultation (consultation_id),
    CONSTRAINT fk_ordonnance_consultation
        FOREIGN KEY (consultation_id) REFERENCES consultation (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ligne_ordonnance (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    ordonnance_id BIGINT       NOT NULL,
    medicament_id BIGINT       NOT NULL,
    posologie     VARCHAR(255) NOT NULL,
    nb_jours      INT          NOT NULL,
    PRIMARY KEY (id),
    KEY fk_ligne_ordonnance (ordonnance_id),
    KEY fk_ligne_medicament (medicament_id),
    CONSTRAINT fk_ligne_ordonnance
        FOREIGN KEY (ordonnance_id) REFERENCES ordonnance (id) ON DELETE CASCADE,
    CONSTRAINT fk_ligne_medicament
        FOREIGN KEY (medicament_id) REFERENCES medicament (id),
    CONSTRAINT ck_ligne_nb_jours CHECK (nb_jours BETWEEN 1 AND 365)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO etablissement (nom, adresse) VALUES
    ('CHU Joseph Ravoahangy Andrianavalona', 'Ampefiloha, Antananarivo'),
    ('CSB II Analakely', 'Analakely, Antananarivo'),
    ('Centre hospitalier de Toamasina', 'Toamasina');

INSERT INTO medicament (libelle) VALUES
    ('Paracétamol 500 mg'),
    ('Ibuprofène 400 mg'),
    ('Amoxicilline 500 mg'),
    ('Métronidazole 250 mg'),
    ('Cotrimoxazole 480 mg'),
    ('Oméprazole 20 mg'),
    ('Artéméther-luméfantrine 20/120 mg'),
    ('Sels de réhydratation orale');

DELETE FROM menu_dynamique WHERE id IN (10, 11, 12);

INSERT INTO menu_dynamique (id, libelle, href, icone, niveau, ordre, idmenu_parent) VALUES
    (10, 'Consultation',          NULL,                'clipboard2-pulse', 1, 2, NULL),
    (11, 'Nouvelle consultation', '/consultations/new', 'plus',             2, 1, 10),
    (12, 'Liste',                 '/consultations',     'list',             2, 2, 10);

INSERT INTO user_menu (idmenu, idrole, idutilisateur)
SELECT m.id, r.id, NULL
FROM menu_dynamique m CROSS JOIN role r
WHERE r.code = 'MEDECIN' AND m.id IN (10, 11, 12);
