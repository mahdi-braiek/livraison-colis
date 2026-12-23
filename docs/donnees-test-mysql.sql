-- Script de données de test pour MySQL (base livraisoncolis)
-- À exécuter après le premier démarrage Spring Boot (Hibernate ddl-auto=update)

USE livraisoncolis;

-- 1. Expéditeurs
INSERT IGNORE INTO expediteur (raison_sociale, email, telephone, adresse, ville, date_inscription) VALUES
('TechStore Tunisie', 'contact@techstore.tn', '71100200', '12 Avenue Habib Bourguiba', 'Tunis', '2026-01-15'),
('Mode Express', 'ventes@modeexpress.tn', '73200300', '45 Rue de la République', 'Sousse', '2026-03-10');

-- 2. Destinataires
INSERT IGNORE INTO destinataire (nom_dest, prenom_dest, telephone, adresse, ville, code_postal) VALUES
('Ben Ali', 'Amine', '55111222', '8 Rue Ibn Khaldoun', 'Ariana', '2080'),
('Trabelsi', 'Sarra', '52333444', '21 Avenue Jean Jaurès', 'Tunis', '1001'),
('Gharbi', 'Youssef', '50555666', '14 Rue de Sfax', 'Sousse', '4000');

-- 3. Livreurs
INSERT IGNORE INTO livreur (nom_liv, prenom_liv, cin, telephone, numero_permis, disponible) VALUES
('Mansouri', 'Karim', '12345678', '22111222', 'TN-PERM-001', TRUE),
('Haddad', 'Nadia', '87654321', '22333444', 'TN-PERM-002', TRUE);

-- 4. Véhicules
INSERT IGNORE INTO vehicule (immatriculation, marque, modele, type_vehicule, capacite_kg, disponible) VALUES
('210-TN-1001', 'Renault', 'Kangoo', 'CAMIONNETTE', 500.0, TRUE),
('210-TN-2002', 'Peugeot', 'Partner', 'VOITURE', 200.0, TRUE);

-- 5. Tournées
INSERT INTO tournee (date_tournee, zone, statut_tournee, livreur_id, vehicule_id)
SELECT '2026-12-23', 'Grand Tunis', 'EN_COURS', l.id, v.id
FROM livreur l, vehicule v
WHERE l.cin = '12345678' AND v.immatriculation = '210-TN-1001'
  AND NOT EXISTS (
      SELECT 1 FROM tournee t WHERE t.date_tournee = '2026-12-23' AND t.zone = 'Grand Tunis'
  );

INSERT INTO tournee (date_tournee, zone, statut_tournee, livreur_id, vehicule_id)
SELECT '2026-12-24', 'Sahel', 'PLANIFIEE', l.id, v.id
FROM livreur l, vehicule v
WHERE l.cin = '87654321' AND v.immatriculation = '210-TN-2002'
  AND NOT EXISTS (
      SELECT 1 FROM tournee t WHERE t.date_tournee = '2026-12-24' AND t.zone = 'Sahel'
  );

-- 6. Facture (pour tester un colis déjà facturé)
INSERT IGNORE INTO facture (numero_facture, date_emission, montant_total, est_payee, expediteur_id)
SELECT 'FAC-2026-0001', '2026-12-20', 11.00, TRUE, e.id
FROM expediteur e
WHERE e.email = 'contact@techstore.tn';

-- 7. Colis (couvrant tous les scénarios : non affecté, en cours, en retard, à facturer, facturé)

-- Colis 1 : ENREGISTRE, non affecté (modifiable / supprimable)
INSERT IGNORE INTO colis (
    reference_colis, description, poids, fragile, montant,
    date_creation, date_livraison_prevue, statut,
    expediteur_id, destinataire_id, tournee_id, facture_id
)
SELECT
    'COL-20261223-TEST0001', 'Clavier mécanique', 1.5, FALSE, 7.25,
    '2026-12-23 09:00:00', '2026-12-26', 'ENREGISTRE',
    e.id, d.id, NULL, NULL
FROM expediteur e, destinataire d
WHERE e.email = 'contact@techstore.tn' AND d.nom_dest = 'Ben Ali' AND d.prenom_dest = 'Amine';

