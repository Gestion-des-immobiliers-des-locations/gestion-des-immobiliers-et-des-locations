# ImmoGestion • Groupe 2
Application répartie de gestion immobilière et de location. Les services EJB de WildFly et les objets distants Java RMI utilisent la même base MySQL.

## Sur la machine déjà configurée
Conserver la base existante. Ne pas réexécuter schema.sql. Lancer MySQL et WildFly puis lancer-statistiques.cmd si les processus RMI ne tournent pas encore. Ouvrir http://127.0.0.1:8080/gestion-immobilier/accueil et utiliser les comptes habituels.

## Installation sur un poste vierge
1. Installer le JDK 21, Maven, MySQL et WildFly 42. Le projet cible Java 17. Dans Eclipse, importer le dossier contenant pom.xml avec Existing Maven Projects. Éviter deux projets du même nom dans un workspace.
2. Sur une instance MySQL sans base immobilier_db, exécuter sql/schema.sql en UTF-8 avec un compte d’installation. Arrêter à la première erreur. Les huit tables et les 32 annonces sont incluses. Créer séparément un compte MySQL immobilier_app sur localhost avec un mot de passe privé et les droits SELECT, INSERT, UPDATE et DELETE sur immobilier_db.*. Les comptes métier de démonstration admin, proprio1 et locataire1 sont distincts du compte JDBC. Ces trois comptes fictifs sont désactivés dans le script public. Créer un nouveau compte client sur le site pour tester. Pour choisir ses propres comptes, s’inscrire via le site puis faire attribuer ADMIN à un compte par le responsable de la base, sur son identifiant numérique exact.
3. Démarrer WildFly en mode standalone. Installer le pilote MySQL Connector/J et configurer la datasource java:/MySqlDS avec jdbc:mysql://127.0.0.1:3306/immobilier_db et le compte JDBC. Vérifier la connexion. Copier les photos de immo-images dans standalone/data/immo-images. Seules les 30 photos de démonstration sont fournies.
4. Définir IMMO_DB_PASSWORD pour le processus RMI ou créer le fichier privé .immo-db-password dans le profil de l’utilisateur Windows, contenant ce seul mot de passe. IMMO_DB_USER et IMMO_DB_URL permettent d’adapter la connexion. Ne pas publier les fichiers privés ni les clés. Le serveur RMI et WildFly utilisent le même profil local pour lire .immo-stats-token, généré au démarrage.
5. Depuis la racine, définir WILDFLY_HOME puis lancer dans PowerShell

~~~powershell
mvn package
& "$env:WILDFLY_HOME/bin/jboss-cli.bat" --connect --file=configurer-wildfly.cli
& "$env:WILDFLY_HOME/bin/jboss-cli.bat" --connect "--command=deploy target/gestion-immobilier.war --force"
.\lancer-statistiques.cmd
~~~

Le script CLI ajoute le domaine ImmoGestion pour Undertow et EJB. Il autorise l’identité fournie par Jakarta Security pour cette application. Si le serveur demande un rechargement, le faire avant le déploiement. Garder le terminal RMI ouvert. Le lancement démarre RmiServer et StatistiquesClient. En cas de conflit, contrôler les ports et éviter les doublons. Le registre écoute sur 127.0.0.1 au port 1102. Les objets distants emploient des ports locaux dynamiques. Le client expose une passerelle locale sur le port 1103.

## Choix d’architecture
- Le visiteur peut filtrer les offres et ouvrir un compte. Le rôle CLIENT réunit propriétaire et locataire. Les EJB assurent les opérations fréquentes du site, notamment le profil, les favoris, les photos et le suivi des demandes. Les services utilisent JPA et EntityManager.
- Le rôle ADMIN décide des publications et locations. La validation EJB réunit contrat, paiement simulé et réservation du bien dans une seule transaction. La passerelle transmet la clôture et les statistiques à des objets distants indépendants. Ce choix permet de montrer les mêmes données dans deux processus avec deux modes transactionnels. ADMIN utilise donc les deux technologies.
- La Servlet contacte le client Java par HTTP local authentifié. Ce client utilise le registre et les interfaces Remote. Cette séparation évite de désactiver le filtre de désérialisation de WildFly. Si RMI est indisponible, les statistiques affichent l’origine EJB. La clôture échoue explicitement et il faut vérifier l’état du contrat avant de réessayer.
- Les rôles proviennent du compte MySQL vérifié côté serveur. IdentiteWeb communique les groupes à WildFly. CompteFiltre revalide le compte. Les annotations RolesAllowed contrôlent les appels EJB. Paiements et Journal sont des interfaces locales. La clôture exige à nouveau le mot de passe administrateur et consomme un jeton à usage unique valable 60 secondes.
- Le service RMI de création directe reste disponible dans RmiClientAgent pour la console administrateur. Il ne simule aucun règlement. Le parcours web standard passe par une demande client.
- Le paiement est fictif. La date de départ est exclue. Le montant hors charges est calculé par mois et au prorata du mois incomplet. La libération est manuelle. Le projet est destiné à une démonstration locale.

## Livrables
- docs/cas-utilisation.svg, docs/classes.svg, docs/schema-bdd.svg et leurs sources PlantUML
- docs/demonstration.md pour les vérifications
- src/main/java/ma/immobilier pour le domaine, les Servlets, les EJB et RMI
- src/main/webapp pour les vues JSP
- sql/schema.sql pour une installation neuve
