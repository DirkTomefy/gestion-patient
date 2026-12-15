USE gestion_patient;
SET NAMES utf8mb4;

DROP TABLE IF EXISTS parametre_ancien;
CREATE TABLE parametre_ancien AS
SELECT consultation_id, pouls, temperature, tension_systolique, tension_diastolique, poids
FROM parametre
WHERE consultation_id IS NOT NULL;

DROP TABLE IF EXISTS consultation_fille;
DROP TABLE IF EXISTS parametre;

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

INSERT INTO parametre (code, libelle, unite, icone, valeur_min, valeur_max, decimales, obligatoire, ordre) VALUES
    ('POULS',               'Pouls',               'battements/min', 'heart-pulse',      20,  250, 0, TRUE, 1),
    ('TEMPERATURE',         'Température',         '°C',             'thermometer-half', 30,   45, 1, TRUE, 2),
    ('TENSION_SYSTOLIQUE',  'Tension systolique',  'cmHg',           'activity',          5,   30, 1, TRUE, 3),
    ('TENSION_DIASTOLIQUE', 'Tension diastolique', 'cmHg',           'activity',          2,   20, 1, TRUE, 4),
    ('POIDS',               'Poids',               'kg',             'speedometer2',    0.5,  500, 1, TRUE, 5);

INSERT INTO consultation_fille (consultation_id, parametre_id, valeur)
SELECT a.consultation_id, p.id,
       CASE p.code
           WHEN 'POULS'               THEN a.pouls
           WHEN 'TEMPERATURE'         THEN a.temperature
           WHEN 'TENSION_SYSTOLIQUE'  THEN a.tension_systolique
           WHEN 'TENSION_DIASTOLIQUE' THEN a.tension_diastolique
           WHEN 'POIDS'               THEN a.poids
       END
FROM parametre_ancien a
CROSS JOIN parametre p;

DROP TABLE parametre_ancien;

DELETE FROM menu_dynamique WHERE id IN (13, 14, 15);

INSERT INTO menu_dynamique (id, libelle, href, icone, niveau, ordre, idmenu_parent) VALUES
    (13, 'Médicament',         NULL,               'capsule', 1, 3, NULL),
    (14, 'Nouveau médicament', '/medicaments/new', 'plus',    2, 1, 13),
    (15, 'Liste',              '/medicaments',     'list',    2, 2, 13);

INSERT INTO user_menu (idmenu, idrole, idutilisateur)
SELECT m.id, r.id, NULL
FROM menu_dynamique m CROSS JOIN role r
WHERE r.code = 'MEDECIN' AND m.id IN (13, 14, 15);
