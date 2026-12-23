USE gestion_patient;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS type_medicament (
    id      BIGINT       NOT NULL AUTO_INCREMENT,
    libelle VARCHAR(50)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_type_medicament_libelle (libelle)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO type_medicament (id, libelle) VALUES
    (1, 'Comprimé'),
    (2, 'Gélule'),
    (3, 'Sirop'),
    (4, 'Sachet'),
    (5, 'Injectable'),
    (6, 'Pommade'),
    (7, 'Suppositoire');

ALTER TABLE medicament ADD COLUMN type_medicament_id BIGINT NULL;

UPDATE medicament SET type_medicament_id = CASE
    WHEN libelle IN ('Amoxicilline 500 mg', 'Oméprazole 20 mg') THEN 2
    WHEN libelle = 'Sels de réhydratation orale' THEN 4
    ELSE 1
END;

ALTER TABLE medicament
    MODIFY type_medicament_id BIGINT NOT NULL,
    ADD KEY fk_medicament_type (type_medicament_id),
    ADD CONSTRAINT fk_medicament_type
        FOREIGN KEY (type_medicament_id) REFERENCES type_medicament (id);
