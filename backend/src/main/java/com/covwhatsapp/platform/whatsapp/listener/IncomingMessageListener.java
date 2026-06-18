package com.covwhatsapp.platform.whatsapp.listener;

import com.covwhatsapp.platform.ai.model.AgentResponse;
import com.covwhatsapp.platform.ai.orchestrator.AiOrchestratorService;
import com.covwhatsapp.platform.conversation.entity.Conversation;
import com.covwhatsapp.platform.conversation.entity.Message;
import com.covwhatsapp.platform.conversation.service.ConversationService;
import com.covwhatsapp.platform.customer.service.CustomerService;
import com.covwhatsapp.platform.whatsapp.client.WhatsAppCloudApiClient;
import com.covwhatsapp.platform.whatsapp.entity.MessageStatus;
import com.covwhatsapp.platform.whatsapp.event.IncomingMessageEvent;
import com.covwhatsapp.platform.whatsapp.event.MessageStatusEvent;
import com.covwhatsapp.platform.whatsapp.repository.MessageStatusRepository;
import com.covwhatsapp.platform.whatsapp.repository.WhatsAppAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class IncomingMessageListener {

    private final CustomerService customerService;
    private final ConversationService conversationService;
    private final WhatsAppAccountRepository accountRepository;
    private final WhatsAppCloudApiClient apiClient;
    private final AiOrchestratorService aiOrchestratorService;
    private final MessageStatusRepository messageStatusRepository;

    @Async
    @EventListener
    public void onIncomingMessage(IncomingMessageEvent event) {
        try {
            var account = accountRepository.findByPhoneNumberId(event.getPhoneNumberId()).orElse(null);
            if (account == null) {
                log.warn("No account for phoneNumberId {}", event.getPhoneNumberId());
                return;
            }

            var customer = customerService.findOrCreateByWhatsAppId(
                    event.getCustomerPhone(), event.getCustomerPhone(),
                    event.getSenderName(), event.getTenantId()
            );

            Conversation conversation = conversationService.findOrCreate(
                    customer.getId(), account.getId(), event.getTenantId()
            );

            Message inbound = Message.builder()
                    .whatsappMessageId(event.getWhatsappMessageId())
                    .senderType("customer")
                    .senderId(customer.getId())
                    .content(event.getContent())
                    .messageType(event.getMessageType())
                    .status("received")
                    .sentAt(Instant.ofEpochSecond(event.getTimestamp()))
                    .build();
            conversationService.addMessage(conversation.getId(), inbound, event.getTenantId());

            apiClient.markAsRead(account.getPhoneNumberId(), account.getAccessToken(),
                    event.getWhatsappMessageId());

            if (conversation.isAiMode() && "text".equals(event.getMessageType())) {
                AgentResponse agentResponse = aiOrchestratorService.process(
                        conversation.getId(), customer.getId(),
                        event.getTenantId(), event.getContent()
                );

                Message outbound = Message.builder()
                        .senderType("ai")
                        .content(agentResponse.getResponse())
                        .messageType("text")
                        .status("sent")
                        .sentAt(Instant.now())
                        .build();
                conversationService.addMessage(conversation.getId(), outbound, event.getTenantId());

                apiClient.sendText(account.getPhoneNumberId(), account.getAccessToken(),
                        event.getCustomerPhone(), agentResponse.getResponse());

                if (agentResponse.isHandoff()) {
                    conversationService.toggleAiMode(conversation.getId(), event.getTenantId(), false);
                    log.info("Conversation {} handed off to human agent", conversation.getId());
                }

                log.info("[{}] conversation {} replied (handoff={})",
                        agentResponse.getAgentType(), conversation.getId(), agentResponse.isHandoff());
            }

        } catch (Exception e) {
            log.error("Failed to process IncomingMessageEvent {}: {}", event.getWhatsappMessageId(), e.getMessage(), e);
        }
    }

    @Async
    @EventListener
    public void onMessageStatus(MessageStatusEvent event) {
        try {
            MessageStatus status = MessageStatus.builder()
                    .whatsappMessageId(event.getWhatsappMessageId())
                    .status(event.getStatus())
                    .recipientId(event.getRecipientId())
                    .receivedAt(Instant.ofEpochSecond(event.getTimestamp()))
                    .build();
            messageStatusRepository.save(status);
            log.debug("Stored delivery status '{}' for message {}", event.getStatus(), event.getWhatsappMessageId());
        } catch (Exception e) {
            log.error("Failed to store MessageStatusEvent: {}", e.getMessage());
        }
    }
}
