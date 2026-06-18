package com.covwhatsapp.platform.whatsapp.event;

import lombok.Getter;

@Getter
public class MessageStatusEvent {

    private final String whatsappMessageId;
    private final String status;
    private final String recipientId;
    private final long timestamp;

    public MessageStatusEvent(String whatsappMessageId, String status, String recipientId, long timestamp) {
        this.whatsappMessageId = whatsappMessageId;
        this.status = status;
        this.recipientId = recipientId;
        this.timestamp = timestamp;
    }
}
