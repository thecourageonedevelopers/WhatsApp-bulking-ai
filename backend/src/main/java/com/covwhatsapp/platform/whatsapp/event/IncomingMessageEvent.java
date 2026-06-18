package com.covwhatsapp.platform.whatsapp.event;

import lombok.Getter;

import java.util.UUID;

@Getter
public class IncomingMessageEvent {

    private final String customerPhone;
    private final String senderName;
    private final String content;
    private final String whatsappMessageId;
    private final String messageType;
    private final long timestamp;
    private final String phoneNumberId;
    private final UUID tenantId;

    public IncomingMessageEvent(String customerPhone, String senderName, String content,
                                 String whatsappMessageId, String messageType, long timestamp,
                                 String phoneNumberId, UUID tenantId) {
        this.customerPhone = customerPhone;
        this.senderName = senderName;
        this.content = content;
        this.whatsappMessageId = whatsappMessageId;
        this.messageType = messageType;
        this.timestamp = timestamp;
        this.phoneNumberId = phoneNumberId;
        this.tenantId = tenantId;
    }
}
