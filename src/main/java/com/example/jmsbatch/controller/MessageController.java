package com.example.jmsbatch.controller;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.Message;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MessageController {

    private final JmsTemplate jmsTemplate;
    
    @Value("${app.jms.destination:SAMPLE.QUEUE}")
    private String destination;

    public MessageController(ConnectionFactory connectionFactory) {
        this.jmsTemplate = new JmsTemplate(connectionFactory);
    }

    /**
     * Send multiple messages to the queue
     * Example: POST /api/messages/send?count=15
     */
    @PostMapping("/messages/send")
    public ResponseEntity<Map<String, Object>> sendMessages(@RequestParam(defaultValue = "10") int count) {
        try {
            for (int i = 1; i <= count; i++) {
                String messageText = "Test message " + i + " - " + System.currentTimeMillis();
                jmsTemplate.send(destination, session -> {
                    Message message = session.createTextMessage(messageText);
                    return message;
                });
                System.out.println("Sent message: " + messageText);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("messagesSent", count);
            response.put("destination", destination);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error sending messages: " + e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Send a single custom message
     * Example: POST /api/messages/send-one
     * Body: { "text": "My custom message" }
     */
    @PostMapping("/messages/send-one")
    public ResponseEntity<Map<String, Object>> sendOneMessage(@RequestBody Map<String, String> request) {
        try {
            String messageText = request.getOrDefault("text", "Default message");
            jmsTemplate.send(destination, session -> session.createTextMessage(messageText));
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", messageText);
            response.put("destination", destination);
            
            System.out.println("Sent message: " + messageText);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error sending message: " + e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Get queue depth (approximate count of messages)
     * Example: GET /api/queue/depth
     */
    @GetMapping("/queue/depth")
    public ResponseEntity<Map<String, Object>> getQueueDepth() {
        try {
            // Browse the queue to count messages
            int depth = jmsTemplate.browse(destination, (session, browser) -> {
                int count = 0;
                var enumeration = browser.getEnumeration();
                while (enumeration.hasMoreElements()) {
                    enumeration.nextElement();
                    count++;
                }
                return count;
            });
            
            Map<String, Object> response = new HashMap<>();
            response.put("destination", destination);
            response.put("depth", depth);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error getting queue depth: " + e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Health check endpoint
     * Example: GET /api/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("destination", destination);
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
}
