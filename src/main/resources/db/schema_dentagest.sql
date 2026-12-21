CREATE SCHEMA IF NOT EXISTS dentagest
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE dentagest;

CREATE TABLE IF NOT EXISTS patients (
                                        id_patient     BIGINT NOT NULL AUTO_INCREMENT,
                                        nom            VARCHAR(100) NOT NULL,
    prenom         VARCHAR(100) NOT NULL,
    telephone      VARCHAR(20),
    email          VARCHAR(150),
    adresse        VARCHAR(255),
    date_naissance DATE,
    CONSTRAINT pk_patients PRIMARY KEY (id_patient)
    );
