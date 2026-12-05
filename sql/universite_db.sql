CREATE DATABASE IF NOT EXISTS universite_db CHARACTER SET utf8mb4;
USE universite_db;

DROP TABLE IF EXISTS cours_item;
DROP TABLE IF EXISTS enseignant;
DROP TABLE IF EXISTS etudiant;

CREATE TABLE enseignant (
    id          VARCHAR(10) PRIMARY KEY,
    nom         VARCHAR(100) NOT NULL,
    prenom      VARCHAR(100) NOT NULL,
    departement VARCHAR(100) NOT NULL,
    grade       ENUM('Assistant', 'Maître de conférences', 'Professeur') NOT NULL
) CHARACTER SET utf8mb4;

CREATE TABLE cours_item (
    id            VARCHAR(10) PRIMARY KEY,
    titre         VARCHAR(150) NOT NULL,
    departement   VARCHAR(100) NOT NULL,
    credits       INT NOT NULL CHECK (credits BETWEEN 1 AND 30),
    semestre      INT NOT NULL CHECK (semestre BETWEEN 1 AND 6),
    optionnel     BOOLEAN NOT NULL DEFAULT FALSE,
    enseignant_id VARCHAR(10) NOT NULL,
    FOREIGN KEY (enseignant_id) REFERENCES enseignant(id)
) CHARACTER SET utf8mb4;

CREATE TABLE etudiant (
    id               VARCHAR(10) PRIMARY KEY,
    nom              VARCHAR(100) NOT NULL,
    prenom           VARCHAR(100) NOT NULL,
    email            VARCHAR(150) NOT NULL UNIQUE,
    filiere          VARCHAR(100) NOT NULL,
    date_inscription DATE NOT NULL,
    moyenne          DECIMAL(4,2) NOT NULL CHECK (moyenne BETWEEN 0 AND 20),
    actif            BOOLEAN NOT NULL DEFAULT TRUE
) CHARACTER SET utf8mb4;

INSERT INTO enseignant VALUES
('E001', 'Haddad', 'Mohamed', 'Informatique', 'Professeur'),
('E002', 'Karray', 'Leila', 'Informatique', 'Maître de conférences'),
('E003', 'Bouaziz', 'Nabil', 'Mathématiques', 'Professeur'),
('E004', 'Chaabane', 'Ines', 'Gestion', 'Assistant');

INSERT INTO cours_item VALUES
('C001', 'Programmation Java', 'Informatique', 6, 1, FALSE, 'E001'),
('C002', 'Bases de données', 'Informatique', 5, 2, FALSE, 'E002'),
('C003', 'Algèbre linéaire', 'Mathématiques', 4, 1, FALSE, 'E003'),
('C004', 'Technologies XML', 'Informatique', 3, 2, TRUE, 'E001'),
('C005', 'Gestion de projet', 'Gestion', 3, 2, TRUE, 'E004');

INSERT INTO etudiant VALUES
('S001', 'Ben Salah', 'Amal', 'amal.bensalah@univ.tn', 'Génie Logiciel', '2024-09-15', 15.50, TRUE),
('S002', 'Trabelsi', 'Karim', 'karim.trabelsi@univ.tn', 'Génie Logiciel', '2022-09-12', 9.75, FALSE),
('S003', 'Gharbi', 'Sana', 'sana.gharbi@univ.tn', 'Mathématiques Appliquées', '2025-09-10', 13.20, TRUE),
('S004', 'Mansouri', 'Youssef', 'youssef.mansouri@univ.tn', 'Gestion', '2025-09-10', 16.80, TRUE);
