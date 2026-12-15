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

## Health and metrics
 
| Path | Purpose |
| --- | --- |
| `/q/health/live` | Liveness check, used by the Kubernetes liveness probe |
| `/q/health/ready` | Readiness check, used by the Kubernetes readiness probe |
| `/q/metrics` | Prometheus metrics, scraped by Prometheus |
 
## Repository layout
 
| Folder | Contents |
| --- | --- |
| `src/` | Application code and tests |
| `jenkins/` | Jenkins image (Maven, Docker CLI, Ansible) and Docker Compose file |
| `k8s/` | Kubernetes Deployment (2 replicas, health probes) and NodePort Service (30080) |
| `ansible/` | Inventory and playbooks: install k3s, deploy the app, ship logs to CloudWatch |
| `monitor/` | Prometheus and Grafana, run with Docker Compose on the monitor host |
 
## CI/CD pipeline
 
A push to `main` triggers Jenkins through a GitHub webhook. The `Jenkinsfile` then:
 
1. compiles, tests (publishing JUnit results) and packages the application;
2. builds a Docker image tagged `<build number>-<short commit SHA>` and pushes it to Docker Hub;
3. deploys that image to the **staging** k3s host with Ansible and smoke-tests `GET /tasks`;
4. waits for manual approval;
5. deploys the **same image** to the **operational** k3s host and smoke-tests it.
 
Each environment is a single-node k3s cluster on its own AWS EC2 instance (Amazon Linux 2023).
 
### Running Jenkins
 
```bash
cd jenkins
DOCKER_GID=0 docker compose up -d --build
```
 
`DOCKER_GID` is the group that owns the Docker socket inside a container (usually `0` on Docker Desktop for Mac).
Jenkins is then at `http://localhost:8080`; expose it to GitHub with ngrok for the webhook.
 
Jenkins needs the **GitHub**, **Pipeline: GitHub** and **SSH Agent** plugins, plus:
 
| Type | Name | Value |
| --- | --- | --- |
| Credential (username + password) | `dockerhub` | Docker Hub username and access token |
| Credential (SSH private key) | `ec2-ssh-key` | User `ec2-user` and the EC2 key pair |
| Environment variable | `DOCKERHUB_USER` | Docker Hub username, lowercase |
| Environment variable | `STAGING_IP` | Public IP of the staging host |
| Environment variable | `OPERATIONAL_IP` | Public IP of the operational host |
 
No secrets or host addresses are stored in this repository.
 
### Rolling back
 
Redeploy a previous image tag from Docker Hub:
 
```bash
ansible-playbook -i ansible/inventory.ini ansible/deploy.yml --limit staging \
  -e image=<dockerhub-user>/devops-task-app:<previous-tag>
```
 
## Monitoring
 
Prometheus scrapes `/q/metrics` from both hosts over their private IPs, and Grafana shows request rate,
5xx errors and response time. See `monitor/`.

//Adding a line to test change going through pipeline for video.