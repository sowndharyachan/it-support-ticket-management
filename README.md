# IT Support Ticket Management System

A Java 17 / Spring Boot / MySQL web application for creating, assigning and tracking IT support tickets.

## Features
- Thymeleaf dashboard with ticket counts
- Create and list tickets
- Assign tickets to support engineers
- Change ticket status and priority
- Delete tickets
- REST API for ticket CRUD, assignment, status and comments
- Bean Validation for required fields, title/description length and requester email
- Global REST exception handling and Actuator health endpoint
- Dockerfile, Jenkinsfile and starter Kubernetes manifests

## Run locally
Prerequisites: Java 17, Maven, MySQL 8.
```sql
CREATE DATABASE ticket_management;
```
Configure DB environment variables (recommended):
```bash
export DB_URL='jdbc:mysql://localhost:3306/ticket_management?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
export DB_USERNAME='root'
export DB_PASSWORD='YOUR_MYSQL_PASSWORD'
mvn spring-boot:run
```
Open http://localhost:8080. Health endpoint: http://localhost:8080/actuator/health

## REST API examples
- `GET /api/tickets`
- `GET /api/tickets/{id}`
- `POST /api/tickets`
- `PUT /api/tickets/{id}`
- `PATCH /api/tickets/{id}/assign?engineer=Alex`
- `PATCH /api/tickets/{id}/status?value=IN_PROGRESS`
- `DELETE /api/tickets/{id}`
- `GET /api/tickets/dashboard`
- `GET /api/tickets/{id}/comments`
- `POST /api/tickets/{id}/comments`

Example create body:
```json
{
  "title": "VPN connection is not working",
  "description": "Unable to connect to the corporate VPN from my laptop.",
  "category": "NETWORK",
  "priority": "HIGH",
  "requesterName": "Alex Kumar",
  "requesterEmail": "alex@example.com"
}
```
Allowed categories: `HARDWARE`, `SOFTWARE`, `NETWORK`, `ACCESS`, `OTHER`.
Allowed priorities: `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`.
Allowed statuses: `OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`.

## Docker
```bash
docker build -t ticket-management:1.0 .
docker run --rm -p 8080:8080 \
  -e DB_URL='jdbc:mysql://host.docker.internal:3306/ticket_management' \
  -e DB_USERNAME='root' -e DB_PASSWORD='YOUR_MYSQL_PASSWORD' ticket-management:1.0
```
The application container needs network access to MySQL.

## Jenkins / ECR
The Jenkinsfile builds and tests the app, builds a Docker image and pushes a build-number-tagged image to ECR.
The Jenkins agent needs Maven, Docker, AWS CLI, and AWS credentials with ECR push permissions. The example assumes the agent can use an EC2 instance role or an already configured AWS CLI identity. Update region/repository values if needed.

## EKS
The Kubernetes manifest is a starter template. Before applying:
1. Replace `REPLACE_WITH_ECR_IMAGE_URI_AND_TAG` with the full image URI.
2. Replace `REPLACE_WITH_MYSQL_HOST` with a MySQL endpoint reachable from EKS (Amazon RDS is recommended for persistent data).
3. Create credentials secret:
```bash
kubectl create secret generic ticket-db-secret \
  --from-literal=username='YOUR_DB_USER' \
  --from-literal=password='YOUR_DB_PASSWORD'
```
4. Apply the manifest: `kubectl apply -f k8s/deployment.yaml`
5. Verify: `kubectl get pods,svc`

The Jenkinsfile currently pushes to ECR; EKS deployment is a separate configured step. Add a controlled deployment stage after setting up cluster access and database connectivity.

## Demo limitations / next enhancements
This is a training starter, not production-ready. Add authentication/authorization and role-based access, pagination, audit trail, database migrations (Flyway), secure secret management, integration tests, and a formal ticket status transition policy before production use. Ticket comments are exposed through the API; a comments UI can be added as a next enhancement.
