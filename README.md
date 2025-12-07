# ⚽ Football Team Management System

Application complète de gestion d'équipe de football développée avec Jakarta EE 10.

## 📋 Description

Cette application permet de gérer tous les aspects d'une équipe de football professionnelle :
- 👥 Gestion des joueurs et du staff
- 🏃 Suivi des entraînements et présences
- ⚽ Gestion des matchs et statistiques
- 📊 Analyses de performances
- 📦 Gestion du matériel sportif
- 📢 Système d'annonces et communication
- 🔐 Authentification sécurisée avec JWT

## 🛠️ Technologies utilisées

### Backend
- **Jakarta EE 10** (Web Profile)
- **Hibernate 6.2.13** (JPA implementation)
- **SQLite 3.45** (Base de données)
- **JAX-RS 3.1** (API REST)
- **CDI 4.0** (Injection de dépendances)
- **Bean Validation 3.0**
- **JWT (io.jsonwebtoken)** pour l'authentification
- **BCrypt** pour le hashage des mots de passe

### Serveur d'application
- **Apache TomEE 9.1.2+** (recommandé)
- **WildFly 27+** (alternative)

### Build
- **Maven 3.9+**
- **Java 17+**

## 📁 Structure du projet

\`\`\`
football-management/
├── src/main/
│   ├── java/com/football/
│   │   ├── config/         # Configuration (JAX-RS, CORS)
│   │   ├── model/          # Entités JPA
│   │   ├── repository/     # DAOs / Repositories
│   │   ├── service/        # Services métier
│   │   ├── rest/           # API REST (Resources)
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── security/       # JWT, Filters
│   │   ├── util/           # Utilitaires
│   │   └── exception/      # Gestion des exceptions
│   ├── resources/
│   │   ├── META-INF/
│   │   │   └── persistence.xml
│   │   └── application.properties
│   └── webapp/
│       ├── WEB-INF/
│       │   ├── web.xml
│       │   └── beans.xml
│       └── index.html
└── pom.xml
\`\`\`

## 🚀 Installation et démarrage

### Prérequis
- Java 17 ou supérieur
- Maven 3.9 ou supérieur
- Apache TomEE 9.1.2+ ou WildFly 27+

### Étapes d'installation

1. **Cloner le projet**
\`\`\`bash
git clone [URL_DU_REPO]
cd football-management
\`\`\`

2. **Compiler le projet**
\`\`\`bash
mvn clean install
\`\`\`

3. **Déployer sur TomEE (option 1)**
\`\`\`bash
mvn tomee:run
\`\`\`

4. **Déployer manuellement (option 2)**
# ===============================
# SCRIPT DE DÉPLOIEMENT UNIVERSEL
# ===============================

# --- 1️⃣ Définir JAVA_HOME temporairement ---
# Windows PowerShell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.4.7-hotspot"

# Linux/macOS (bash/zsh)
# export JAVA_HOME=/chemin/vers/jdk

# Vérifier la version de Java
java -version
mvn -version

# --- 2️⃣ Se placer dans le dossier du projet ---
cd "C:\Chemin\Vers\Le_projet
# Linux/macOS : cd /chemin/vers/projet

# --- 3️⃣ Compiler et packager avec Maven ---
mvn clean package

# Vérifier que le WAR a été créé
if (Test-Path "target\football-management.war") {
    Write-Host "Fichier WAR généré avec succès."
} else {
    Write-Host "Erreur : WAR non trouvé !"
    exit
}

# --- 4️⃣ Déployer le WAR dans TomEE ---
$TOMEE_PATH = "C:\Program Files\Apache\TomEE\apache-tomee-plus-10.1.2\webapps\"
copy "target\football-management.war" $TOMEE_PATH -Force
# Linux/macOS : cp target/football-management.war /chemin/vers/tomee/webapps/

# --- 5️⃣ Lancer TomEE ---
cd "C:\Program Files\Apache\TomEE\apache-tomee-plus-10.1.2\bin"
./startup.bat
# Linux/macOS : ./startup.sh

Write-Host "Déploiement terminé. Accédez à l'application : http://localhost:8080/football-management"

# --- 6️⃣ Arrêter TomEE ---
# ./shutdown.bat (Windows)
# ./shutdown.sh (Linux/macOS)


## 📡 API REST

### Authentification
\`\`\`http
POST /api/auth/login
POST /api/auth/register
\`\`\`

### Joueurs
\`\`\`http
GET    /api/players
GET    /api/players/{id}
POST   /api/players
PUT    /api/players/{id}
DELETE /api/players/{id}
\`\`\`

### Entraînements
\`\`\`http
GET  /api/trainings
POST /api/trainings
PUT  /api/trainings/{id}
\`\`\`

### Matchs
\`\`\`http
GET  /api/matches
POST /api/matches
PUT  /api/matches/{id}/result
\`\`\`

## 🔐 Sécurité

L'application utilise JWT (JSON Web Tokens) pour l'authentification :

1. **Login** : Envoyez `username` et `password` à `/api/auth/login`
2. **Réponse** : Vous recevez un token JWT
3. **Requêtes** : Incluez le token dans l'en-tête : `Authorization: Bearer <token>`

Les mots de passe sont hashés avec BCrypt (10 rounds).

## 🗄️ Base de données

La base de données SQLite est créée automatiquement au premier démarrage.
Fichier : `football_management.db`

Le schéma est généré automatiquement par Hibernate (mode `update`).

## 🧪 Tests

Exécuter les tests unitaires :
\`\`\`bash
mvn test
\`\`\`

## 📦 Build pour production

1. **Modifier la configuration**
   - Changer `jwt.secret` dans `application.properties`
   - Mettre `app.dev.mode=false`
   - Configurer HTTPS

2. **Build du WAR**
\`\`\`bash
mvn clean package -Pprod
\`\`\`

3. **Déployer le fichier WAR**
Le fichier `target/football-management.war` est prêt pour le déploiement.

## 🔧 Configuration

### Configuration de la datasource (TomEE)

Créer/modifier `conf/tomee.xml` :
\`\`\`xml
<Resource id="footballDB" type="DataSource">
    JdbcDriver org.sqlite.JDBC
    JdbcUrl jdbc:sqlite:football_management.db
    UserName 
    Password 
</Resource>
\`\`\`

### Variables d'environnement

Les variables suivantes peuvent être configurées :
- `JWT_SECRET` : Clé secrète JWT
- `DATABASE_PATH` : Chemin de la base SQLite
- `APP_DEV_MODE` : Mode développement (true/false)

## 📝 Bonnes pratiques implémentées

✅ Architecture en couches (Presentation → Service → Repository → Entity)
✅ Injection de dépendances avec CDI
✅ Gestion transactionnelle avec JTA
✅ Validation avec Bean Validation
✅ Gestion des exceptions avec ExceptionMapper
✅ Sécurité JWT + BCrypt
✅ CORS configuré pour API REST
✅ Commentaires Javadoc complets
✅ Logs structurés

## 🐛 Dépannage

### Erreur de connexion à la base de données
- Vérifier que le driver SQLite est bien dans le classpath
- Vérifier les permissions d'écriture sur le répertoire

### Erreur 404 sur les endpoints
- Vérifier que l'application est bien déployée
- Vérifier l'URL : `http://localhost:8080/football-management/api/`

### Erreur CORS
- Vérifier que le `CorsFilter` est bien configuré dans `web.xml`
- En production, remplacer `*` par l'URL exacte du frontend