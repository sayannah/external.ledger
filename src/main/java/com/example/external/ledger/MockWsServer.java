package com.example.external.ledger;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class MockWsServer extends TextWebSocketHandler {

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        System.out.println("Mock WS: client connected");
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        try {
            var incoming = message.getPayload();
            System.out.println("Mock WS received: " + incoming);

            // Random outcome
            boolean ok = Math.random() < 0.85;
            String reply = incoming.replace("payload", "result")
                    .replace("hello", ok ? "SUCCESS" : "FAILED");

            session.sendMessage(new TextMessage(reply));
        } catch (Exception ignored) {}
    }
}