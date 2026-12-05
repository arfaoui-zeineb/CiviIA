# Scénarios de test Swagger — CiviIA

> Guide généré depuis les spécifications OpenAPI exposées par les services. Les exemples sont des gabarits : adaptez les identifiants, valeurs métier et états aux données présentes dans vos bases.

## Accès et règles de test

- Swagger central : [http://localhost:8090/swagger-ui.html](http://localhost:8090/swagger-ui.html). Dans la liste en haut de page, choisissez le service voulu. Les liens depuis Eureka sélectionnent maintenant directement le service dans ce Swagger central.
- Via Swagger central, les requêtes partent vers `http://localhost:8090` avec les chemins API indiqués ici, **sans préfixe de nom de service**.
- Cliquez sur une opération, puis **Try it out**, renseignez les paramètres, collez le JSON fourni s’il y en a un, puis cliquez **Execute**. Contrôlez le code HTTP et le corps retourné.
- Pour les tests de création, gardez l’identifiant retourné. Testez ensuite la lecture et la mise à jour; ne supprimez que les ressources de test créées pour le scénario.
- Si Swagger demande une authentification, utilisez **Authorize** avec un token valide. Pour un upload `multipart/form-data`, sélectionnez un fichier dans le champ binaire.
- Les codes HTTP ci-dessous sont ceux annoncés par OpenAPI. Les erreurs métier 4xx sont possibles lorsque l’identifiant, l’état, la capacité ou une autre précondition n’est pas valide.

## Résumé

| Service | Base API directe | Opérations |
|---|---|---:|
| Citizen Engagement Service | `http://localhost:8083` | 29 |
| Infrastructure Service | `http://localhost:8182` | 10 |
| Intervention Service | `http://localhost:8085` | 20 |
| Municipal Communication & Events Service | `http://localhost:8081` | 32 |
| Report Service | `http://localhost:8086` | 20 |
| Resource Logistics Service | `http://localhost:8087` | 80 |
| Urban Insights Prediction Service | `http://localhost:8088` | 0 route métier |

**Total : 191 opérations** OpenAPI pour les six services API. Urban Insights expose une spécification sans route métier.

## Citizen Engagement Service

- Swagger : [ouvrir Citizen Engagement Service](http://localhost:8090/swagger-ui.html?urls.primaryName=Citizen%20Engagement%20Service)
- API directe : `http://localhost:8083`
- API via Gateway : `http://localhost:8090` (mêmes chemins ci-dessous)

### GET `/api/comments`

**Scénario :** getAllComments. Tester `GET /api/comments` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/comments`

**Scénario :** createComment. Tester `POST /api/comments` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "postId": 1,
  "parentCommentId": 1,
  "userId": 1,
  "type": "DISCUSSION",
  "rating": 1,
  "content": "Description de test Swagger CiviIA"
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/comments/{id}`

**Scénario :** getCommentById. Tester `GET /api/comments/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/comments/{id}`

**Scénario :** updateComment. Tester `PUT /api/comments/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "postId": 1,
  "parentCommentId": 1,
  "userId": 1,
  "type": "DISCUSSION",
  "rating": 1,
  "content": "Description de test Swagger CiviIA"
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/comments/{id}`

**Scénario :** deleteComment. Tester `DELETE /api/comments/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/comments/post/{postId}`

**Scénario :** getCommentsByPostId. Tester `GET /api/comments/post/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.postId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/complaints`

**Scénario :** getAllComplaints. Tester `GET /api/complaints` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/complaints`

**Scénario :** createComplaint. Tester `POST /api/complaints` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "evaluationId": 1,
  "userId": 1,
  "reason": "Description de test Swagger CiviIA",
  "resolution": "string"
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/complaints/{id}`

**Scénario :** getComplaintById. Tester `GET /api/complaints/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/complaints/{id}`

**Scénario :** updateComplaint. Tester `PUT /api/complaints/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "evaluationId": 1,
  "userId": 1,
  "reason": "Description de test Swagger CiviIA",
  "resolution": "string"
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/complaints/{id}`

**Scénario :** deleteComplaint. Tester `DELETE /api/complaints/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/complaints/evaluation/{evaluationId}`

**Scénario :** getComplaintsByEvaluationId. Tester `GET /api/complaints/evaluation/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.evaluationId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/confirmations`

**Scénario :** getAllConfirmations. Tester `GET /api/confirmations` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/confirmations`

**Scénario :** createConfirmation. Tester `POST /api/confirmations` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "postId": 1,
  "userId": 1
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/confirmations/{postId}/{userId}`

**Scénario :** getConfirmation. Tester `GET /api/confirmations/1/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.postId` (integer, obligatoire) : exemple `1`.
- `path.userId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### DELETE `/api/confirmations/{postId}/{userId}`

**Scénario :** deleteConfirmation. Tester `DELETE /api/confirmations/1/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.postId` (integer, obligatoire) : exemple `1`.
- `path.userId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/confirmations/post/{postId}`

**Scénario :** getByPostId_1. Tester `GET /api/confirmations/post/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.postId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/posts`

**Scénario :** getAllPosts. Tester `GET /api/posts` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/posts`

**Scénario :** createPost. Tester `POST /api/posts` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "incidentId": 1,
  "authorId": 1,
  "title": "DEMO-CIVIA-TEST",
  "content": "Description de test Swagger CiviIA",
  "latitude": 36.8065,
  "longitude": 10.1815,
  "categoryId": 1
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/posts/{id}`

**Scénario :** getPostById. Tester `GET /api/posts/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/posts/{id}`

**Scénario :** updatePost. Tester `PUT /api/posts/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "incidentId": 1,
  "authorId": 1,
  "title": "DEMO-CIVIA-TEST",
  "content": "Description de test Swagger CiviIA",
  "latitude": 36.8065,
  "longitude": 10.1815,
  "categoryId": 1
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/posts/{id}`

**Scénario :** deletePost. Tester `DELETE /api/posts/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/posts/incident/{incidentId}`

**Scénario :** getPostByIncidentId. Tester `GET /api/posts/incident/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.incidentId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/subscriptions`

**Scénario :** getAllSubscriptions. Tester `GET /api/subscriptions` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/subscriptions`

**Scénario :** createSubscription. Tester `POST /api/subscriptions` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "postId": 1,
  "userId": 1,
  "channel": "EMAIL",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/subscriptions/{postId}/{userId}`

**Scénario :** getSubscription. Tester `GET /api/subscriptions/1/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.postId` (integer, obligatoire) : exemple `1`.
- `path.userId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/subscriptions/{postId}/{userId}`

**Scénario :** updateSubscription. Tester `PUT /api/subscriptions/1/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.postId` (integer, obligatoire) : exemple `1`.
- `path.userId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "postId": 1,
  "userId": 1,
  "channel": "EMAIL",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/subscriptions/{postId}/{userId}`

**Scénario :** deleteSubscription. Tester `DELETE /api/subscriptions/1/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.postId` (integer, obligatoire) : exemple `1`.
- `path.userId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/subscriptions/post/{postId}`

**Scénario :** getByPostId. Tester `GET /api/subscriptions/post/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.postId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

## Infrastructure Service

- Swagger : [ouvrir Infrastructure Service](http://localhost:8090/swagger-ui.html?urls.primaryName=Infrastructure%20Service)
- API directe : `http://localhost:8182`
- API via Gateway : `http://localhost:8090` (mêmes chemins ci-dessous)

### GET `/api/equipments`

**Scénario :** list. Tester `GET /api/equipments` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `query.zone` (string, facultatif) : exemple `"string"`.
- `query.type` (string, facultatif) : exemple `"STREET_LIGHT"`.
- `query.status` (string, facultatif) : exemple `"IN_SERVICE"`.
- `query.lat` (number, facultatif) : exemple `36.8065`.
- `query.lng` (number, facultatif) : exemple `1`.
- `query.radiusKm` (number, facultatif) : exemple `1`.
- `query.pageable` (object, obligatoire) : exemple `{"page":1,"size":1,"sort":["string"]}`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/equipments`

**Scénario :** create. Tester `POST /api/equipments` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "reference": "string",
  "type": "STREET_LIGHT",
  "zone": "string",
  "latitude": 36.8065,
  "longitude": 10.1815,
  "status": "IN_SERVICE",
  "installationDate": "2026-12-10"
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/equipments/{id}`

**Scénario :** get_1. Tester `GET /api/equipments/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (string, obligatoire) : exemple `"1"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/equipments/{id}`

**Scénario :** update_1. Tester `PUT /api/equipments/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (string, obligatoire) : exemple `"1"`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "reference": "string",
  "type": "STREET_LIGHT",
  "zone": "string",
  "latitude": 36.8065,
  "longitude": 10.1815,
  "status": "IN_SERVICE",
  "installationDate": "2026-12-10"
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/equipments/{id}`

**Scénario :** deactivate. Tester `DELETE /api/equipments/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (string, obligatoire) : exemple `"1"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 204 (No Content).

### GET `/api/equipments/{id}/maintenance-records`

**Scénario :** list_1. Tester `GET /api/equipments/1/maintenance-records` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (string, obligatoire) : exemple `"1"`.
- `query.pageable` (object, obligatoire) : exemple `{"page":1,"size":1,"sort":["string"]}`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/equipments/{id}/maintenance-records`

**Scénario :** add. Tester `POST /api/equipments/1/maintenance-records` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Paramètres**
- `path.id` (string, obligatoire) : exemple `"1"`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "date": "2026-12-10",
  "description": "Description de test Swagger CiviIA",
  "cost": 1,
  "interventionId": "1"
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/maintenance-records/{id}`

**Scénario :** get. Tester `GET /api/maintenance-records/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (string, obligatoire) : exemple `"1"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/maintenance-records/{id}`

**Scénario :** update. Tester `PUT /api/maintenance-records/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (string, obligatoire) : exemple `"1"`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "date": "2026-12-10",
  "description": "Description de test Swagger CiviIA",
  "cost": 1,
  "interventionId": "1"
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/maintenance-records/{id}`

**Scénario :** delete. Tester `DELETE /api/maintenance-records/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (string, obligatoire) : exemple `"1"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 204 (No Content).

## Intervention Service

- Swagger : [ouvrir Intervention Service](http://localhost:8090/swagger-ui.html?urls.primaryName=Intervention%20Service)
- API directe : `http://localhost:8085`
- API via Gateway : `http://localhost:8090` (mêmes chemins ci-dessous)

### PUT `/api/intervention-assignments/{id}`

**Scénario :** Mettre à jour une affectation. Tester `PUT /api/intervention-assignments/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "employeeId": 1,
  "role": "OPEN"
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/intervention-assignments/{id}`

**Scénario :** Retirer une affectation. Tester `DELETE /api/intervention-assignments/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### DELETE `/api/intervention-evidence/{id}`

**Scénario :** Supprimer une preuve. Tester `DELETE /api/intervention-evidence/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/intervention-resources/{id}`

**Scénario :** Mettre à jour une ressource liée. Tester `PUT /api/intervention-resources/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "resourceId": 1,
  "quantity": 1
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/intervention-resources/{id}`

**Scénario :** Retirer une ressource d'une intervention. Tester `DELETE /api/intervention-resources/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/intervention-tasks/{id}`

**Scénario :** Mettre à jour une tâche. Tester `PUT /api/intervention-tasks/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "description": "Description de test Swagger CiviIA",
  "status": "PENDING",
  "dueDate": "2026-12-10T10:00:00Z"
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/intervention-tasks/{id}`

**Scénario :** Supprimer une tâche. Tester `DELETE /api/intervention-tasks/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/interventions`

**Scénario :** Lister les interventions. Tester `GET /api/interventions` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/interventions`

**Scénario :** Créer une intervention. Tester `POST /api/interventions` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "incidentId": 1,
  "departmentId": 1,
  "title": "DEMO-CIVIA-TEST",
  "description": "Description de test Swagger CiviIA",
  "plannedAt": "2026-12-10T10:00:00Z",
  "status": "PLANNED"
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/interventions/{id}`

**Scénario :** Consulter une intervention. Tester `GET /api/interventions/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/interventions/{id}`

**Scénario :** Mettre à jour une intervention. Tester `PUT /api/interventions/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "incidentId": 1,
  "departmentId": 1,
  "title": "DEMO-CIVIA-TEST",
  "description": "Description de test Swagger CiviIA",
  "plannedAt": "2026-12-10T10:00:00Z",
  "status": "PLANNED"
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/interventions/{id}`

**Scénario :** Annuler une intervention. Tester `DELETE /api/interventions/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/interventions/{interventionId}/assignments`

**Scénario :** Lister les affectations d'une intervention. Tester `GET /api/interventions/1/assignments` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.interventionId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/interventions/{interventionId}/assignments`

**Scénario :** Affecter un employé à une intervention. Tester `POST /api/interventions/1/assignments` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Paramètres**
- `path.interventionId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "employeeId": 1,
  "role": "OPEN"
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/interventions/{interventionId}/evidence`

**Scénario :** Lister les preuves d'une intervention. Tester `GET /api/interventions/1/evidence` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.interventionId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/interventions/{interventionId}/evidence`

**Scénario :** Ajouter une preuve à une intervention. Tester `POST /api/interventions/1/evidence` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Paramètres**
- `path.interventionId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "imageUrl": "https://example.com/civia-test.jpg",
  "description": "Description de test Swagger CiviIA"
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/interventions/{interventionId}/resources`

**Scénario :** Lister les ressources d'une intervention. Tester `GET /api/interventions/1/resources` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.interventionId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/interventions/{interventionId}/resources`

**Scénario :** Ajouter une ressource à une intervention. Tester `POST /api/interventions/1/resources` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Paramètres**
- `path.interventionId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "resourceId": 1,
  "quantity": 1
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/interventions/{interventionId}/tasks`

**Scénario :** Lister les tâches d'une intervention. Tester `GET /api/interventions/1/tasks` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.interventionId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/interventions/{interventionId}/tasks`

**Scénario :** Ajouter une tâche à une intervention. Tester `POST /api/interventions/1/tasks` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Paramètres**
- `path.interventionId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "description": "Description de test Swagger CiviIA",
  "status": "PENDING",
  "dueDate": "2026-12-10T10:00:00Z"
}
```

**Réponses annoncées :** 200 (OK).

## Municipal Communication & Events Service

- Swagger : [ouvrir Municipal Communication & Events Service](http://localhost:8090/swagger-ui.html?urls.primaryName=Municipal%20Communication%20%26%20Events%20Service)
- API directe : `http://localhost:8081`
- API via Gateway : `http://localhost:8090` (mêmes chemins ci-dessous)

### GET `/api/v1/announcements`

**Scénario :** Get announcements with filtering (category, department, status, priority) and pagination. Tester `GET /api/v1/announcements` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `query.categoryId` (integer, facultatif) : exemple `1`.
- `query.departmentId` (integer, facultatif) : exemple `1`.
- `query.status` (string, facultatif) : exemple `"DRAFT"`.
- `query.priority` (string, facultatif) : exemple `"LOW"`.
- `query.pageable` (object, obligatoire) : exemple `{"page":1,"size":1,"sort":["string"]}`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/v1/announcements`

**Scénario :** Create a new announcement in DRAFT status. Tester `POST /api/v1/announcements` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "categoryId": 1,
  "departmentId": 1,
  "eventId": 1,
  "title": "DEMO-CIVIA-TEST",
  "content": "Description de test Swagger CiviIA",
  "priority": "LOW",
  "expiresAt": "2026-12-10T10:00:00Z"
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/v1/announcements/{id}`

**Scénario :** Get an announcement by ID. Tester `GET /api/v1/announcements/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/v1/announcements/{id}`

**Scénario :** Update an announcement. Tester `PUT /api/v1/announcements/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "categoryId": 1,
  "departmentId": 1,
  "eventId": 1,
  "title": "DEMO-CIVIA-TEST",
  "content": "Description de test Swagger CiviIA",
  "priority": "LOW",
  "expiresAt": "2026-12-10T10:00:00Z"
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/v1/announcements/{id}`

**Scénario :** Delete an announcement. Tester `DELETE /api/v1/announcements/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/v1/announcements/{id}/archive`

**Scénario :** Archive an announcement. Tester `POST /api/v1/announcements/1/archive` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/v1/announcements/{id}/attachments`

**Scénario :** Get all attachments for an announcement. Tester `GET /api/v1/announcements/1/attachments` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/v1/announcements/{id}/attachments`

**Scénario :** Upload and attach a file to an announcement. Tester `POST /api/v1/announcements/1/attachments` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** facultatif — `multipart/form-data`.

Dans Swagger, sélectionnez un fichier dans le champ binaire et complétez les autres champs.

**Réponses annoncées :** 200 (OK).

### DELETE `/api/v1/announcements/{id}/attachments/{attachmentId}`

**Scénario :** Delete an attachment. Tester `DELETE /api/v1/announcements/1/attachments/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.
- `path.attachmentId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/v1/announcements/{id}/publish`

**Scénario :** Publish an announcement (DRAFT -> PUBLISHED). Tester `POST /api/v1/announcements/1/publish` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/v1/categories`

**Scénario :** Get all categories (paginated). Tester `GET /api/v1/categories` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `query.pageable` (object, obligatoire) : exemple `{"page":1,"size":1,"sort":["string"]}`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/v1/categories`

**Scénario :** Create a category. Tester `POST /api/v1/categories` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "name": "DEMO-CIVIA-TEST",
  "description": "Description de test Swagger CiviIA",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/v1/categories/{id}`

**Scénario :** Get a category by ID. Tester `GET /api/v1/categories/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/v1/categories/{id}`

**Scénario :** Update a category (full replacement). Tester `PUT /api/v1/categories/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "name": "DEMO-CIVIA-TEST",
  "description": "Description de test Swagger CiviIA",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/v1/categories/{id}`

**Scénario :** Delete a category. Tester `DELETE /api/v1/categories/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/v1/events`

**Scénario :** Get events with filtering (category, department, status, dates) and pagination. Tester `GET /api/v1/events` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `query.categoryId` (integer, facultatif) : exemple `1`.
- `query.departmentId` (integer, facultatif) : exemple `1`.
- `query.status` (string, facultatif) : exemple `"DRAFT"`.
- `query.startDate` (string, facultatif) : exemple `"2026-12-10T10:00:00Z"`.
- `query.endDate` (string, facultatif) : exemple `"2026-12-10T10:00:00Z"`.
- `query.pageable` (object, obligatoire) : exemple `{"page":1,"size":1,"sort":["string"]}`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/v1/events`

**Scénario :** Create an event in DRAFT status. Tester `POST /api/v1/events` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "categoryId": 1,
  "venueId": 1,
  "departmentId": 1,
  "title": "DEMO-CIVIA-TEST",
  "description": "Description de test Swagger CiviIA",
  "startDate": "2026-12-10T10:00:00Z",
  "endDate": "2026-12-10T10:00:00Z",
  "capacity": 1
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/v1/events/{id}`

**Scénario :** Get an event by ID. Tester `GET /api/v1/events/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/v1/events/{id}`

**Scénario :** Update an event. Tester `PUT /api/v1/events/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "categoryId": 1,
  "venueId": 1,
  "departmentId": 1,
  "title": "DEMO-CIVIA-TEST",
  "description": "Description de test Swagger CiviIA",
  "startDate": "2026-12-10T10:00:00Z",
  "endDate": "2026-12-10T10:00:00Z",
  "capacity": 1
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/v1/events/{id}`

**Scénario :** Delete an event. Tester `DELETE /api/v1/events/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/v1/events/{id}/cancel`

**Scénario :** Cancel an event. Tester `POST /api/v1/events/1/cancel` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/v1/events/{id}/close`

**Scénario :** Close an event. Tester `POST /api/v1/events/1/close` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/v1/events/{id}/open`

**Scénario :** Open an event for citizen registrations. Tester `POST /api/v1/events/1/open` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/v1/events/{id}/registrations`

**Scénario :** Get list of registrations for an event. Tester `GET /api/v1/events/1/registrations` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.
- `query.pageable` (object, obligatoire) : exemple `{"page":1,"size":1,"sort":["string"]}`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/v1/events/{id}/registrations`

**Scénario :** Register authenticated citizen to an event (userId extracted from JWT). Tester `POST /api/v1/events/1/registrations` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### DELETE `/api/v1/events/{id}/registrations`

**Scénario :** Cancel current citizen registration for an event (via DELETE). Tester `DELETE /api/v1/events/1/registrations` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/v1/events/{id}/registrations/cancel`

**Scénario :** Cancel current citizen registration for an event (via POST). Tester `POST /api/v1/events/1/registrations/cancel` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/v1/venues`

**Scénario :** Get all venues (paginated). Tester `GET /api/v1/venues` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `query.pageable` (object, obligatoire) : exemple `{"page":1,"size":1,"sort":["string"]}`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/v1/venues`

**Scénario :** Create a venue. Tester `POST /api/v1/venues` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "name": "DEMO-CIVIA-TEST",
  "address": "string",
  "latitude": 36.8065,
  "longitude": 10.1815,
  "capacity": 1
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/v1/venues/{id}`

**Scénario :** Get a venue by ID. Tester `GET /api/v1/venues/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/v1/venues/{id}`

**Scénario :** Update a venue (full replacement). Tester `PUT /api/v1/venues/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "name": "DEMO-CIVIA-TEST",
  "address": "string",
  "latitude": 36.8065,
  "longitude": 10.1815,
  "capacity": 1
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/v1/venues/{id}`

**Scénario :** Delete a venue. Tester `DELETE /api/v1/venues/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

## Report Service

- Swagger : [ouvrir Report Service](http://localhost:8090/swagger-ui.html?urls.primaryName=Report%20Service)
- API directe : `http://localhost:8086`
- API via Gateway : `http://localhost:8090` (mêmes chemins ci-dessous)

### GET `/api/v1/report-categories`

**Scénario :** Get all report categories (paginated). Tester `GET /api/v1/report-categories` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `query.page` (integer, facultatif) : Zero-based page index (0..N); exemple `0`.
- `query.size` (integer, facultatif) : The size of the page to be returned; exemple `20`.
- `query.sort` (array, facultatif) : Sorting criteria in the format: property,(asc|desc). Default sort order is ascending. Multiple sort criteria are supported.; exemple `["name,ASC"]`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (Page of report categories).

### POST `/api/v1/report-categories`

**Scénario :** Create a new report category. Tester `POST /api/v1/report-categories` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "name": "DEMO-CIVIA-TEST"
}
```

**Réponses annoncées :** 201 (Category created successfully); 400 (Validation error); 409 (Category name already exists).

### GET `/api/v1/report-categories/{id}`

**Scénario :** Get a report category by ID. Tester `GET /api/v1/report-categories/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (Report category found); 404 (Category not found).

### PUT `/api/v1/report-categories/{id}`

**Scénario :** Update an existing report category. Tester `PUT /api/v1/report-categories/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "name": "DEMO-CIVIA-TEST"
}
```

**Réponses annoncées :** 200 (Category updated successfully); 400 (Validation error); 404 (Category not found); 409 (Category name already exists).

### DELETE `/api/v1/report-categories/{id}`

**Scénario :** Delete a report category. Tester `DELETE /api/v1/report-categories/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 204 (Category deleted successfully); 404 (Category not found); 409 (Category is associated with existing reports).

### GET `/api/v1/reports`

**Scénario :** Search and list reports. Tester `GET /api/v1/reports` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Détail :** Paginated list of reports with optional filters on status, category, user, equipment, date range and title keyword.

**Paramètres**
- `query.status` (string, facultatif) : Filter by status; exemple `"SUBMITTED"`.
- `query.categoryId` (integer, facultatif) : Filter by category ID; exemple `1`.
- `query.userId` (integer, facultatif) : Filter by citizen user ID; exemple `1`.
- `query.equipmentId` (string, facultatif) : Filter by equipment ID; exemple `"1"`.
- `query.createdFrom` (string, facultatif) : Created from (ISO 8601); exemple `"2026-12-10T10:00:00Z"`.
- `query.createdTo` (string, facultatif) : Created to (ISO 8601); exemple `"2026-12-10T10:00:00Z"`.
- `query.search` (string, facultatif) : Search keyword in title; exemple `"string"`.
- `query.page` (integer, facultatif) : Zero-based page index (0..N); exemple `0`.
- `query.size` (integer, facultatif) : The size of the page to be returned; exemple `20`.
- `query.sort` (array, facultatif) : Sorting criteria in the format: property,(asc|desc). Default sort order is ascending. Multiple sort criteria are supported.; exemple `["createdAt,DESC"]`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (Page of reports).

### POST `/api/v1/reports`

**Scénario :** Create a new report. Tester `POST /api/v1/reports` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Détail :** Creates a report in SUBMITTED status and records a ReportCreated outbox event.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "title": "DEMO-CIVIA-TEST",
  "description": "Description de test Swagger CiviIA",
  "latitude": 36.8065,
  "longitude": 10.1815,
  "categoryId": 1,
  "userId": 1,
  "equipmentId": "1",
  "imageUrls": [
    "https://example.com/civia-test.jpg"
  ]
}
```

**Réponses annoncées :** 201 (Report created successfully); 400 (Validation failed); 404 (Category not found).

### GET `/api/v1/reports/{id}`

**Scénario :** Get report details by ID. Tester `GET /api/v1/reports/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Détail :** Returns full details of a report including category and images.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (Report found); 404 (Report not found).

### PUT `/api/v1/reports/{id}`

**Scénario :** Replace report details. Tester `PUT /api/v1/reports/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Détail :** Replaces title, description, coordinates, category, and equipment. Status cannot be modified.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "title": "DEMO-CIVIA-TEST",
  "description": "Description de test Swagger CiviIA",
  "latitude": 36.8065,
  "longitude": 10.1815,
  "categoryId": 1,
  "equipmentId": "1"
}
```

**Réponses annoncées :** 200 (Report updated); 400 (Validation failed); 404 (Report or Category not found).

### PATCH `/api/v1/reports/{id}`

**Scénario :** Partially update report. Tester `PATCH /api/v1/reports/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Détail :** Partially updates non-null fields. Status cannot be modified.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "title": "DEMO-CIVIA-TEST",
  "description": "Description de test Swagger CiviIA",
  "latitude": 36.8065,
  "longitude": 10.1815,
  "categoryId": 1,
  "equipmentId": "1"
}
```

**Réponses annoncées :** 200 (Report patched); 400 (Validation failed); 404 (Report or Category not found).

### DELETE `/api/v1/reports/{id}`

**Scénario :** Delete report by ID. Tester `DELETE /api/v1/reports/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 204 (Report deleted); 404 (Report not found).

### POST `/api/v1/reports/{id}/close`

**Scénario :** Close report. Tester `POST /api/v1/reports/1/close` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Détail :** Transitions status from RESOLVED to CLOSED.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (Report closed); 404 (Report not found); 422 (Invalid status transition).

### POST `/api/v1/reports/{id}/reject`

**Scénario :** Reject report. Tester `POST /api/v1/reports/1/reject` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Détail :** Transitions status from SUBMITTED or VALIDATED to REJECTED.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (Report rejected); 404 (Report not found); 422 (Invalid status transition).

### POST `/api/v1/reports/{id}/resolve`

**Scénario :** Resolve report. Tester `POST /api/v1/reports/1/resolve` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Détail :** Transitions status from IN_PROGRESS to RESOLVED.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (Report resolved); 404 (Report not found); 422 (Invalid status transition).

### POST `/api/v1/reports/{id}/start`

**Scénario :** Start report intervention. Tester `POST /api/v1/reports/1/start` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Détail :** Transitions status from VALIDATED to IN_PROGRESS.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (Intervention started); 404 (Report not found); 422 (Invalid status transition).

### POST `/api/v1/reports/{id}/validate`

**Scénario :** Validate report. Tester `POST /api/v1/reports/1/validate` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Détail :** Transitions status from SUBMITTED to VALIDATED.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (Report validated); 404 (Report not found); 422 (Invalid status transition).

### GET `/api/v1/reports/{reportId}/history`

**Scénario :** Get status history of a report. Tester `GET /api/v1/reports/1/history` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Détail :** Read-only audit history of report status changes, ordered by changedAt ascending, paginated.

**Paramètres**
- `path.reportId` (integer, obligatoire) : exemple `1`.
- `query.page` (integer, facultatif) : Zero-based page index (0..N); exemple `0`.
- `query.size` (integer, facultatif) : The size of the page to be returned; exemple `20`.
- `query.sort` (array, facultatif) : Sorting criteria in the format: property,(asc|desc). Default sort order is ascending. Multiple sort criteria are supported.; exemple `["changedAt,ASC"]`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (Page of history records); 404 (Report not found).

### GET `/api/v1/reports/{reportId}/images`

**Scénario :** Get images of a report. Tester `GET /api/v1/reports/1/images` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.reportId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (List of images); 404 (Report not found).

### POST `/api/v1/reports/{reportId}/images`

**Scénario :** Attach an image to a report. Tester `POST /api/v1/reports/1/images` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Détail :** Stores Cloudinary URL metadata.

**Paramètres**
- `path.reportId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "cloudinaryUrl": "https://example.com/civia-test.jpg",
  "takenAt": "2026-12-10T10:00:00Z"
}
```

**Réponses annoncées :** 201 (Image attached successfully); 400 (Validation error); 404 (Report not found).

### DELETE `/api/v1/reports/{reportId}/images/{imageId}`

**Scénario :** Delete an image from a report. Tester `DELETE /api/v1/reports/1/images/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.reportId` (integer, obligatoire) : exemple `1`.
- `path.imageId` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 204 (Image removed); 404 (Report or image not found).

## Resource Logistics Service

- Swagger : [ouvrir Resource Logistics Service](http://localhost:8090/swagger-ui.html?urls.primaryName=Resource%20Logistics%20Service)
- API directe : `http://localhost:8087`
- API via Gateway : `http://localhost:8090` (mêmes chemins ci-dessous)

### GET `/api/reservations`

**Scénario :** getAllReservations. Tester `GET /api/reservations` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/reservations`

**Scénario :** addReservation. Tester `POST /api/reservations` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "resourceId": 1,
  "teamId": 1,
  "interventionId": 1,
  "startDateTime": "2026-12-10T10:00:00Z",
  "endDateTime": "2026-12-10T10:00:00Z",
  "status": "PENDING",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/reservations/{id}`

**Scénario :** getReservationById_1. Tester `GET /api/reservations/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/reservations/{id}`

**Scénario :** updateReservation_1. Tester `PUT /api/reservations/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "resourceId": 1,
  "teamId": 1,
  "interventionId": 1,
  "startDateTime": "2026-12-10T10:00:00Z",
  "endDateTime": "2026-12-10T10:00:00Z",
  "status": "PENDING",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/reservations/{id}`

**Scénario :** cancelReservation_1. Tester `DELETE /api/reservations/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/reservations/addReservation`

**Scénario :** addReservation_2. Tester `POST /api/reservations/addReservation` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "resourceId": 1,
  "teamId": 1,
  "interventionId": 1,
  "startDateTime": "2026-12-10T10:00:00Z",
  "endDateTime": "2026-12-10T10:00:00Z",
  "status": "PENDING",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/reservations/checkAvailability`

**Scénario :** checkAvailability_1. Tester `GET /api/reservations/checkAvailability` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `query.resourceId` (integer, obligatoire) : exemple `1`.
- `query.startDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.
- `query.endDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/reservations/confirmReservation`

**Scénario :** reserve_3. Tester `POST /api/reservations/confirmReservation` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "resourceId": 1,
  "teamId": 1,
  "interventionId": 1,
  "startDateTime": "2026-12-10T10:00:00Z",
  "endDateTime": "2026-12-10T10:00:00Z",
  "status": "PENDING",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/reservations/deleteReservation/{id}`

**Scénario :** cancelReservation_2. Tester `DELETE /api/reservations/deleteReservation/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/reservations/getReservationId/{id}`

**Scénario :** getReservationById_2. Tester `GET /api/reservations/getReservationId/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/reservations/getReservations`

**Scénario :** getAllReservations_2. Tester `GET /api/reservations/getReservations` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/reservations/isResourceAvailable`

**Scénario :** checkAvailability_3. Tester `GET /api/reservations/isResourceAvailable` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `query.resourceId` (integer, obligatoire) : exemple `1`.
- `query.startDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.
- `query.endDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/reservations/reserve`

**Scénario :** reserve_1. Tester `POST /api/reservations/reserve` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "resourceId": 1,
  "teamId": 1,
  "interventionId": 1,
  "startDateTime": "2026-12-10T10:00:00Z",
  "endDateTime": "2026-12-10T10:00:00Z",
  "status": "PENDING",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### PUT `/api/reservations/updateReservation`

**Scénario :** updateReservation_3. Tester `PUT /api/reservations/updateReservation` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "resourceId": 1,
  "teamId": 1,
  "interventionId": 1,
  "startDateTime": "2026-12-10T10:00:00Z",
  "endDateTime": "2026-12-10T10:00:00Z",
  "status": "PENDING",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/resources`

**Scénario :** getAllResources. Tester `GET /api/resources` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/resources`

**Scénario :** addResource. Tester `POST /api/resources` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "type": "VEHICLE",
  "status": "AVAILABLE",
  "location": "string",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/resources/{id}`

**Scénario :** getResourceById_1. Tester `GET /api/resources/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/resources/{id}`

**Scénario :** updateResource_1. Tester `PUT /api/resources/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "type": "VEHICLE",
  "status": "AVAILABLE",
  "location": "string",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/resources/{id}`

**Scénario :** deleteResource_1. Tester `DELETE /api/resources/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/resources/{id}/availability`

**Scénario :** isResourceAvailable_1. Tester `GET /api/resources/1/availability` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.
- `query.startDateTime` (string, facultatif) : exemple `"2026-12-10T10:00:00Z"`.
- `query.endDateTime` (string, facultatif) : exemple `"2026-12-10T10:00:00Z"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/resources/{id}/status`

**Scénario :** changeStatus_2. Tester `PUT /api/resources/1/status` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.
- `query.status` (string, obligatoire) : exemple `"AVAILABLE"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/resources/addResource`

**Scénario :** addResource_2. Tester `POST /api/resources/addResource` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "type": "VEHICLE",
  "status": "AVAILABLE",
  "location": "string",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

### PUT `/api/resources/changeResourceStatus/{id}`

**Scénario :** changeStatus_3. Tester `PUT /api/resources/changeResourceStatus/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.
- `query.status` (string, obligatoire) : exemple `"AVAILABLE"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### DELETE `/api/resources/deleteResource/{id}`

**Scénario :** deleteResource_3. Tester `DELETE /api/resources/deleteResource/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/resources/getResourceId/{id}`

**Scénario :** getResourceById_2. Tester `GET /api/resources/getResourceId/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/resources/getResources`

**Scénario :** getAllResources_2. Tester `GET /api/resources/getResources` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/resources/isResourceAvailable/{id}`

**Scénario :** isResourceAvailable_2. Tester `GET /api/resources/isResourceAvailable/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.
- `query.startDateTime` (string, facultatif) : exemple `"2026-12-10T10:00:00Z"`.
- `query.endDateTime` (string, facultatif) : exemple `"2026-12-10T10:00:00Z"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/resources/updateResource`

**Scénario :** updateResource_2. Tester `PUT /api/resources/updateResource` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "type": "VEHICLE",
  "status": "AVAILABLE",
  "location": "string",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/teams`

**Scénario :** getAllTeams_1. Tester `GET /api/teams` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/teams`

**Scénario :** addTeam_2. Tester `POST /api/teams` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "specialty": "string",
  "zone": "string",
  "status": "AVAILABLE",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

### GET `/api/teams/{id}`

**Scénario :** getTeamById_1. Tester `GET /api/teams/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/teams/{id}`

**Scénario :** updateTeam_1. Tester `PUT /api/teams/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "specialty": "string",
  "zone": "string",
  "status": "AVAILABLE",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/teams/{id}`

**Scénario :** deleteTeam_1. Tester `DELETE /api/teams/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/teams/{id}/availability`

**Scénario :** isTeamAvailable_1. Tester `GET /api/teams/1/availability` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.
- `query.startDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.
- `query.endDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/api/teams/addTeam`

**Scénario :** addTeam_3. Tester `POST /api/teams/addTeam` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "specialty": "string",
  "zone": "string",
  "status": "AVAILABLE",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/api/teams/deleteTeam/{id}`

**Scénario :** deleteTeam_3. Tester `DELETE /api/teams/deleteTeam/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/teams/getTeamId/{id}`

**Scénario :** getTeamById_3. Tester `GET /api/teams/getTeamId/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/teams/getTeams`

**Scénario :** getAllTeams_2. Tester `GET /api/teams/getTeams` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/api/teams/isTeamAvailable/{id}`

**Scénario :** isTeamAvailable_2. Tester `GET /api/teams/isTeamAvailable/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.
- `query.startDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.
- `query.endDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/api/teams/updateTeam`

**Scénario :** updateTeam_3. Tester `PUT /api/teams/updateTeam` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "specialty": "string",
  "zone": "string",
  "status": "AVAILABLE",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

### GET `/Resource`

**Scénario :** getAllResources_1. Tester `GET /Resource` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/Resource`

**Scénario :** addResource_1. Tester `POST /Resource` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "type": "VEHICLE",
  "status": "AVAILABLE",
  "location": "string",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

### GET `/Resource/{id}`

**Scénario :** getResourceById. Tester `GET /Resource/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/Resource/{id}`

**Scénario :** updateResource. Tester `PUT /Resource/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "type": "VEHICLE",
  "status": "AVAILABLE",
  "location": "string",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/Resource/{id}`

**Scénario :** deleteResource. Tester `DELETE /Resource/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/Resource/{id}/availability`

**Scénario :** isResourceAvailable. Tester `GET /Resource/1/availability` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.
- `query.startDateTime` (string, facultatif) : exemple `"2026-12-10T10:00:00Z"`.
- `query.endDateTime` (string, facultatif) : exemple `"2026-12-10T10:00:00Z"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/Resource/{id}/status`

**Scénario :** changeStatus. Tester `PUT /Resource/1/status` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.
- `query.status` (string, obligatoire) : exemple `"AVAILABLE"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/Resource/addResource`

**Scénario :** addResource_3. Tester `POST /Resource/addResource` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "type": "VEHICLE",
  "status": "AVAILABLE",
  "location": "string",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

### PUT `/Resource/changeResourceStatus/{id}`

**Scénario :** changeStatus_1. Tester `PUT /Resource/changeResourceStatus/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.
- `query.status` (string, obligatoire) : exemple `"AVAILABLE"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### DELETE `/Resource/deleteResource/{id}`

**Scénario :** deleteResource_2. Tester `DELETE /Resource/deleteResource/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/Resource/getResourceId/{id}`

**Scénario :** getResourceById_3. Tester `GET /Resource/getResourceId/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/Resource/getResources`

**Scénario :** getAllResources_3. Tester `GET /Resource/getResources` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/Resource/isResourceAvailable/{id}`

**Scénario :** isResourceAvailable_3. Tester `GET /Resource/isResourceAvailable/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.
- `query.startDateTime` (string, facultatif) : exemple `"2026-12-10T10:00:00Z"`.
- `query.endDateTime` (string, facultatif) : exemple `"2026-12-10T10:00:00Z"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/Resource/updateResource`

**Scénario :** updateResource_3. Tester `PUT /Resource/updateResource` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "type": "VEHICLE",
  "status": "AVAILABLE",
  "location": "string",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

### GET `/ResourceReservation`

**Scénario :** getAllReservations_1. Tester `GET /ResourceReservation` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/ResourceReservation`

**Scénario :** addReservation_3. Tester `POST /ResourceReservation` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "resourceId": 1,
  "teamId": 1,
  "interventionId": 1,
  "startDateTime": "2026-12-10T10:00:00Z",
  "endDateTime": "2026-12-10T10:00:00Z",
  "status": "PENDING",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### GET `/ResourceReservation/{id}`

**Scénario :** getReservationById. Tester `GET /ResourceReservation/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/ResourceReservation/{id}`

**Scénario :** updateReservation. Tester `PUT /ResourceReservation/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "resourceId": 1,
  "teamId": 1,
  "interventionId": 1,
  "startDateTime": "2026-12-10T10:00:00Z",
  "endDateTime": "2026-12-10T10:00:00Z",
  "status": "PENDING",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/ResourceReservation/{id}`

**Scénario :** cancelReservation. Tester `DELETE /ResourceReservation/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/ResourceReservation/addReservation`

**Scénario :** addReservation_1. Tester `POST /ResourceReservation/addReservation` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "resourceId": 1,
  "teamId": 1,
  "interventionId": 1,
  "startDateTime": "2026-12-10T10:00:00Z",
  "endDateTime": "2026-12-10T10:00:00Z",
  "status": "PENDING",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### GET `/ResourceReservation/checkAvailability`

**Scénario :** checkAvailability. Tester `GET /ResourceReservation/checkAvailability` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `query.resourceId` (integer, obligatoire) : exemple `1`.
- `query.startDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.
- `query.endDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/ResourceReservation/confirmReservation`

**Scénario :** reserve. Tester `POST /ResourceReservation/confirmReservation` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "resourceId": 1,
  "teamId": 1,
  "interventionId": 1,
  "startDateTime": "2026-12-10T10:00:00Z",
  "endDateTime": "2026-12-10T10:00:00Z",
  "status": "PENDING",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/ResourceReservation/deleteReservation/{id}`

**Scénario :** cancelReservation_3. Tester `DELETE /ResourceReservation/deleteReservation/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/ResourceReservation/getReservationId/{id}`

**Scénario :** getReservationById_3. Tester `GET /ResourceReservation/getReservationId/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/ResourceReservation/getReservations`

**Scénario :** getAllReservations_3. Tester `GET /ResourceReservation/getReservations` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/ResourceReservation/isResourceAvailable`

**Scénario :** checkAvailability_2. Tester `GET /ResourceReservation/isResourceAvailable` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `query.resourceId` (integer, obligatoire) : exemple `1`.
- `query.startDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.
- `query.endDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/ResourceReservation/reserve`

**Scénario :** reserve_2. Tester `POST /ResourceReservation/reserve` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "resourceId": 1,
  "teamId": 1,
  "interventionId": 1,
  "startDateTime": "2026-12-10T10:00:00Z",
  "endDateTime": "2026-12-10T10:00:00Z",
  "status": "PENDING",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### PUT `/ResourceReservation/updateReservation`

**Scénario :** updateReservation_2. Tester `PUT /ResourceReservation/updateReservation` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "resourceId": 1,
  "teamId": 1,
  "interventionId": 1,
  "startDateTime": "2026-12-10T10:00:00Z",
  "endDateTime": "2026-12-10T10:00:00Z",
  "status": "PENDING",
  "active": true
}
```

**Réponses annoncées :** 200 (OK).

### GET `/Team`

**Scénario :** getAllTeams. Tester `GET /Team` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/Team`

**Scénario :** addTeam_1. Tester `POST /Team` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "specialty": "string",
  "zone": "string",
  "status": "AVAILABLE",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

### GET `/Team/{id}`

**Scénario :** getTeamById. Tester `GET /Team/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/Team/{id}`

**Scénario :** updateTeam. Tester `PUT /Team/1` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "specialty": "string",
  "zone": "string",
  "status": "AVAILABLE",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/Team/{id}`

**Scénario :** deleteTeam. Tester `DELETE /Team/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/Team/{id}/availability`

**Scénario :** isTeamAvailable_3. Tester `GET /Team/1/availability` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.
- `query.startDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.
- `query.endDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### POST `/Team/addTeam`

**Scénario :** addTeam. Tester `POST /Team/addTeam` dans Swagger; respecter les préconditions métier et conserver l’identifiant retourné pour les étapes suivantes.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "specialty": "string",
  "zone": "string",
  "status": "AVAILABLE",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

### DELETE `/Team/deleteTeam/{id}`

**Scénario :** deleteTeam_2. Tester `DELETE /Team/deleteTeam/1` dans Swagger; utiliser uniquement une ressource de test existante et vérifier la suppression.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/Team/getTeamId/{id}`

**Scénario :** getTeamById_2. Tester `GET /Team/getTeamId/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/Team/getTeams`

**Scénario :** getAllTeams_3. Tester `GET /Team/getTeams` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### GET `/Team/isTeamAvailable/{id}`

**Scénario :** isTeamAvailable. Tester `GET /Team/isTeamAvailable/1` dans Swagger; utiliser un identifiant existant si nécessaire, exécuter la lecture et vérifier le code de succès et les données retournées.

**Paramètres**
- `path.id` (integer, obligatoire) : exemple `1`.
- `query.startDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.
- `query.endDateTime` (string, obligatoire) : exemple `"2026-12-10T10:00:00Z"`.

**Corps de requête :** aucun.

**Réponses annoncées :** 200 (OK).

### PUT `/Team/updateTeam`

**Scénario :** updateTeam_2. Tester `PUT /Team/updateTeam` dans Swagger; utiliser un identifiant existant, envoyer les nouvelles valeurs et vérifier la ressource retournée.

**Corps de requête :** obligatoire — `application/json`.

```json
{
  "id": 1,
  "name": "DEMO-CIVIA-TEST",
  "specialty": "string",
  "zone": "string",
  "status": "AVAILABLE",
  "available": true
}
```

**Réponses annoncées :** 200 (OK).

## Urban Insights Prediction Service

- Swagger direct : [http://localhost:8088/swagger-ui/index.html](http://localhost:8088/swagger-ui/index.html).
- Aucune opération métier n’est actuellement publiée par OpenAPI; les lignes SQL de démonstration ne sont pas testables via Swagger.

## Ordre conseillé pour un parcours CRUD

Pour chaque ressource, exécuter d’abord le `POST`, noter l’identifiant renvoyé, tester `GET` collection puis `GET` par identifiant, modifier avec `PUT`/`PATCH`, puis supprimer avec `DELETE` uniquement la ressource créée. Pour une sous-ressource, créer d’abord la ressource parente. Pour les transitions d’état (événement, annonce, signalement), respecter l’état initial attendu par l’opération; une transition hors séquence doit être rejetée selon les règles métier.

