# Guide de Test - Phase 2 : Authentification

## Prérequis

1. Déployer l'application sur TomEE
2. Exécuter le script SQL `02-insert-test-users.sql` pour créer les utilisateurs de test
3. Utiliser Postman, cURL ou tout autre client HTTP pour tester les endpoints

## Utilisateurs de Test

Tous les utilisateurs ont le même mot de passe : **Password123**

| Username | Password    | Role   | Email                |
|----------|-------------|--------|----------------------|
| admin    | Password123 | ADMIN  | admin@football.com   |
| coach    | Password123 | COACH  | coach@football.com   |
| player   | Password123 | PLAYER | player@football.com  |

---

## Tests des Endpoints

### 1. Test de Connexion (Login)

**Endpoint:** `POST /api/auth/login`

**Corps de la requête (JSON):**
json
{
  "username": "admin",
  "password": "Password123"
}


**Réponse attendue (200 OK):**
json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "userId": 1,
  "username": "admin",
  "email": "admin@football.com",
  "fullName": "Admin System",
  "role": "ADMIN"
}


**Test avec cURL:**
bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Password123"}'


---

### 2. Test d'Inscription (Register)

**Endpoint:** `POST /api/auth/register`

**Corps de la requête (JSON):**
json
{
  "username": "testuser",
  "password": "TestPass123",
  "email": "test@football.com",
  "firstName": "Test",
  "lastName": "User",
  "role": "PLAYER"
}


**Réponse attendue (201 CREATED):**
json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "userId": 4,
  "username": "testuser",
  "email": "test@football.com",
  "fullName": "Test User",
  "role": "PLAYER"
}


**Test avec cURL:**
bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username":"testuser",
    "password":"TestPass123",
    "email":"test@football.com",
    "firstName":"Test",
    "lastName":"User",
    "role":"PLAYER"
  }'


---

### 3. Test du Statut (Endpoint Protégé)

**Endpoint:** `GET /api/auth/status`

**Headers requis:**

Authorization: Bearer <votre_token_jwt>


**Réponse attendue (200 OK):**
json
{
  "message": "Authentifié avec succès",
  "timestamp": 1234567890123
}


**Test avec cURL:**
bash
# Remplacez <TOKEN> par le token reçu lors du login
curl -X GET http://localhost:8080/api/auth/status \
  -H "Authorization: Bearer <TOKEN>"


---

## Cas de Test à Vérifier

### Cas de Succès ✅

1. **Login avec identifiants valides**
   - Utilisateur admin, coach, player
   - Vérifier que le token est retourné
   - Vérifier que les informations utilisateur sont correctes

2. **Inscription avec données valides**
   - Nouveau username unique
   - Email unique
   - Mot de passe fort (8+ caractères, majuscule, minuscule, chiffre)
   - Vérifier que l'utilisateur est créé et le token retourné

3. **Accès à un endpoint protégé avec token valide**
   - Utiliser le token reçu lors du login
   - Vérifier que la requête est acceptée

### Cas d'Erreur ❌

1. **Login avec identifiants invalides**
   - Mauvais username → 401 Unauthorized
   - Mauvais password → 401 Unauthorized
   - Compte désactivé → 401 Unauthorized

2. **Inscription avec données invalides**
   - Username déjà existant → 400 Bad Request
   - Email déjà existant → 400 Bad Request
   - Mot de passe faible → 400 Bad Request
   - Champs manquants → 400 Bad Request

3. **Accès à un endpoint protégé sans token**
   - Pas de header Authorization → 401 Unauthorized
   - Token malformé → 401 Unauthorized
   - Token expiré → 401 Unauthorized

---

## Collection Postman

Vous pouvez importer cette collection dans Postman pour tester facilement :

json
{
  "info": {
    "name": "Football Management - Auth",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Login Admin",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"username\": \"admin\",\n  \"password\": \"Password123\"\n}"
        },
        "url": {
          "raw": "http://localhost:8080/api/auth/login",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "auth", "login"]
        }
      }
    },
    {
      "name": "Register New User",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"username\": \"newuser\",\n  \"password\": \"NewPass123\",\n  \"email\": \"newuser@football.com\",\n  \"firstName\": \"New\",\n  \"lastName\": \"User\",\n  \"role\": \"PLAYER\"\n}"
        },
        "url": {
          "raw": "http://localhost:8080/api/auth/register",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "auth", "register"]
        }
      }
    },
    {
      "name": "Check Status (Protected)",
      "request": {
        "method": "GET",
        "header": [
          {
            "key": "Authorization",
            "value": "Bearer {{token}}"
          }
        ],
        "url": {
          "raw": "http://localhost:8080/api/auth/status",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "auth", "status"]
        }
      }
    }
  ]
}

