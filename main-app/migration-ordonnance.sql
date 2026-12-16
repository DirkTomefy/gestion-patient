USE gestion_patient;
SET NAMES utf8mb4;

ALTER TABLE ordonnance
    ADD COLUMN medecin_id BIGINT NULL AFTER consultation_id,
    ADD COLUMN date_heure DATETIME NULL AFTER medecin_id;

UPDATE ordonnance o
JOIN consultation c ON c.id = o.consultation_id
SET o.medecin_id = c.medecin_id,
    o.date_heure = c.date_heure;

ALTER TABLE ordonnance
    MODIFY medecin_id BIGINT NOT NULL,
    MODIFY date_heure DATETIME NOT NULL,
    ADD KEY fk_ordonnance_medecin (medecin_id),
    ADD CONSTRAINT fk_ordonnance_medecin FOREIGN KEY (medecin_id) REFERENCES medecin (id);