-- Colis 2 : EN_COURS_DE_LIVRAISON, affecté à la tournée Grand Tunis (livreur Karim)
INSERT IGNORE INTO colis (
    reference_colis, description, poids, fragile, montant,
    date_creation, date_livraison_prevue, statut,
    expediteur_id, destinataire_id, tournee_id, facture_id
)
SELECT
    'COL-20261223-TEST0002', 'Écran PC 27 pouces', 4.0, TRUE, 14.00,
    '2026-12-22 10:30:00', '2026-12-23', 'EN_COURS_DE_LIVRAISON',
    e.id, d.id, t.id, NULL
FROM expediteur e, destinataire d, tournee t
WHERE e.email = 'contact@techstore.tn' AND d.nom_dest = 'Trabelsi' AND d.prenom_dest = 'Sarra'
  AND t.date_tournee = '2026-12-23' AND t.zone = 'Grand Tunis';

-- Colis 3 : EN_TRANSIT, en retard (date_livraison_prevue dépassée)
INSERT IGNORE INTO colis (
    reference_colis, description, poids, fragile, montant,
    date_creation, date_livraison_prevue, statut,
    expediteur_id, destinataire_id, tournee_id, facture_id
)
SELECT
    'COL-20261220-TEST0003', 'Veste hiver', 2.0, FALSE, 8.00,
    '2026-12-18 14:00:00', '2026-12-21', 'EN_TRANSIT',
    e.id, d.id, t.id, NULL
FROM expediteur e, destinataire d, tournee t
WHERE e.email = 'ventes@modeexpress.tn' AND d.nom_dest = 'Gharbi' AND d.prenom_dest = 'Youssef'
  AND t.date_tournee = '2026-12-24' AND t.zone = 'Sahel';

-- Colis 4 : LIVRE, non facturé (pour Mariem / colisAFacturer)
INSERT IGNORE INTO colis (
    reference_colis, description, poids, fragile, montant,
    date_creation, date_livraison_prevue, statut,
    expediteur_id, destinataire_id, tournee_id, facture_id
)
SELECT
    'COL-20261219-TEST0004', 'Casque audio', 1.0, TRUE, 9.50,
    '2026-12-19 08:15:00', '2026-12-21', 'LIVRE',
    e.id, d.id, t.id, NULL
FROM expediteur e, destinataire d, tournee t
WHERE e.email = 'contact@techstore.tn' AND d.nom_dest = 'Ben Ali' AND d.prenom_dest = 'Amine'
  AND t.date_tournee = '2026-12-23' AND t.zone = 'Grand Tunis';

-- Colis 5 : LIVRE, déjà facturé
INSERT IGNORE INTO colis (
    reference_colis, description, poids, fragile, montant,
    date_creation, date_livraison_prevue, statut,
    expediteur_id, destinataire_id, tournee_id, facture_id
)
SELECT
    'COL-20261218-TEST0005', 'Souris gaming', 2.0, TRUE, 11.00,
    '2026-12-18 09:00:00', '2026-12-20', 'LIVRE',
    e.id, d.id, t.id, f.id
FROM expediteur e, destinataire d, tournee t, facture f
WHERE e.email = 'contact@techstore.tn' AND d.nom_dest = 'Trabelsi' AND d.prenom_dest = 'Sarra'
  AND t.date_tournee = '2026-12-23' AND t.zone = 'Grand Tunis'
  AND f.numero_facture = 'FAC-2026-0001';

-- 8. Historique de suivi (suivi_colis)
INSERT INTO suivi_colis (statut, date_evenement, lieu, commentaire, colis_id)
SELECT 'ENREGISTRE', '2026-12-23 09:00:00', 'Agence Tunis', 'Colis enregistré', c.id
FROM colis c
WHERE c.reference_colis = 'COL-20261223-TEST0001'
  AND NOT EXISTS (SELECT 1 FROM suivi_colis s WHERE s.colis_id = c.id AND s.statut = 'ENREGISTRE');

INSERT INTO suivi_colis (statut, date_evenement, lieu, commentaire, colis_id)
SELECT 'ENREGISTRE', '2026-12-22 10:30:00', 'Agence Tunis', 'Colis enregistré', c.id
FROM colis c
WHERE c.reference_colis = 'COL-20261223-TEST0002'
  AND NOT EXISTS (SELECT 1 FROM suivi_colis s WHERE s.colis_id = c.id AND s.statut = 'ENREGISTRE');

