package com.example.jmsbatch.listener;

import jakarta.jms.Message;
import jakarta.jms.Session;
import java.util.List;

public interface SessionAwareBatchMessageListener<T extends Message> {
    void onMessages(Session session, List<T> messages) throws Exception;
}