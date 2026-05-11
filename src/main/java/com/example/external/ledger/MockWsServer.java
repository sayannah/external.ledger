package com.example.external.ledger;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Random;

@Component
public class MockWsServer extends TextWebSocketHandler {

    private final Random random = new Random();

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String incoming = message.getPayload();
        System.out.println("Mock System B received: " + incoming);

        // 5% chance to drop connection
        if (random.nextDouble() < 0.05) {
            System.out.println("Mock System B: dropping connection");
            session.close();
            return;
        }

        String txId = JsonUtils.extractField(incoming, "transactionId");

        String status;
        double r = random.nextDouble();
        if (r < 0.05) {
            status = "ERR_BUSY";
        } else if (r < 0.85) {
            status = "SUCCESS";
        } else {
            status = "FAILED";
        }

        String response = """
            {
              "transactionId": "%s",
              "status": "%s"
            }
            """.formatted(txId, status);

        session.sendMessage(new TextMessage(response));
        System.out.println("Mock System B sending: " + response);
    }
}
