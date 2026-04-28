# Event Management System — CI/CD Pipeline with Jenkins, SonarQube, Docker, Kubernetes & ArgoCD

A full-stack Event Management application deployed using a complete DevOps pipeline. The project covers everything from source code to production — building with Maven, static analysis with SonarQube, containerization with Docker, GitOps-based deployment with ArgoCD, and orchestration on Minikube (Kubernetes).

---

## Architecture Overview

```
Developer Push
      │
      ▼
  GitHub Repo
      │
      ▼
Jenkins Pipeline (CI)
  ├── Checkout
  ├── Build & Test (Maven)
  ├── Static Code Analysis (SonarQube)
  ├── Build & Push Docker Image (Docker Hub)
  └── Update Kubernetes Manifest (deployment.yml)
      │
      ▼
ArgoCD (CD — GitOps)
  └── Watches GitHub → Syncs to Minikube Cluster
      │
      ▼
Minikube Kubernetes Cluster
  └── event-management-app Pod (NodePort Service)
```

---

## Tech Stack

**Application**
- Java 21, Spring Boot 3.2.5
- React 18 (bundled into Spring Boot via frontend-maven-plugin)
- Spring Security + JWT
- Spring Data JPA / Hibernate
- PostgreSQL

**DevOps & Infrastructure**
- Jenkins (CI) — custom Docker-based agent
- SonarQube — static code analysis
- Docker & Docker Hub — containerization
- Minikube — local Kubernetes cluster
- ArgoCD — GitOps continuous delivery
- Semgrep (GitHub Actions) — SAST security scanning

---

## Repository Structure

```
├── event-management-app/           # Spring Boot + React application
│   ├── src/main/java/              # Backend source code
│   ├── src/main/frontend/          # React frontend (built by Maven)
│   ├── src/main/resources/
│   │   └── application.properties
│   ├── Dockerfile
│   ├── JenkinsFile
│   └── pom.xml
├── event-management-app-manifests/ # Kubernetes manifests
│   ├── deployment.yml
│   └── service.yml
├── .github/workflows/
│   └── semgrep.yml                 # GitHub Actions SAST scan
└── *.png                           # Step-by-step setup screenshots
```

---

## CI/CD Pipeline — Jenkins

The `JenkinsFile` defines a multi-stage pipeline using a custom Docker agent (`mathanm5/maven-docker-agent:v1`).

### Pipeline Stages

| Stage | Description |
|-------|-------------|
| Checkout | Verifies workspace and agent connectivity |
| Build and Test | Runs `mvn clean package` to build the fat JAR |
| Static Code Analysis | Runs SonarQube scan against a hosted SonarQube instance |
| Build and Push Docker Image | Builds Docker image tagged with `BUILD_NUMBER`, pushes to Docker Hub |
| Update Deployment File | Updates `deployment.yml` image tag and pushes back to GitHub |

### Required Jenkins Credentials

| Credential ID | Type | Purpose |
|---------------|------|---------|
| `sonarqube` | Secret text | SonarQube auth token |
| `docker-cred` | Username/Password | Docker Hub login |
| `github` | Secret text | GitHub personal access token |

![Jenkins Pipeline Executed Successfully](screenshots-in-project/jenkins-pipeline-executed-successfully.png)

---

## Setup Guide

### 1. AWS EC2 Instance

Provision an EC2 instance to host Jenkins and SonarQube.

![Instance Creation](screenshots-in-project/Instance-creation.png)
![Instance Login](screenshots-in-project/instance-login.png)

---

### 2. Jenkins Installation

Install Jenkins on the EC2 instance.

![Jenkins Terminal Installation](screenshots-in-project/jenkins-terminal-installation.png)
![Jenkins UI Installation](screenshots-in-project/jenkins-ui-installation.png)

**Required Jenkins Plugins:**
- Docker Pipeline plugin

![Docker Plugin](screenshots-in-project/docker-plugin.png)

- SonarQube Scanner plugin

![SonarQube Plugin](screenshots-in-project/sonar-plugin.png)

**Configure credentials** (SonarQube token, Docker Hub, GitHub token):

![Required Credentials for Pipeline](screenshots-in-project/required-credentails-for-pipeline-execution.png)
![GitHub Token](screenshots-in-project/github-token-created-for-jenkins-access.png)

---

### 3. Custom Jenkins Docker Agent

A custom Docker image is used as the Jenkins build agent — it includes Maven, Docker CLI, and other build tools.

![Custom Docker Base Image for Jenkins Agent](screenshots-in-project/docker-custom-base-image-for-jenkins-agent.png)
![Created Custom Docker Image for Jenkins Agent](screenshots-in-project/created-custom-docker-image-for-jenkins-agent.png)

---

### 4. Docker Installation

Install Docker on the EC2 instance to enable Docker-in-Docker builds.

![Docker Installation Terminal](screenshots-in-project/docker-installation-terminal.png)

---

### 5. SonarQube Setup

Install and run SonarQube for static code analysis.

![SonarQube Terminal Installation](screenshots-in-project/sonarqube-install-terminal.png)
![SonarQube UI](screenshots-in-project/sonarqube-UI.png)

Configure SonarQube credentials in Jenkins:

