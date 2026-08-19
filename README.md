# cloud-native-healthcare-platform

Cloud-Native Healthcare Platform

## Modules
- patient-service
- appointment-service
- document-search-service

## Build

Run the Maven build from the repository root:

```bash
mvn -B clean package
```

## Docker

Build and run the services locally with Docker Compose:

```bash
docker-compose up --build
```

## APIs

The patient service runs on port 8081:
- `GET /api/patients`
- `GET /api/patients/{id}`
- `POST /api/patients`
- `PUT /api/patients/{id}`
- `DELETE /api/patients/{id}`

The appointment service runs on port 8082:
- `GET /api/appointments`
- `GET /api/appointments/patient/{patientId}`
- `POST /api/appointments`
- `PUT /api/appointments/{id}`
- `DELETE /api/appointments/{id}`

The document service runs on port 8083:
- `POST /api/documents`
- `GET /api/documents/search?q=term`

Patient and appointment lookups use Redis caching. Patient lifecycle events are published to the `patient-events` Kafka topic, appointment lifecycle events are published to `appointment-events`, and the appointment service consumes patient events. Docker Compose provides a single-node Kafka broker at port 9092.

Clinical document search stores notes in PostgreSQL and builds a LangChain4j in-memory vector index with the local MiniLM embedding model on startup. `GET /api/documents/search?q=...` performs semantic similarity retrieval. LLM answer generation, document chunking, persistent vector storage, and full RAG orchestration remain planned next.
