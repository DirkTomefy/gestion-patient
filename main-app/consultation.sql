USE gestion_patient;
SET NAMES utf8mb4;

DROP TABLE IF EXISTS ligne_ordonnance;
DROP TABLE IF EXISTS ordonnance;
DROP TABLE IF EXISTS consultation_fille;
DROP TABLE IF EXISTS parametre;
DROP TABLE IF EXISTS consultation;
DROP TABLE IF EXISTS medicament;
DROP TABLE IF EXISTS type_medicament;
DROP TABLE IF EXISTS etablissement;

CREATE TABLE etablissement (
    id      BIGINT       NOT NULL AUTO_INCREMENT,
    nom     VARCHAR(150) NOT NULL,
    adresse VARCHAR(255) NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE type_medicament (
    id      BIGINT       NOT NULL AUTO_INCREMENT,
    libelle VARCHAR(50)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_type_medicament_libelle (libelle)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE medicament (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    libelle            VARCHAR(150) NOT NULL,
    type_medicament_id BIGINT       NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_medicament_libelle (libelle),
    KEY fk_medicament_type (type_medicament_id),
    CONSTRAINT fk_medicament_type
        FOREIGN KEY (type_medicament_id) REFERENCES type_medicament (id)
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
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    code        VARCHAR(50)  NOT NULL,
    libelle     VARCHAR(100) NOT NULL,
    unite       VARCHAR(30)  NOT NULL,
    icone       VARCHAR(50)  NULL,
    valeur_min  DECIMAL(7,2) NOT NULL,
    valeur_max  DECIMAL(7,2) NOT NULL,
    decimales   INT          NOT NULL DEFAULT 0,
    obligatoire BOOLEAN      NOT NULL DEFAULT TRUE,
    ordre       INT          NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_parametre_code (code),
    CONSTRAINT ck_parametre_bornes CHECK (valeur_min < valeur_max),
    CONSTRAINT ck_parametre_decimales CHECK (decimales BETWEEN 0 AND 2)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE consultation_fille (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    consultation_id   BIGINT       NOT NULL,
    parametre_id      BIGINT       NOT NULL,
    valeur            DECIMAL(7,2) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_consultation_fille (consultation_id, parametre_id),
    KEY fk_consultation_fille_parametre (parametre_id),
    CONSTRAINT fk_consultation_fille_consultation
        FOREIGN KEY (consultation_id) REFERENCES consultation (id) ON DELETE CASCADE,
    CONSTRAINT fk_consultation_fille_parametre
        FOREIGN KEY (parametre_id) REFERENCES parametre (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ordonnance (
    id              BIGINT   NOT NULL AUTO_INCREMENT,
    consultation_id BIGINT   NOT NULL,
    medecin_id      BIGINT   NOT NULL,
    date_heure      DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_ordonnance_consultation (consultation_id),
    KEY fk_ordonnance_medecin (medecin_id),
    CONSTRAINT fk_ordonnance_consultation
        FOREIGN KEY (consultation_id) REFERENCES consultation (id) ON DELETE CASCADE,
    CONSTRAINT fk_ordonnance_medecin
        FOREIGN KEY (medecin_id) REFERENCES medecin (id)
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

INSERT INTO parametre (code, libelle, unite, icone, valeur_min, valeur_max, decimales, obligatoire, ordre) VALUES
    ('POULS',               'Pouls',               'battements/min', 'heart-pulse',      20,  250, 0, TRUE, 1),
    ('TEMPERATURE',         'Température',         '°C',             'thermometer-half', 30,   45, 1, TRUE, 2),
    ('TENSION_SYSTOLIQUE',  'Tension systolique',  'cmHg',           'activity',          5,   30, 1, TRUE, 3),
    ('TENSION_DIASTOLIQUE', 'Tension diastolique', 'cmHg',           'activity',          2,   20, 1, TRUE, 4),
    ('POIDS',               'Poids',               'kg',             'speedometer2',    0.5,  500, 1, TRUE, 5);

INSERT INTO type_medicament (id, libelle) VALUES
    (1, 'Comprimé'),
    (2, 'Gélule'),
    (3, 'Sirop'),
    (4, 'Sachet'),
    (5, 'Injectable'),
    (6, 'Pommade'),
    (7, 'Suppositoire');

INSERT INTO medicament (libelle, type_medicament_id) VALUES
    ('Paracétamol 500 mg', 1),
    ('Ibuprofène 400 mg', 1),
    ('Amoxicilline 500 mg', 2),
    ('Métronidazole 250 mg', 1),
    ('Cotrimoxazole 480 mg', 1),
    ('Oméprazole 20 mg', 2),
    ('Artéméther-luméfantrine 20/120 mg', 1),
    ('Sels de réhydratation orale', 4);

DELETE FROM menu_dynamique WHERE id IN (10, 11, 12, 13, 14, 15);

INSERT INTO menu_dynamique (id, libelle, href, icone, niveau, ordre, idmenu_parent) VALUES
    (10, 'Consultation',          NULL,                'clipboard2-pulse', 1, 2, NULL),
    (11, 'Nouvelle consultation', '/consultations/new', 'plus',             2, 1, 10),
    (12, 'Liste',                 '/consultations',     'list',             2, 2, 10),
    (13, 'Médicament',            NULL,                 'capsule',          1, 3, NULL),
    (14, 'Nouveau médicament',    '/medicaments/new',   'plus',             2, 1, 13),
    (15, 'Liste',                 '/medicaments',       'list',             2, 2, 13);

INSERT INTO user_menu (idmenu, idrole, idutilisateur)
SELECT m.id, r.id, NULL
FROM menu_dynamique m CROSS JOIN role r
WHERE r.code = 'MEDECIN' AND m.id IN (10, 11, 12, 13, 14, 15);
