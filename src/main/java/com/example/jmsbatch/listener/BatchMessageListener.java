package com.example.jmsbatch.listener;

import com.example.jmsbatch.container.BatchMessageListenerContainer;
import org.springframework.stereotype.Component;

import jakarta.jms.Message;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

@Component
public class BatchMessageListener implements org.springframework.jms.listener.SessionAwareMessageListener<Message> {

    @Override
    public void onMessage(Message message, Session session) throws jakarta.jms.JMSException {
        if (message == null) return;

        List<Message> batchMessages;
        if (message instanceof BatchMessageListenerContainer.BatchMessage batchMsg) {
            batchMessages = batchMsg.messages;
        } else {
            // Fallback for single message
            batchMessages = List.of(message);
        }

        if (batchMessages.isEmpty()) return;

        // Process batch: Convert to uppercase and write to file
        try (FileWriter writer = new FileWriter("output-batch-messages.txt", true)) {
            for (Message msg : batchMessages) {
                if (msg instanceof TextMessage textMsg) {
                    String messageText = textMsg.getText();
                    String processedText = messageText.toUpperCase();
                    writer.write(processedText + "\n");
                }
            }
        } catch (IOException | jakarta.jms.JMSException e) {
            throw new jakarta.jms.JMSException("Write failed: " + e.getMessage());
        }
    }
}