![SonarQube Jenkins Credentials](screenshots-in-project/sonarqube-jenkins-credentials.png)

After a successful pipeline run, view the analysis report:

![SonarQube Analysis Report](screenshots-in-project/sonarqube-analysis-report-page.png)

---

### 6. Docker Image Build & Push

The pipeline builds a Docker image using the `Dockerfile` and pushes it to Docker Hub tagged with the Jenkins `BUILD_NUMBER`.

**Dockerfile:**
```dockerfile
FROM eclipse-temurin:21-jre-alpine
ARG artifact=target/EventREST.jar
WORKDIR /opt/app
COPY ${artifact} app.jar
ENTRYPOINT ["java","-jar","app.jar"]
```

![Application Docker Image Pushed to Docker Hub](screenshots-in-project/application-docker-image-pushed-into-my-docker-hub.png)

---

### 7. Minikube Setup (Local Kubernetes)

Install Minikube on your local machine to run the Kubernetes cluster.

![Minikube Install on Local Machine](screenshots-in-project/minikube-install-on-local-machine.png)

**Kubernetes Manifests** (`event-management-app-manifests/`):

- `deployment.yml` — Deploys the app container (image tag auto-updated by Jenkins)
- `service.yml` — Exposes the app via NodePort (port 80 → container 8083)

**PostgreSQL deployment and secret** for passing DB environment variables:

![Created Postgres Deployment and Secret](screenshots-in-project/created%20postgres-deployement-and-secret-for-passing-env-for-our-application.png)

---

### 8. ArgoCD Setup (GitOps CD)

ArgoCD watches the GitHub repository for changes to `event-management-app-manifests/deployment.yml` and automatically syncs the Kubernetes cluster.

**Install ArgoCD via OperatorHub:**

![ArgoCD Install in Minikube using OperatorHub](screenshots-in-project/argocd-install-in-minikube-using-operatorhub.io.png)
![ArgoCD Install in Terminal](screenshots-in-project/argocd-install-in-terminal.png)

**Access ArgoCD Web UI:**

![ArgoCD Web UI Installation](screenshots-in-project/argocd-web-ui-installation.png)

**Get ArgoCD login password:**

![Getting ArgoCD Password for Login](screenshots-in-project/getting-argocd-password-for-login.png)

**ArgoCD after login:**

![ArgoCD Webpage After Login](screenshots-in-project/argocd-webpage-after-login.png)

**ArgoCD watching GitHub for changes:**

![ArgoCD UI Watching GitHub](screenshots-in-project/argocd-ui-for-watching-the-github-any-chnages-hapenned-or-not.png)

**Pipeline healthy and synced:**

![ArgoCD Pipeline Healthy](screenshots-in-project/now-argocd-pipeline-looks-good-and-healthy.png)

---

### 9. Verify Application

Expose the service from Minikube and verify the app is running:

```bash
minikube service event-management-app-service
```

![Service Exposed from Minikube](screenshots-in-project/service-exposed-from-minikube-cluster-for-checking-our-app-is-working-or-not.png)
![App Running from ArgoCD Deployment](screenshots-in-project/now-this-app-is-running-from-deployment-of-argocd.png)
![Localhost Functionality](screenshots-in-project/localhost-functionality.png)

---

## Security Scanning

Semgrep SAST scanning runs automatically on every push to `main`/`master` and on pull requests via GitHub Actions.

```yaml
# .github/workflows/semgrep.yml
on:
  push:
    branches: [main, master]
  pull_request: {}
  schedule:
    - cron: '1 7 * * *'
```

---

## Application — Quick Reference

**Backend:** Spring Boot 3.2.5, Java 21, PostgreSQL (port `8083`)  
**Frontend:** React 18, bundled into the Spring Boot JAR via `frontend-maven-plugin`  
**Auth:** JWT (BCrypt, stateless sessions, 10-hour token expiry)

### Key API Endpoints

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/register` | No | Register user |
| POST | `/login` | No | Login, returns JWT |
| GET | `/eventPosts` | Yes | List all events |
| GET | `/eventPosts/keyword/{kw}` | Yes | Search events |
| POST | `/eventPost` | Yes | Create event |
| PUT | `/eventPost` | Yes | Update event |
| DELETE | `/eventPost/{title}` | Yes | Delete event |
| POST | `/registration` | Yes | Register for event |

---

## Environment Variables / Configuration

| Property | Default | Description |
|----------|---------|-------------|
| `spring.datasource.url` | `jdbc:postgresql://127.0.0.1:5432/event` | PostgreSQL URL |
| `spring.datasource.username` | `postgres` | DB username |
| `spring.datasource.password` | `postgress` | DB password |
| `server.port` | `8083` | App port |

---

## Full Pipeline Flow Summary

1. Developer pushes code to GitHub
2. Jenkins detects the change and triggers the pipeline
3. Maven builds and tests the Spring Boot + React app
4. SonarQube performs static code analysis
5. Docker image is built and pushed to Docker Hub with the build number as tag
6. Jenkins updates `deployment.yml` with the new image tag and pushes to GitHub
7. ArgoCD detects the manifest change and syncs the Kubernetes deployment on Minikube
8. The updated app is live and accessible via the Minikube NodePort service
