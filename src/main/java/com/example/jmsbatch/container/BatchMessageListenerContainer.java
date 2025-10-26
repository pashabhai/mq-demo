package com.example.jmsbatch.container;

import org.springframework.jms.listener.DefaultMessageListenerContainer;
import org.springframework.lang.Nullable;

import jakarta.jms.Destination;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageConsumer;

import java.util.ArrayList;
import java.util.Enumeration;

public class BatchMessageListenerContainer extends DefaultMessageListenerContainer {

    private int batchSize = 10;

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }

    @Override
    public void setConcurrency(String concurrencyLimit) {
        // Inherited from parent; parse and delegate
        if (concurrencyLimit == null || concurrencyLimit.isEmpty()) {
            setConcurrentConsumers(1);
            return;
        }
        int separatorIndex = concurrencyLimit.indexOf('-');
        if (separatorIndex != -1) {
            int minConcurrency = Integer.parseInt(concurrencyLimit.substring(0, separatorIndex).trim());
            int maxConcurrency = Integer.parseInt(concurrencyLimit.substring(separatorIndex + 1).trim());
            setConcurrentConsumers(minConcurrency);
            setMaxConcurrentConsumers(maxConcurrency);
        } else {
            int concurrency = Integer.parseInt(concurrencyLimit.trim());
            setConcurrentConsumers(concurrency);
        }
    }

    /**
     * Override to return a BatchMessage containing up to batchSize real messages.
     */
    @Override
    @Nullable
    protected Message receiveMessage(MessageConsumer consumer) throws JMSException {
        BatchMessage batch = new BatchMessage();
        while (!batch.releaseAfterMessage(super.receiveMessage(consumer))) {
            // Loop until batch full or no more messages
        }
        return batch.messages.isEmpty() ? null : batch;
    }

    /**
     * Inner class: Container for batch of real JMS messages; implements Message with dummies.
     */
    public class BatchMessage implements Message {

        public final ArrayList<Message> messages = new ArrayList<>();

        /**
         * Add message; return true if ready to release batch.
         */
        public boolean releaseAfterMessage(Message message) {
            if (message != null) {
                messages.add(message);
            }
            return message == null || messages.size() >= batchSize;
        }

        // Dummy implementations for jakarta.jms.Message (not used; just for container role)
        @Override
        public String getJMSMessageID() throws JMSException { return null; }

        @Override
        public void setJMSMessageID(String s) throws JMSException { }

        @Override
        public long getJMSTimestamp() throws JMSException { return 0; }

        @Override
        public void setJMSTimestamp(long l) throws JMSException { }

        @Override
        public byte[] getJMSCorrelationIDAsBytes() throws JMSException { return new byte[0]; }

        @Override
        public void setJMSCorrelationIDAsBytes(byte[] bytes) throws JMSException { }

        @Override
        public void setJMSCorrelationID(String s) throws JMSException { }

        @Override
        public String getJMSCorrelationID() throws JMSException { return null; }

        @Override
        public Destination getJMSReplyTo() throws JMSException { return null; }

        @Override
        public void setJMSReplyTo(Destination destination) throws JMSException { }

        @Override
        public Destination getJMSDestination() throws JMSException { return null; }

        @Override
        public void setJMSDestination(Destination destination) throws JMSException { }

        @Override
        public int getJMSDeliveryMode() throws JMSException { return 0; }

        @Override
        public void setJMSDeliveryMode(int i) throws JMSException { }

        @Override
        public boolean getJMSRedelivered() throws JMSException { return false; }

        @Override
        public void setJMSRedelivered(boolean b) throws JMSException { }

        @Override
        public String getJMSType() throws JMSException { return null; }

        @Override
        public void setJMSType(String s) throws JMSException { }

        @Override
        public long getJMSExpiration() throws JMSException { return 0; }

        @Override
        public void setJMSExpiration(long l) throws JMSException { }

        @Override
        public long getJMSDeliveryTime() throws JMSException { return 0; }

        @Override
        public void setJMSDeliveryTime(long l) throws JMSException { }

        @Override
        public int getJMSPriority() throws JMSException { return 0; }

        @Override
        public void setJMSPriority(int i) throws JMSException { }

        @Override
        public void clearProperties() throws JMSException { }

        @Override
        public boolean propertyExists(String s) throws JMSException { return false; }

        @Override
        public boolean getBooleanProperty(String s) throws JMSException { return false; }

        @Override
        public byte getByteProperty(String s) throws JMSException { return 0; }

        @Override
        public short getShortProperty(String s) throws JMSException { return 0; }

        @Override
        public int getIntProperty(String s) throws JMSException { return 0; }

        @Override
        public long getLongProperty(String s) throws JMSException { return 0; }

        @Override
        public float getFloatProperty(String s) throws JMSException { return 0f; }

        @Override
        public double getDoubleProperty(String s) throws JMSException { return 0d; }

        @Override
        public String getStringProperty(String s) throws JMSException { return null; }

        @Override
        public Object getObjectProperty(String s) throws JMSException { return null; }

        @Override
        public Enumeration getPropertyNames() throws JMSException { return null; }

        @Override
        public void setBooleanProperty(String s, boolean b) throws JMSException { }

        @Override
        public void setByteProperty(String s, byte b) throws JMSException { }

        @Override
        public void setShortProperty(String s, short i) throws JMSException { }

        @Override
        public void setIntProperty(String s, int i) throws JMSException { }

        @Override
        public void setLongProperty(String s, long l) throws JMSException { }

        @Override
        public void setFloatProperty(String s, float v) throws JMSException { }

        @Override
        public void setDoubleProperty(String s, double v) throws JMSException { }

        @Override
        public void setStringProperty(String s, String s1) throws JMSException { }

        @Override
        public void setObjectProperty(String s, Object o) throws JMSException { }

        @Override
        public void acknowledge() throws JMSException { }

        @Override
        public void clearBody() throws JMSException { }

        @Override
        public <T> T getBody(Class<T> aClass) throws JMSException { return null; }

        @Override
        public boolean isBodyAssignableTo(Class aClass) throws JMSException { return false; }
    }
}