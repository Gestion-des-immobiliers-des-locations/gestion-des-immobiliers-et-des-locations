# Démonstration • ImmoGestion

Utiliser deux sessions indépendantes, par exemple une fenêtre normale pour CLIENT et une fenêtre privée pour ADMIN. Préparer un bien de démonstration disponible appartenant à un autre compte. Éviter de clôturer un vrai contrat pour la présentation.

## 1. Montrer les droits
En tant que client, essayer /gestion-immobilier/admin/statistiques et /gestion-immobilier/paiements. Les deux routes doivent répondre 403. Montrer ensuite le profil, les favoris et la proposition de bien avec plusieurs photos. Ouvrir Publications côté admin. Accepter une proposition ou la refuser avec un motif.

## 2. Montrer la transaction EJB
Choisir un bien et une période commençant aujourd’hui. Envoyer le paiement simulé. Dans Mes demandes, montrer le statut en attente. Comme administrateur, ouvrir Locations et accepter. Revenir au compte client, puis ouvrir Mon espace. Vérifier le contrat et le montant.

GestionAdminService.traiterLocation et PaiementService.enregistrer utilisent REQUIRED. La transaction englobe le contrat, le paiement et le changement du statut du bien. AuditService.journaliser utilise REQUIRES_NEW. La trace décrit une tentative, y compris si le paiement échoue.

## 3. Montrer la transaction RMI
Ouvrir Statistiques. Vérifier le message vert indiquant RMI. Les revenus incluent les simulations. Dans Administration puis Contrats, saisir le mot de passe du compte ADMIN pour le contrat de test déjà commencé. Cliquer sur Terminer et libérer. Montrer la trace COMMIT du serveur puis actualiser le catalogue côté client. Le bien est de nouveau disponible.

LocationRmiServiceImpl.transaction désactive l’autocommit et contrôle le rôle. La clôture verrouille le contrat, modifie sa date et son statut, puis libère le bien. Si l’un des changements échoue, rollback annule l’ensemble.

## 4. Vérifier les résultats dans MySQL

~~~sql
USE immobilier_db;
SELECT b.reference,b.statut,l.id,l.statut,l.date_debut,l.date_fin,p.montant
FROM biens b JOIN locations l ON l.bien_id=b.id
LEFT JOIN paiements p ON p.location_id=l.id ORDER BY l.id DESC;
SELECT action,details,cree_le FROM journal_audit ORDER BY id DESC LIMIT 10;
SELECT statut,COUNT(*) FROM demandes_location GROUP BY statut;
~~~

## Contrôles effectués sur des données temporaires
- EJB avec référence de paiement déjà utilisée. La demande est restée en attente, le bien disponible et aucun contrat supplémentaire ne subsistait. La tentative a été conservée. Sans le doublon, le contrat et son paiement simulé de 3 000 DH ont été créés.
- RMI avec un bien de test volontairement marqué inactif. La mise à jour du contrat a été annulée et le serveur a affiché ROLLBACK. Après rétablissement du statut loué, le serveur a validé la clôture et le catalogue a de nouveau présenté le bien.
- Mot de passe administrateur incorrect. La clôture a été rejetée.
- Les données de ces essais ont été retirées. Les tests ne modifient pas la consigne de présentation. Pour reproduire les erreurs, travailler sur une copie isolée de la base.
