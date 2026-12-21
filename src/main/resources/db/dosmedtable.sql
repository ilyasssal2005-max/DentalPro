USE dentagest;

CREATE TABLE IF NOT EXISTS dossiers_medicaux (
                                                 id_dossier             BIGINT NOT NULL AUTO_INCREMENT,
                                                 patient_id             BIGINT NOT NULL,
                                                 medecin_traitant_id    BIGINT NULL,
                                                 date_creation          DATE NOT NULL,
                                                 groupe_sanguin         VARCHAR(3),
    observations_generales TEXT,
    CONSTRAINT pk_dossiers PRIMARY KEY (id_dossier),
    CONSTRAINT uq_dossiers_patient UNIQUE (patient_id),
    CONSTRAINT fk_dossiers_patient FOREIGN KEY (patient_id)
    REFERENCES patients (id_patient) ON DELETE CASCADE,
    CONSTRAINT fk_dossiers_medecin FOREIGN KEY (medecin_traitant_id)
    REFERENCES utilisateurs (id_utilisateur) ON DELETE SET NULL
    );