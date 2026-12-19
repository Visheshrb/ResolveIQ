package com.resolveiq.service;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class RealtimePublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public RealtimePublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void ticketEvent(Long organizationId, String type, Long ticketId, String ticketNumber) {
        messagingTemplate.convertAndSend(
                "/topic/org/" + organizationId + "/tickets",
                Map.of(
                        "type", type,
                        "ticketId", ticketId,
                        "ticketNumber", ticketNumber
                )
        );
    }
}
