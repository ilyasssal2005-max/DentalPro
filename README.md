# DentaGest

Application de bureau pour la gestion d'un cabinet dentaire : patients, dossiers médicaux, rendez-vous, consultations, ordonnances, certificats, factures et paiements.

Projet académique — EMSI, 4IIR, 2026/2027. Encadrant : Omar El Midaoui.

## Fonctionnalités

- Connexion, inscription avec validation par l'administrateur, rôles (Administrateur, Médecin, Secrétaire)
- Tableau de bord d'accueil avec mini-calendrier et alertes
- Patients, dossiers médicaux et antécédents
- Agenda hebdomadaire : créer, confirmer, annuler et replanifier un rendez-vous
- Consultations et catalogue des actes
- Ordonnances et certificats médicaux, avec export PDF
- Factures, paiements et situation financière du patient
- Thème clair et thème sombre

## Technologies

Java 21 · Swing (FlatLaf) · JDBC · MySQL · Maven · Lombok · OpenPDF

## Installation

### Prérequis

- JDK 21 ou plus récent
- MySQL
- IntelliJ IDEA (recommandé)

### 1. Cloner le projet

```bash
git clone https://github.com/ilyasssal2005-max/DentalPro.git
cd DentalPro
```

### 2. Créer la base de données

Les scripts sont dans `src/main/resources/db/`. Sur une base neuve, les exécuter dans cet ordre :

1. `schema_dentagest.sql` (il s'arrête à la table `factures`, c'est attendu)
2. `dosmedtable.sql`
3. `antectable.sql`
4. `rdvtable.sql`
5. `actestable.sql`
6. `consultable.sql`
7. `certiftable.sql`
8. `ordonnancetable.sql`
9. `schema_dentagest.sql` une deuxième fois

### 3. Configurer la connexion

Dans `src/main/resources/application.properties` :

```properties
dataSource.url  = jdbc:mysql://localhost:3306/dentagest
dataSource.user = root
dataSource.pass = votre_mot_de_passe
```

Ne poussez pas votre mot de passe sur GitHub.

### 4. Lancer l'application

Ouvrir le projet dans IntelliJ IDEA, laisser Maven télécharger les dépendances, puis exécuter `ma.dentalPro.App`.

## Comptes de test

Créés automatiquement au premier lancement (pour la démonstration uniquement) :

| Rôle | Identifiant | Mot de passe |
|---|---|---|
| Administrateur | `admin` | `admin123` |
| Secrétaire | `sara` | `secret12` |
| Médecin | `karim` | `secret12` |

## Structure

```
src/main/java/ma/dentalPro/
├── config/       assemblage (ApplicationContext) et connexion JDBC
├── domain/       entités et énumérations
├── repository/   accès aux données (interfaces et implémentations)
├── service/      règles métier
├── shared/       exceptions, mots de passe, export PDF
└── ui/           écrans Swing et contrôleurs
```

## Tests

Les classes `Test*.java` sont des programmes à exécuter un par un (bouton Run). Elles utilisent la base configurée : lancez l'application une fois avant, pour créer les comptes de test.

## Équipe

| Membre | Module |
|---|---|
| Ilyass Salim | Patients, dossiers médicaux et antécédents |
| Nouhaila Tounsi | Accueil et tableau de bord |
| Soufiane Attouri | Agenda et rendez-vous |
| Wissal Ait Ettalb | Consultations et actes |
| Abderahman Achhab | Authentification, administration et ordonnances |
| Mohammed Taha Lahrach | Factures, paiements et certificats |
