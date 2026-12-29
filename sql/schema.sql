-- Installation sur serveur vierge uniquement, arrêter à la première erreur.
SET NAMES utf8mb4;
CREATE DATABASE immobilier_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE immobilier_db;
CREATE TABLE utilisateurs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  login VARCHAR(50) NOT NULL UNIQUE,
  mot_de_passe VARCHAR(255) NOT NULL,
  nom_complet VARCHAR(120) NOT NULL,
  email VARCHAR(120) NOT NULL UNIQUE,
  actif BOOLEAN NOT NULL DEFAULT TRUE,
  role VARCHAR(20) NOT NULL,
  CONSTRAINT ck_utilisateur_role CHECK (role IN ('ADMIN','CLIENT'))
);

CREATE TABLE biens (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  proprietaire_id BIGINT NOT NULL,
  reference VARCHAR(30) NOT NULL UNIQUE,
  adresse VARCHAR(255) NOT NULL,
  ville VARCHAR(80) NOT NULL,
  type_bien VARCHAR(40) NOT NULL,
  surface DECIMAL(8,2) NOT NULL,
  loyer_mensuel DECIMAL(12,2) NOT NULL,
  charges DECIMAL(12,2) NOT NULL DEFAULT 0,
  galerie VARCHAR(500),
  image_path VARCHAR(255) NULL,
  statut VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE',
  CONSTRAINT fk_bien_proprietaire FOREIGN KEY (proprietaire_id) REFERENCES utilisateurs(id),
  CONSTRAINT ck_bien_statut CHECK (statut IN ('DISPONIBLE','LOUE','INACTIF'))
);

CREATE TABLE locations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  bien_id BIGINT NOT NULL,
  locataire_id BIGINT NOT NULL,
  date_debut DATE NOT NULL,
  date_fin DATE NULL,
  loyer_mensuel DECIMAL(12,2) NOT NULL,
  statut VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  CONSTRAINT fk_location_bien FOREIGN KEY (bien_id) REFERENCES biens(id),
  CONSTRAINT fk_location_locataire FOREIGN KEY (locataire_id) REFERENCES utilisateurs(id),
  CONSTRAINT ck_location_statut CHECK (statut IN ('ACTIVE','TERMINEE','ANNULEE'))
);

CREATE TABLE paiements (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  location_id BIGINT NOT NULL,
  montant DECIMAL(12,2) NOT NULL,
  date_paiement DATE NOT NULL,
  mode VARCHAR(30) NOT NULL,
  reference_paiement VARCHAR(60) NOT NULL UNIQUE,
  CONSTRAINT fk_paiement_location FOREIGN KEY (location_id) REFERENCES locations(id)
);

CREATE TABLE demandes_location (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  bien_id BIGINT NOT NULL,
  locataire_id BIGINT NOT NULL,
  date_fin DATE,
  date_debut DATE,
  montant_simule DECIMAL(12,2),
  motif_refus VARCHAR(255),
  date_demande DATETIME NOT NULL,
  statut VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
  CONSTRAINT fk_demande_bien FOREIGN KEY (bien_id) REFERENCES biens(id),
  CONSTRAINT fk_demande_locataire FOREIGN KEY (locataire_id) REFERENCES utilisateurs(id)
);

CREATE TABLE demandes_publication (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  demandeur_id BIGINT NOT NULL,
  type_bien VARCHAR(40) NOT NULL,
  adresse VARCHAR(255) NOT NULL,
  ville VARCHAR(80) NOT NULL,
  surface DECIMAL(8,2) NOT NULL,
  loyer_mensuel DECIMAL(12,2) NOT NULL,
  charges DECIMAL(12,2) NOT NULL DEFAULT 0,
  galerie VARCHAR(500),
  image_path VARCHAR(255) NOT NULL,
  statut VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
  motif_refus VARCHAR(255) NULL,
  date_demande DATETIME NOT NULL,
  CONSTRAINT fk_publication_demandeur FOREIGN KEY (demandeur_id) REFERENCES utilisateurs(id)
);

