# Event Management App

Full-stack Event Management application — Spring Boot backend + React frontend, packaged as a single deployable JAR.

## Stack
- **Backend**: Spring Boot 3.2.5, Java 21, Spring Security (JWT), Spring Data JPA
- **Frontend**: React 18, MUI, Axios
- **Database**: PostgreSQL

## Running Locally

### Prerequisites
- Java 21+
- Maven (or use `mvnw`)
- Node.js 20+ & npm
- PostgreSQL running on `localhost:5432` with database `event`

### Start the app

```bash
# Build frontend + backend and run
./mvnw spring-boot:run
```

App runs at: **http://localhost:8083**

### Build a deployable JAR

```bash
./mvnw clean package
java -jar target/EventREST.jar
```

## Docker

```bash
# Build image
docker build -t event-management-app .

# Run (requires PostgreSQL accessible from container)
docker run -p 8083:8083 event-management-app
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/register` | Register user |
| POST | `/login` | Login, returns JWT |
| GET | `/eventPosts` | List all events |
| POST | `/eventPost` | Create event |
| PUT | `/eventPost` | Update event |
| DELETE | `/eventPost/{title}` | Delete event |
| POST | `/registration` | Register for event |
| GET | `/load` | Load sample data |
