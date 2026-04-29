# Event Management System CI/CD Pipeline with Jenkins, SonarQube, Docker, Kubernetes & ArgoCD

A full-stack Event Management application deployed using a complete DevOps pipeline. The project covers everything from source code to production building with Maven, static analysis with SonarQube, containerization with Docker, GitOps-based deployment with ArgoCD, and orchestration on Minikube (Kubernetes).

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
ArgoCD (CD GitOps)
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
- Jenkins (CI) custom Docker-based agent
- SonarQube static code analysis
- Docker & Docker Hub containerization
- Minikube local Kubernetes cluster
- ArgoCD GitOps continuous delivery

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
└── screenshots-in-project/         # Step-by-step setup screenshots
```

---

## CI/CD Pipeline Jenkins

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

---

## Setup Guide

### Step 1  AWS EC2 Instance

Provision an EC2 instance to host Jenkins and SonarQube.

**1.1  Create the EC2 instance:**

![Instance Creation](screenshots-in-project/Instance-creation.png)

**1.2  Login to the EC2 instance:**

![Instance Login](screenshots-in-project/instance-login.png)

---

### Step 2  Docker Installation on EC2

Install Docker on the EC2 instance. This is required before setting up Jenkins and SonarQube since both run as containers.

![Docker Installation Terminal](screenshots-in-project/docker-installation-terminal.png)

---

### Step 3  Jenkins Installation

Install Jenkins on the EC2 instance.

**3.1 Install Jenkins via terminal:**

![Jenkins Terminal Installation](screenshots-in-project/jenkins-terminal-installation.png)

**3.2  Access Jenkins UI and complete initial setup:**

![Jenkins UI Installation](screenshots-in-project/jenkins-ui-installation.png)

---

### Step 4  Install Required Jenkins Plugins

**4.1  Install Docker Pipeline plugin** (needed to run pipeline inside a Docker agent):

![Docker Plugin](screenshots-in-project/docker-plugin.png)

**4.2  Install SonarQube Scanner plugin** (needed for static code analysis stage):

![SonarQube Plugin](screenshots-in-project/sonar-plugin.png)

---

### Step 5  Custom Jenkins Docker Agent

A custom Docker image is used as the Jenkins build agent it includes Maven, Docker CLI, and other build tools needed for the pipeline.

**5.1  Custom Docker base image definition for the Jenkins agent:**

![Custom Docker Base Image for Jenkins Agent](screenshots-in-project/docker-custom-base-image-for-jenkins-agent.png)

**5.2  Custom Docker image built and pushed to Docker Hub:**

![Created Custom Docker Image for Jenkins Agent](screenshots-in-project/created-custom-docker-image-for-jenkins-agent.png)

---

### Step 6  Configure Jenkins Credentials

Add all required credentials in Jenkins so the pipeline can authenticate with SonarQube, Docker Hub, and GitHub.

**6.1  All required credentials configured in Jenkins:**

![Required Credentials for Pipeline](screenshots-in-project/required-credentails-for-pipeline-execution.png)

**6.2  GitHub personal access token created for Jenkins to push manifest updates:**

![GitHub Token](screenshots-in-project/github-token-created-for-jenkins-access.png)

---

### Step 7  SonarQube Setup

Install and configure SonarQube for static code analysis.

**7.1  Install SonarQube via terminal:**

![SonarQube Terminal Installation](screenshots-in-project/sonarqube-install-terminal.png)

**7.2  SonarQube UI up and running:**

![SonarQube UI](screenshots-in-project/sonarqube-UI.png)

**7.3  Configure SonarQube token as a credential in Jenkins:**

![SonarQube Jenkins Credentials](screenshots-in-project/sonarqube-jenkins-credentials.png)

---

### Step 8  Run the Jenkins Pipeline

Trigger the pipeline. Jenkins will checkout the code, build the JAR, run SonarQube analysis, build and push the Docker image, and update the Kubernetes manifest.

**8.1  Pipeline executed successfully across all stages:**

![Jenkins Pipeline Executed Successfully](screenshots-in-project/jenkins-pipeline-executed-successfully.png)

---

### Step 9  SonarQube Analysis Report

After the pipeline runs, view the static code analysis report in SonarQube.

![SonarQube Analysis Report](screenshots-in-project/sonarqube-analysis-report-page.png)

---

### Step 10  Docker Image Pushed to Docker Hub

The pipeline builds the Docker image tagged with the Jenkins `BUILD_NUMBER` and pushes it to Docker Hub.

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

### Step 11  Minikube Setup (Local Kubernetes Cluster)

Install Minikube on your local machine to run the Kubernetes cluster where the app will be deployed.

**11.1  Install Minikube on local machine:**

![Minikube Install on Local Machine](screenshots-in-project/minikube-install-on-local-machine.png)

**Kubernetes Manifests** (`event-management-app-manifests/`):
- `deployment.yml`  Deploys the app container (image tag auto-updated by Jenkins)
- `service.yml`  Exposes the app via NodePort (port 80 → container 8083)

**11.2  Deploy PostgreSQL and create the secret for passing DB environment variables to the app:**

![Created Postgres Deployment and Secret](screenshots-in-project/created%20postgres-deployement-and-secret-for-passing-env-for-our-application.png)

---

### Step 12  ArgoCD Setup (GitOps Continuous Delivery)

ArgoCD watches the GitHub repository for changes to `event-management-app-manifests/deployment.yml` and automatically syncs the Kubernetes cluster whenever Jenkins pushes a new image tag.

**12.1  Install ArgoCD in Minikube via OperatorHub:**

![ArgoCD Install in Minikube using OperatorHub](screenshots-in-project/argocd-install-in-minikube-using-operatorhub.io.png)

**12.2  ArgoCD installation via terminal:**

![ArgoCD Install in Terminal](screenshots-in-project/argocd-install-in-terminal.png)

**12.3  Access the ArgoCD Web UI:**

![ArgoCD Web UI](screenshots-in-project/argocd-web-ui-installation.png)

**12.4  Retrieve the ArgoCD admin login password:**

![Getting ArgoCD Password for Login](screenshots-in-project/getting-argocd-password-for-login.png)

**12.5  Retrieve the ArgoCD admin login page:**

![ArgoCD Webpage for Login](screenshots-in-project/argocd-login-page.png)

**12.6  ArgoCD dashboard after login:**

![ArgoCD Webpage After Login](screenshots-in-project/argocd-webpage-after-login.png)


**12.7  ArgoCD pipeline synced and healthy:**

![ArgoCD Pipeline Healthy](screenshots-in-project/now-argocd-pipeline-looks-good-and-healthy.png)

**12.8  ArgoCD Watching any changes in the GitHub and it will become a single source of truth, if I tried to change the image of the deployment it will identify automatically and resolve the drift change:**

![ArgoCD Watching any changes in the GitHub and it will become a single source of truth, if I tried to change the image of the deployment it will identify automatically and resolve the drift change](screenshots-in-project/argocd-ui-for-watching-the-github-any-chnages-hapenned-or-not.png)

---

### Step 13  Verify the Application

Expose the service from Minikube and confirm the app is live.

```bash
minikube service event-management-app-service
```

**13.1  Service successfully exposed from the Minikube cluster:**

![Service Exposed from Minikube](screenshots-in-project/service-exposed-from-minikube-cluster-for-checking-our-app-is-working-or-not.png)

**13.2  Application running via ArgoCD deployment:**

![App Running from ArgoCD Deployment](screenshots-in-project/now-this-app-is-running-from-deployment-of-argocd.png)

**13.3  Application fully functional on localhost:**

![Localhost Functionality](screenshots-in-project/localhost-functionality.png)

---

## Application  Quick Reference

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