CREATE TABLE favoris (client_id BIGINT NOT NULL, bien_id BIGINT NOT NULL, PRIMARY KEY(client_id,bien_id), FOREIGN KEY(client_id) REFERENCES utilisateurs(id), FOREIGN KEY(bien_id) REFERENCES biens(id));

CREATE TABLE journal_audit (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  action VARCHAR(80) NOT NULL,
  details VARCHAR(255) NOT NULL,
  cree_le TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Comptes fictifs sans accès. Créer les comptes réels via le site.
INSERT INTO utilisateurs(login,mot_de_passe,nom_complet,email,role,actif) VALUES
('admin','PBKDF2-DISABLED','Administrateur','admin@immo.ma','ADMIN',FALSE),
('proprio1','PBKDF2-DISABLED','Sara Propriétaire','sara@immo.ma','CLIENT',FALSE),
('locataire1','PBKDF2-DISABLED','Youssef Locataire','youssef@immo.ma','CLIENT',FALSE);

INSERT INTO biens(proprietaire_id,reference,adresse,ville,type_bien,surface,loyer_mensuel,charges,statut) VALUES
(2,'APT-CASA-001','12 rue des Fleurs, Maarif','Casablanca','Appartement',78,6500,350,'DISPONIBLE'),
(2,'STU-RABAT-002','8 avenue Hassan II','Rabat','Studio',35,3800,150,'DISPONIBLE');

-- 30 annonces fictives. Les références déjà présentes sont conservées.
SET NAMES utf8mb4;
USE immobilier_db;
START TRANSACTION;
INSERT INTO biens (proprietaire_id,reference,adresse,ville,type_bien,surface,loyer_mensuel,charges,statut,image_path)
SELECT u.id,d.ref,d.adresse,d.ville,d.type_bien,d.surface,d.loyer,d.charges,'DISPONIBLE',CONCAT(LOWER(d.ref),'.jpg')
FROM (
  SELECT 'DEMO-MA-001' ref, '12 rue des Amandiers, Gauthier' adresse, 'Casablanca' ville, 'Studio' type_bien, 31 surface, 5200 loyer, 100 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-002' ref, '13 rue des Orangers, Bourgogne' adresse, 'Casablanca' ville, 'Appartement' type_bien, 72 surface, 6900 loyer, 250 charges, 'locataire1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-003' ref, '14 rue du Jasmin, Oasis' adresse, 'Casablanca' ville, 'Villa' type_bien, 190 surface, 15600 loyer, 350 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-004' ref, '15 rue des Amandiers, Agdal' adresse, 'Rabat' ville, 'Studio' type_bien, 33 surface, 4800 loyer, 150 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-005' ref, '16 rue des Orangers, Hassan' adresse, 'Rabat' ville, 'Appartement' type_bien, 75 surface, 6500 loyer, 300 charges, 'locataire1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-006' ref, '17 rue du Jasmin, Souissi' adresse, 'Rabat' ville, 'Maison' type_bien, 120 surface, 8300 loyer, 400 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-007' ref, '18 rue des Amandiers, Guéliz' adresse, 'Marrakech' ville, 'Studio' type_bien, 35 surface, 4400 loyer, 200 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-008' ref, '19 rue des Orangers, Hivernage' adresse, 'Marrakech' ville, 'Appartement' type_bien, 78 surface, 6100 loyer, 350 charges, 'locataire1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-009' ref, '20 rue du Jasmin, Targa' adresse, 'Marrakech' ville, 'Villa' type_bien, 200 surface, 13200 loyer, 450 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-010' ref, '21 rue des Amandiers, Malabata' adresse, 'Tanger' ville, 'Studio' type_bien, 37 surface, 4200 loyer, 250 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-011' ref, '22 rue des Orangers, Iberia' adresse, 'Tanger' ville, 'Appartement' type_bien, 81 surface, 5900 loyer, 400 charges, 'locataire1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-012' ref, '23 rue du Jasmin, Boubana' adresse, 'Tanger' ville, 'Maison' type_bien, 130 surface, 7700 loyer, 500 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-013' ref, '24 rue des Amandiers, Talborjt' adresse, 'Agadir' ville, 'Studio' type_bien, 39 surface, 3600 loyer, 100 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-014' ref, '25 rue des Orangers, Founty' adresse, 'Agadir' ville, 'Appartement' type_bien, 84 surface, 5300 loyer, 250 charges, 'locataire1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-015' ref, '26 rue du Jasmin, Dakhla' adresse, 'Agadir' ville, 'Villa' type_bien, 210 surface, 10800 loyer, 350 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-016' ref, '27 rue des Amandiers, Atlas' adresse, 'Fès' ville, 'Studio' type_bien, 41 surface, 2500 loyer, 150 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-017' ref, '28 rue des Orangers, Champ de Course' adresse, 'Fès' ville, 'Appartement' type_bien, 87 surface, 4200 loyer, 300 charges, 'locataire1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-018' ref, '29 rue du Jasmin, Route Imouzzer' adresse, 'Fès' ville, 'Maison' type_bien, 140 surface, 6000 loyer, 400 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-019' ref, '30 rue des Amandiers, Hamria' adresse, 'Meknès' ville, 'Studio' type_bien, 31 surface, 2300 loyer, 200 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-020' ref, '31 rue des Orangers, Marjane' adresse, 'Meknès' ville, 'Appartement' type_bien, 90 surface, 4000 loyer, 350 charges, 'locataire1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-021' ref, '32 rue du Jasmin, Bassatine' adresse, 'Meknès' ville, 'Villa' type_bien, 220 surface, 6900 loyer, 450 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-022' ref, '33 rue des Amandiers, Al Qods' adresse, 'Oujda' ville, 'Studio' type_bien, 33 surface, 2100 loyer, 250 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-023' ref, '34 rue des Orangers, Lazaret' adresse, 'Oujda' ville, 'Appartement' type_bien, 93 surface, 3800 loyer, 400 charges, 'locataire1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-024' ref, '35 rue du Jasmin, Al Boustane' adresse, 'Oujda' ville, 'Maison' type_bien, 150 surface, 5600 loyer, 500 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-025' ref, '36 rue des Amandiers, Ensanche' adresse, 'Tétouan' ville, 'Studio' type_bien, 35 surface, 2800 loyer, 100 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-026' ref, '37 rue des Orangers, Wilaya' adresse, 'Tétouan' ville, 'Appartement' type_bien, 96 surface, 4500 loyer, 250 charges, 'locataire1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-027' ref, '38 rue du Jasmin, Touilaa' adresse, 'Tétouan' ville, 'Villa' type_bien, 230 surface, 8400 loyer, 350 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-028' ref, '39 rue des Amandiers, Borj' adresse, 'Essaouira' ville, 'Studio' type_bien, 37 surface, 3400 loyer, 150 charges, 'proprio1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-029' ref, '40 rue des Orangers, Médina' adresse, 'Essaouira' ville, 'Appartement' type_bien, 99 surface, 5100 loyer, 300 charges, 'locataire1' titulaire
  UNION ALL
  SELECT 'DEMO-MA-030' ref, '41 rue du Jasmin, Ghazoua' adresse, 'Essaouira' ville, 'Maison' type_bien, 160 surface, 6900 loyer, 400 charges, 'proprio1' titulaire
) d
JOIN utilisateurs u ON u.login=d.titulaire AND u.role='CLIENT'
;
SELECT ROW_COUNT() AS biens_ajoutes;
COMMIT;
SELECT COUNT(*) AS biens_demo,COUNT(DISTINCT ville) AS villes FROM biens WHERE reference LIKE 'DEMO-MA-%';

