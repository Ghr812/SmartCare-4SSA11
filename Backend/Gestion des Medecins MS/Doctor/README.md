# DOCTOR-SERVICE (SmartCare)

Microservice de gestion des **médecins** et de leurs **disponibilités**, intégré à l'architecture microservices SmartCare.

| Élément | Valeur |
|---|---|
| Port | `8083` |
| Nom dans Eureka | `DOCTOR-SERVICE` |
| Base de données | **MySQL (XAMPP)** `localhost:3306/doctor_db` (tables `doctors`, `doctor_availabilities`), créée automatiquement |
| Stack | Spring Boot 4.2.0, Spring Cloud 2026.0.0, Java 17 |
| Swagger UI | http://localhost:8083/swagger-ui.html |
| Santé | http://localhost:8083/actuator/health |

## Modèle

```
Doctor (1) ──── possède ──── (0..*) DoctorAvailability
```

| Doctor | Type | | DoctorAvailability | Type |
|---|---|---|---|---|
| id | UUID (CHAR 36) | | id | UUID (CHAR 36) |
| userId | UUID (compte dans USER-SERVICE, unique) | | doctorId | UUID (clé étrangère) |
| licenseNumber | String (unique) | | dayOfWeek | String (`MONDAY` … `SUNDAY`) |
| consultationFee | Decimal | | startTime | LocalTime (`HH:mm`) |
| specialty | String | | endTime | LocalTime (`HH:mm`) |

## Architecture du code (`com.awd.doctor`)

| Couche | Classes |
|---|---|
| Controllers | `DoctorController`, `AvailabilityController` |
| Services | `DoctorService` / `DoctorServiceImpl`, `AvailabilityService` / `AvailabilityServiceImpl` |
| Repositories | `DoctorRepository`, `AvailabilityRepository` |
| Entities | `Doctor`, `DoctorAvailability` |
| DTOS | `DoctorRequest`, `DoctorResponse`, `AvailabilityRequest`, `AvailabilityResponse`, `AvailabilityCheckResponse` |
| Exceptions | `GlobalExceptionHandler` (Problem Details), `ResourceNotFoundException` (404), `ConflictException` (409), `BadRequestException` (400) |

## Endpoints

### Médecins
| Action | Méthode | URL | Code |
|---|---|---|---|
| Ajouter | POST | `/api/doctors` | 201 |
| Afficher tous | GET | `/api/doctors` | 200 |
| Rechercher par spécialité | GET | `/api/doctors?specialty=Cardiologie` ou `/api/doctors/specialty/Cardiologie` | 200 |
| Afficher un | GET | `/api/doctors/{id}` | 200 / 404 |
| Par compte utilisateur | GET | `/api/doctors/user/{userId}` | 200 / 404 |
| Modifier | PUT | `/api/doctors/{id}` | 200 / 404 / 409 |
| Supprimer | DELETE | `/api/doctors/{id}` (supprime aussi ses disponibilités) | 204 / 404 |

### Disponibilités
| Action | Méthode | URL | Code |
|---|---|---|---|
| Ajouter | POST | `/api/doctors/{doctorId}/availabilities` | 201 / 404 / 409 |
| Afficher celles d'un médecin | GET | `/api/doctors/{doctorId}/availabilities` | 200 |
| Vérifier (pour APPOINTMENT-SERVICE) | GET | `/api/doctors/{doctorId}/availabilities/check?dateTime=2026-12-07T09:30` | 200 |
| Afficher une | GET | `/api/availabilities/{id}` | 200 / 404 |
| Modifier | PUT | `/api/availabilities/{id}` | 200 / 400 / 409 |
| Supprimer | DELETE | `/api/availabilities/{id}` | 204 / 404 |

### Exemples de corps JSON

Médecin :
```json
{
  "userId": "aaaaaaaa-0000-0000-0000-000000000009",
  "licenseNumber": "TN-NEURO-009",
  "consultationFee": 90.00,
  "specialty": "Neurologie"
}
```

Disponibilité :
```json
{
  "dayOfWeek": "MONDAY",
  "startTime": "09:00",
  "endTime": "12:00"
}
```

## Règles métier
- `userId` et `licenseNumber` uniques → sinon **409**.
- `startTime` doit être avant `endTime` → sinon **400**.
- Deux disponibilités d'un même médecin ne peuvent pas se chevaucher le même jour → **409**.
- La vérification `check` répond `available: true` si l'heure tombe dans un créneau (début inclus, fin exclue).
- Supprimer un médecin supprime ses disponibilités.

## Données d'exemple (`data.sql`)
| id | Spécialité | Disponibilités |
|---|---|---|
| `11111111-1111-1111-1111-111111111111` | Cardiologie | lundi 08:00–12:00, mercredi 14:00–18:00 |
| `22222222-2222-2222-2222-222222222222` | Pédiatrie | mardi 09:00–13:00 |
| `33333333-3333-3333-3333-333333333333` | Dermatologie | vendredi 10:00–16:00 |

## Lancer
1. XAMPP : MySQL démarré (utilisateur `root`, sans mot de passe). La base `doctor_db` est créée au premier lancement.
2. Eureka (`Backend/Eureka/Eurka`, port 8761).
3. Run `DoctorApplication` → `DOCTOR-SERVICE` apparaît sur http://localhost:8761.

## Prochaine étape (diagramme de classe)
`AvailabilityEventPublisher` : publier un `AvailabilityUpdatedEvent(doctorId, updatedAt)` sur RabbitMQ (port 5672) à chaque ajout ou modification de disponibilité.

## Captures
_(à ajouter dans `docs/` : Eureka, Swagger, tests Postman)_
