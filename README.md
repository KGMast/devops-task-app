# DevOps Task App

A small REST API for creating, listing, retrieving, and completing tasks. It is
built with Java 21 and Quarkus.

## Requirements

- Java 21
- Apache Maven
- Docker (optional, for building and running the container image)

## Run locally

Start Quarkus in development mode:

```bash
mvn quarkus:dev
```

The API is available at `http://localhost:8080`.

## API

All endpoints use JSON. A task has this shape:

```json
{
  "id": 1,
  "title": "Write documentation",
  "completed": false
}
```

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/tasks` | List tasks, ordered by ID |
| `GET` | `/tasks/{id}` | Get a task by ID |
| `POST` | `/tasks` | Create a task |
| `PATCH` | `/tasks/{id}/complete` | Mark a task as completed |

Create a task by sending a non-blank title of up to 200 characters:

```bash
curl -i -X POST http://localhost:8080/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"Write documentation"}'
```

The response is `201 Created`, includes the created task, and sets a `Location`
header for that task. To list tasks:

```bash
curl http://localhost:8080/tasks
```

To retrieve or complete a task:

```bash
curl http://localhost:8080/tasks/1
curl -i -X PATCH http://localhost:8080/tasks/1/complete
```

Invalid task titles return `400 Bad Request`. Requests for unknown task IDs
return `404 Not Found`.

## Data storage

Tasks are held in memory by the running application. They are lost when the
application stops or restarts, and are not shared between separate application
instances. This project does not currently use a database.

## Build and test

Run the test suite:

```bash
mvn test
```

Package the application:

```bash
mvn package
```

The Quarkus fast-jar output used by the Dockerfile is created in
`target/quarkus-app/`.

## Docker

Package the application, then build and run the image:

```bash
mvn package
docker build -t devops-task-app:local .
docker run --rm -p 8080:8080 devops-task-app:local
```

The container listens on port `8080`.

## Jenkins pipeline

The `Jenkinsfile` defines a pipeline that checks out the source, compiles it,
runs tests and publishes JUnit test results, packages the application, and
builds a Docker image tagged with the Jenkins build number. It is configured
with a daily cron trigger.