INSERT INTO suivi_colis (statut, date_evenement, lieu, commentaire, colis_id)
SELECT 'PRIS_EN_CHARGE', '2026-12-22 15:00:00', 'Dépôt Tunis', 'Pris en charge par le dépôt', c.id
FROM colis c
WHERE c.reference_colis = 'COL-20261223-TEST0002'
  AND NOT EXISTS (SELECT 1 FROM suivi_colis s WHERE s.colis_id = c.id AND s.statut = 'PRIS_EN_CHARGE');

INSERT INTO suivi_colis (statut, date_evenement, lieu, commentaire, colis_id)
SELECT 'EN_COURS_DE_LIVRAISON', '2026-12-23 08:45:00', 'Tunis Centre', 'Sorti en tournée', c.id
FROM colis c
WHERE c.reference_colis = 'COL-20261223-TEST0002'
  AND NOT EXISTS (SELECT 1 FROM suivi_colis s WHERE s.colis_id = c.id AND s.statut = 'EN_COURS_DE_LIVRAISON');

INSERT INTO suivi_colis (statut, date_evenement, lieu, commentaire, colis_id)
SELECT 'ENREGISTRE', '2026-12-18 14:00:00', 'Agence Sousse', 'Colis enregistré', c.id
FROM colis c
WHERE c.reference_colis = 'COL-20261220-TEST0003'
  AND NOT EXISTS (SELECT 1 FROM suivi_colis s WHERE s.colis_id = c.id AND s.statut = 'ENREGISTRE');

INSERT INTO suivi_colis (statut, date_evenement, lieu, commentaire, colis_id)
SELECT 'PRIS_EN_CHARGE', '2026-12-19 09:00:00', 'Dépôt Sousse', 'Pris en charge', c.id
FROM colis c
WHERE c.reference_colis = 'COL-20261220-TEST0003'
  AND NOT EXISTS (SELECT 1 FROM suivi_colis s WHERE s.colis_id = c.id AND s.statut = 'PRIS_EN_CHARGE');

INSERT INTO suivi_colis (statut, date_evenement, lieu, commentaire, colis_id)
SELECT 'EN_TRANSIT', '2026-12-20 11:20:00', 'Plateforme Sahel', 'En transit vers destination', c.id
FROM colis c
WHERE c.reference_colis = 'COL-20261220-TEST0003'
  AND NOT EXISTS (SELECT 1 FROM suivi_colis s WHERE s.colis_id = c.id AND s.statut = 'EN_TRANSIT');

INSERT INTO suivi_colis (statut, date_evenement, lieu, commentaire, colis_id)
SELECT 'ENREGISTRE', '2026-12-19 08:15:00', 'Agence Tunis', 'Colis enregistré', c.id
FROM colis c
WHERE c.reference_colis = 'COL-20261219-TEST0004'
  AND NOT EXISTS (SELECT 1 FROM suivi_colis s WHERE s.colis_id = c.id AND s.statut = 'ENREGISTRE');

INSERT INTO suivi_colis (statut, date_evenement, lieu, commentaire, colis_id)
SELECT 'LIVRE', '2026-12-21 13:10:00', 'Ariana', 'Remis au destinataire', c.id
FROM colis c
WHERE c.reference_colis = 'COL-20261219-TEST0004'
  AND NOT EXISTS (SELECT 1 FROM suivi_colis s WHERE s.colis_id = c.id AND s.statut = 'LIVRE');

INSERT INTO suivi_colis (statut, date_evenement, lieu, commentaire, colis_id)
SELECT 'ENREGISTRE', '2026-12-18 09:00:00', 'Agence Tunis', 'Colis enregistré', c.id
FROM colis c
WHERE c.reference_colis = 'COL-20261218-TEST0005'
  AND NOT EXISTS (SELECT 1 FROM suivi_colis s WHERE s.colis_id = c.id AND s.statut = 'ENREGISTRE');

INSERT INTO suivi_colis (statut, date_evenement, lieu, commentaire, colis_id)
SELECT 'LIVRE', '2026-12-20 16:05:00', 'Tunis Centre', 'Remis au destinataire', c.id
FROM colis c
WHERE c.reference_colis = 'COL-20261218-TEST0005'
  AND NOT EXISTS (SELECT 1 FROM suivi_colis s WHERE s.colis_id = c.id AND s.statut = 'LIVRE');
