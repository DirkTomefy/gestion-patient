CREATE DATABASE IF NOT EXISTS gestion_patient
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gestion_patient;

DROP TABLE IF EXISTS ligne_ordonnance;
DROP TABLE IF EXISTS ordonnance;
DROP TABLE IF EXISTS parametre;
DROP TABLE IF EXISTS consultation;
DROP TABLE IF EXISTS medicament;
DROP TABLE IF EXISTS etablissement;
DROP TABLE IF EXISTS user_menu;
DROP TABLE IF EXISTS menu_dynamique;
DROP TABLE IF EXISTS patient;
DROP TABLE IF EXISTS medecin;
DROP TABLE IF EXISTS utilisateur;
DROP TABLE IF EXISTS role;

CREATE TABLE role (
    id      BIGINT      NOT NULL AUTO_INCREMENT,
    code    VARCHAR(30) NOT NULL,
    libelle VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE utilisateur (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    login        VARCHAR(50)  NULL,
    mot_de_passe CHAR(64)     NULL,
    nom          VARCHAR(100) NOT NULL,
    prenom       VARCHAR(150) NULL,
    role_id      BIGINT       NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_utilisateur_login (login),
    KEY fk_utilisateur_role (role_id),
    CONSTRAINT fk_utilisateur_role
        FOREIGN KEY (role_id) REFERENCES role (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE medecin (
    id           BIGINT       NOT NULL,
    specialite   VARCHAR(100) NULL,
    numero_ordre VARCHAR(30)  NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_medecin_numero_ordre (numero_ordre),
    CONSTRAINT fk_medecin_utilisateur
        FOREIGN KEY (id) REFERENCES utilisateur (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE patient (
    id                     BIGINT       NOT NULL,
    sexe                   CHAR(1)      NOT NULL,
    date_naissance         DATE         NOT NULL,
    lieu_naissance         VARCHAR(150) NULL,
    situation_matrimoniale VARCHAR(30)  NULL,
    nationalite            VARCHAR(80)  NULL,
    cin                    VARCHAR(20)  NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_patient_cin (cin),
    CONSTRAINT fk_patient_utilisateur
        FOREIGN KEY (id) REFERENCES utilisateur (id) ON DELETE CASCADE,
    CONSTRAINT ck_patient_sexe CHECK (sexe IN ('M', 'F'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO role (code, libelle) VALUES
    ('PATIENT', 'Patient'),
    ('MEDECIN', 'Médecin');

INSERT INTO utilisateur (login, mot_de_passe, nom, prenom, role_id)
SELECT 'medecin', SHA2('medecin123', 256), 'Rakoto', 'Jean', id
FROM role WHERE code = 'MEDECIN';
INSERT INTO medecin (id, specialite, numero_ordre)
VALUES (LAST_INSERT_ID(), 'Médecine générale', 'ONM-0001');

INSERT INTO utilisateur (nom, prenom, role_id)
SELECT 'Rasoa', 'Marie', id FROM role WHERE code = 'PATIENT';
INSERT INTO patient (id, sexe, date_naissance, lieu_naissance,
                     situation_matrimoniale, nationalite, cin)
VALUES (LAST_INSERT_ID(), 'F', '1990-04-12', 'Antananarivo', 'Marié(e)', 'Malagasy', '101201234567');

INSERT INTO utilisateur (nom, prenom, role_id)
SELECT 'Randria', 'Paul', id FROM role WHERE code = 'PATIENT';
INSERT INTO patient (id, sexe, date_naissance, lieu_naissance,
                     situation_matrimoniale, nationalite, cin)
VALUES (LAST_INSERT_ID(), 'M', '1985-11-03', 'Toamasina', 'Célibataire', 'Malagasy', NULL);

CREATE TABLE menu_dynamique (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    libelle        VARCHAR(100) NOT NULL,
    href           VARCHAR(255) NULL,
    icone          VARCHAR(40)  NULL,
    niveau         INT          NOT NULL DEFAULT 1,
    ordre          INT          NOT NULL DEFAULT 0,
    idmenu_parent  BIGINT       NULL,
    PRIMARY KEY (id),
    KEY fk_menu_parent (idmenu_parent),
    CONSTRAINT fk_menu_parent
        FOREIGN KEY (idmenu_parent) REFERENCES menu_dynamique (id) ON DELETE CASCADE,
    CONSTRAINT ck_menu_niveau CHECK (niveau >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_menu (
    id             BIGINT NOT NULL AUTO_INCREMENT,
    idmenu         BIGINT NOT NULL,
    idrole         BIGINT NULL,
    idutilisateur  BIGINT NULL,
    PRIMARY KEY (id),
    KEY fk_user_menu_menu (idmenu),
    KEY fk_user_menu_role (idrole),
    KEY fk_user_menu_utilisateur (idutilisateur),
    CONSTRAINT fk_user_menu_menu
        FOREIGN KEY (idmenu) REFERENCES menu_dynamique (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_menu_role
        FOREIGN KEY (idrole) REFERENCES role (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_menu_utilisateur
        FOREIGN KEY (idutilisateur) REFERENCES utilisateur (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO menu_dynamique (id, libelle, href, icone, niveau, ordre, idmenu_parent) VALUES
    (1,  'Patient',      NULL,                      'folder',    1, 1, NULL),
    (2,  'Saisie',       '/patients/new',           'user-plus', 2, 1, 1),
    (3,  'Liste',        '/patients',               'users',     2, 2, 1),
    (4,  'Recherche',    NULL,                      'search',    1, 2, NULL),
    (5,  'Par critères', '/patients/search',        'filter',    2, 1, 4),
    (6,  'Femmes',       '/patients/search?sexe=F', 'venus',     2, 2, 4),
    (7,  'Hommes',       '/patients/search?sexe=M', 'mars',      2, 3, 4),
    (8,  'Données',      NULL,                      'database',  1, 3, NULL),
    (9,  'Export JSON',  '/api',                    'download',  2, 1, 8);

INSERT INTO user_menu (idmenu, idrole, idutilisateur) VALUES
    (1, NULL, NULL),
    (2, NULL, NULL),
    (3, NULL, NULL),
    (4, NULL, NULL),
    (5, NULL, NULL),
    (6, NULL, NULL),
    (7, NULL, NULL);

INSERT INTO user_menu (idmenu, idrole, idutilisateur)
SELECT m.id, r.id, NULL
FROM menu_dynamique m CROSS JOIN role r
WHERE r.code = 'MEDECIN' AND m.id IN (8, 9);
