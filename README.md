# Gestion des Services Universitaires

Projet Java 17 + JavaFX + MySQL + JDBC.

## Fonctionnalités
- Un seul compte administrateur, créé automatiquement si aucun administrateur n'existe.
- Inscription de plusieurs étudiants.
- Connexion et redirection vers l'espace correspondant au rôle.
- Dépôt et consultation des demandes par l'étudiant.
- Consultation de toutes les demandes par l'administrateur.
- Traitement d'une demande avec changement de statut, historique et notification.
- Consultation et marquage des notifications comme lues.
- Persistance des données dans MySQL.

## Préparation
1. Installer JDK 17 ou supérieur et MySQL Server.
2. Créer la base :
   ```sql
   CREATE DATABASE gestion_services_universitaires
   CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
3. Configurer les variables d'environnement (ou modifier les valeurs par défaut dans `database/ConnexionBD.java`) :
   - `GSU_DB_URL` : `jdbc:mysql://localhost:3306/gestion_services_universitaires?serverTimezone=UTC`
   - `GSU_DB_USER` : utilisateur MySQL (par défaut `root`)
   - `GSU_DB_PASSWORD` : mot de passe MySQL
   - `GSU_ADMIN_EMAIL` : `admin@universite.ma`
   - `GSU_ADMIN_PASSWORD` : `Admin@1234`
4. Lancer depuis le dossier contenant `pom.xml` :
   ```bash
   mvn clean javafx:run
   ```

Au premier démarrage, les tables sont créées et un compte administrateur est inséré si la table administrateur est vide. Changez le mot de passe par défaut avant toute utilisation réelle.

## Organisation
Les packages du projet initial sont conservés : `model`, `interfaces`, `gestion`, `exceptions`, `fichiers`, `view`, `main`. Les packages `database` et `dao` sont ajoutés pour séparer JDBC de l'interface graphique.

## Note pédagogique / sécurité
Pour rester simple et lisible dans le cadre du projet, les mots de passe sont stockés en clair dans cette version pédagogique. Pour un vrai service, il faut les hacher (Argon2 ou BCrypt), utiliser des requêtes préparées (déjà utilisées ici), limiter les droits MySQL et ne jamais publier les identifiants de base de données.
