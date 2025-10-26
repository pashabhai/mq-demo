# IBM MQ Spring Boot Demo

A minimal Spring Boot 3.2.0 application with IBM MQ integration using Java 17.

## Prerequisites

- Docker Desktop
- Docker Compose

## Quick Start

### 1. Start the Application

```bash
cd mq-demo
docker-compose up --build
```

This will start:
- IBM MQ (ports 1414, 9443)
- Spring Boot App (port 8080)

### 2. Access IBM MQ Web Console

```
https://localhost:9443/ibmmq/console/
```

**Credentials:**
- Username: `admin`
- Password: `passw0rd`

### 3. Verify Application

```bash
curl http://localhost:8080/actuator/health
```

## Project Structure

```
mq-demo/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/mqdemo/
│       │       └── MqDemoApplication.java
│       └── resources/
│           └── application.yml
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## Configuration

IBM MQ connection settings in `application.yml`:

```yaml
ibm:
  mq:
    queue-manager: QM1
    channel: DEV.APP.SVRCONN
    conn-name: ibmmq(1414)
    user: app
    password: passw0rd
```

## Docker Commands

**Run in detached mode:**
```bash
docker-compose up -d
```

**View logs:**
```bash
docker-compose logs -f app
```

**Stop everything:**
```bash
docker-compose down
```

**Clean up (including volumes):**
```bash
docker-compose down -v
```

## Next Steps

Add your JMS listeners, producers, and business logic to this empty project!

## Dependencies

- Spring Boot 3.2.0
- Java 17
- IBM MQ JMS Spring Boot Starter 3.2.4
- Lombok
