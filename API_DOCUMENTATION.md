# IBM MQ Batch Processing Demo - API Documentation

## Overview
This application demonstrates batch processing of IBM MQ messages using Spring Boot. Messages sent to the queue are automatically consumed and processed in batches.

## Configuration
- **Queue Name**: `SAMPLE.QUEUE`
- **Batch Size**: 10 messages per batch (configurable in `application.yml`)
- **Receive Timeout**: 5000ms (5 seconds)
- **IBM MQ Host**: `ibmmq:1414`
- **Queue Manager**: `QM1`

## REST API Endpoints

### 1. Health Check
**GET** `/api/health`

Check if the application is running and connected to IBM MQ.

**Response:**
```json
{
  "status": "UP",
  "destination": "SAMPLE.QUEUE",
  "timestamp": 1761176234421
}
```

### 2. Send Multiple Messages
**POST** `/api/messages/send?count={number}`

Send multiple test messages to the queue.

**Parameters:**
- `count` (optional, default: 10) - Number of messages to send

**Example:**
```bash
curl -X POST 'http://localhost:8080/api/messages/send?count=15'
```

**Response:**
```json
{
  "messagesSent": 15,
  "destination": "SAMPLE.QUEUE",
  "status": "success"
}
```

### 3. Send Single Custom Message
**POST** `/api/messages/send-one`

Send a single custom message to the queue.

**Request Body:**
```json
{
  "text": "My custom message"
}
```

**Example:**
```bash
curl -X POST http://localhost:8080/api/messages/send-one \
  -H "Content-Type: application/json" \
  -d '{"text": "Hello from IBM MQ!"}'
```

**Response:**
```json
{
  "status": "success",
  "message": "Hello from IBM MQ!",
  "destination": "SAMPLE.QUEUE"
}
```

### 4. Get Queue Depth
**GET** `/api/queue/depth`

Get the current number of messages in the queue.

**Example:**
```bash
curl http://localhost:8080/api/queue/depth
```

**Response:**
```json
{
  "destination": "SAMPLE.QUEUE",
  "depth": 0
}
```

## How Batch Processing Works

1. **Message Arrival**: Messages are sent to `SAMPLE.QUEUE` via the REST API or directly to IBM MQ
2. **Batch Collection**: The `BatchMessageListenerContainer` collects messages up to the configured batch size (10 messages)
3. **Timeout Handling**: If fewer than 10 messages arrive within the receive timeout (5 seconds), the available messages are processed as a batch
4. **Processing**: The `BatchMessageListener` processes the entire batch in a single transaction
5. **Commit/Rollback**: If processing succeeds, all messages are committed; if it fails, all messages are rolled back

## Running the Application

### Start with Docker Compose
```bash
docker-compose up --build
```

### Test the Application
```bash
# Send 25 messages
curl -X POST 'http://localhost:8080/api/messages/send?count=25'

# Check queue depth
curl http://localhost:8080/api/queue/depth

# Check health
curl http://localhost:8080/api/health
```

## Architecture

- **Spring Boot 3.2.0**
- **IBM MQ 9.3.5**
- **Jakarta JMS API**
- **Custom Batch Listener Container** for efficient batch processing
- **Transaction Management** for reliable message processing

## Key Features

✅ **Batch Processing**: Process multiple messages in a single transaction  
✅ **Configurable Batch Size**: Adjust batch size via configuration  
✅ **Timeout Handling**: Process partial batches when timeout is reached  
✅ **Transaction Support**: All-or-nothing processing with rollback capability  
✅ **REST API**: Easy message sending and monitoring  
✅ **Docker Support**: Fully containerized with Docker Compose  

## Notes

- Messages are processed automatically by the batch listener
- The application uses a regular `ConnectionFactory` (not `CachingConnectionFactory`) to avoid circular dependency issues
- Queue permissions are configured for the `app` user in IBM MQ
