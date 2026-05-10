package com.example.external.ledger;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Random;

@Component
public class MockWsServer extends TextWebSocketHandler {

    private final Random random = new Random();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        System.out.println("Mock System B: client connected");
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        String incoming = message.getPayload();
        System.out.println("Mock System B received: " + incoming);

        // 5% chance to drop connection
        if (random.nextDouble() < 0.05) {
            System.out.println("Mock System B: dropping connection");
            session.close();
            return;
        }

        String txId = extract("transactionId", incoming);

        String status;
        double r = random.nextDouble();
        if (r < 0.05) {
            status = "ERR_BUSY";
        } else if (r < 0.80) {
            status = "SUCCESS";
        } else {
            status = "FAILED";
        }

        String reply = """
        {
          "transactionId": "%s",
          "status": "%s"
        }
        """.formatted(txId, status);

        System.out.println("Mock System B sending: " + reply);
        session.sendMessage(new TextMessage(reply));
    }

    private String extract(String field, String json) {
        int idx = json.indexOf(field);
        if (idx == -1) return null;
        int start = json.indexOf("\"", idx + field.length() + 2) + 1;
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
    }
}
