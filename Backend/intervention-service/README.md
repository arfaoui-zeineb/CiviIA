# Intervention Service

## 1. Overview

The Intervention Service is a backend microservice of the CiviIA platform. It is responsible for organizing the actions required to resolve incidents, from the creation of an intervention to its closure.

It provides REST APIs to create, retrieve, update and cancel interventions.

## 2. Main Responsibilities

- Manage interventions linked to incidents.
- Manage agent assignments and tasks.
- Manage the resources required by an intervention.
- Store before and after evidence of the work done.

## 3. Main Entities

### Intervention
Represents an operation planned to resolve an incident.

Suggested attributes:
- id
- incidentId
- departmentId
- title
- description
- status
- plannedAt

### InterventionAssignment
Represents the assignment of an employee to an intervention.

Suggested attributes:
- id
- interventionId
- employeeId
- role

### InterventionTask
Represents a task of an intervention.

Suggested attributes:
- id
- interventionId
- description
- status
- dueDate

### InterventionResource
Represents a resource used by an intervention.

Suggested attributes:
- id
- interventionId
- resourceId
- quantity

### InterventionEvidence
Represents an image or proof attached to an intervention.

Suggested attributes:
- id
- interventionId
- imageUrl
- description
- createdAt

## 4. Technologies

- Java
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Validation
- MySQL (database)

## 5. API Endpoints

All dates use ISO-8601 format. `incidentId`, `departmentId`, `employeeId` and
`resourceId` are identifiers owned by other services; this service does not
create foreign keys to those services.

### Intervention
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/interventions` | Get all interventions |
| GET | `/api/interventions/{id}` | Get intervention by ID |
| POST | `/api/interventions` | Create intervention (`incidentId`, `departmentId`, `title`, `description`, `plannedAt`) |
| PUT | `/api/interventions/{id}` | Update intervention |
| DELETE | `/api/interventions/{id}` | Cancel intervention (logical deletion) |

### Intervention Task
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/interventions/{id}/tasks` | Get tasks of an intervention |
| POST | `/api/interventions/{id}/tasks` | Add a task (`description`, optional `status`, optional `dueDate`) |
| PUT | `/api/intervention-tasks/{id}` | Update a task |
| DELETE | `/api/intervention-tasks/{id}` | Delete a task |

### Intervention Evidence
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/interventions/{id}/evidence` | Get evidence of an intervention |
| POST | `/api/interventions/{id}/evidence` | Add evidence (`imageUrl`, optional `description`) |
| DELETE | `/api/intervention-evidence/{id}` | Delete intervention evidence |

### Intervention Assignment
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/interventions/{id}/assignments` | Get assignments of an intervention |
| POST | `/api/interventions/{id}/assignments` | Assign an employee (`employeeId`, `role`) |
| PUT | `/api/intervention-assignments/{id}` | Update an assignment |
| DELETE | `/api/intervention-assignments/{id}` | Remove an assignment |

### Intervention Resource
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/interventions/{id}/resources` | Get resources of an intervention |
| POST | `/api/interventions/{id}/resources` | Add a resource (`resourceId`, `quantity`) |
| PUT | `/api/intervention-resources/{id}` | Update a resource assignment |
| DELETE | `/api/intervention-resources/{id}` | Remove a resource assignment |

Intervention statuses: `PLANNED`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`.
Task statuses: `PENDING`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`.
Invalid input returns HTTP 400, missing records return HTTP 404, and conflicting
operations (for example cancelling a completed intervention) return HTTP 409.

## 6. OpenAPI / Swagger UI

Start the service and open `http://localhost:8085/swagger-ui.html`.
The UI is also accessible at `http://localhost:8085/swagger-ui/index.html`.
The generated OpenAPI document is available at `http://localhost:8085/v3/api-docs`.
Use the **Try it out** button in Swagger UI to call the endpoints locally.

## 7. Project Structure

```
intervention-service/
├── src/
│   └── main/
│       ├── java/
│       └── resources/
├── pom.xml
└── README.md
```

## 8. Class Diagram

![Class diagram](../../Documentation/Diagrams/class-diagram-intervention-service.png)

Full resolution: [class-diagram-intervention-service.svg](../../Documentation/Diagrams/class-diagram-intervention-service.svg)
