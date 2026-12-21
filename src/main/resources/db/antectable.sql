USE dentagest;

CREATE TABLE IF NOT EXISTS antecedents (
                                           id_antecedent BIGINT NOT NULL AUTO_INCREMENT,
                                           patient_id    BIGINT NOT NULL,
                                           categorie     ENUM('ALLERGIE','PATHOLOGIE','INTERVENTION') NOT NULL,
    type          VARCHAR(150) NOT NULL,
    CONSTRAINT pk_antecedents PRIMARY KEY (id_antecedent),
    CONSTRAINT fk_antecedents_patient FOREIGN KEY (patient_id)
    REFERENCES patients (id_patient) ON DELETE CASCADE
    );