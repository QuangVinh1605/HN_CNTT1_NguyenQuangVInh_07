package org.example.hackathon_de07.controller;

import org.example.hackathon_de07.model.dto.request.ChatRequest;
import org.example.hackathon_de07.model.dto.response.ChatResponse;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ai.chat.client.ChatClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.when;

class ChatControllerTest {

    @Test
    void chat_ReturnsExpectedResponse() {
        ChatClient chatClient = Mockito.mock(ChatClient.class, RETURNS_DEEP_STUBS);
        ChatController controller = new ChatController(chatClient);

        when(chatClient.prompt().user(anyString()).advisors(Mockito.any(java.util.function.Consumer.class)).call().content())
                .thenReturn("Nhà hàng FoodHub ở số 123 đường ABC.");

        ChatRequest request = new ChatRequest("session-001", "Nhà hàng FoodHub ở đâu?");
        ChatResponse response = controller.chat(request);

        assertNotNull(response);
        assertEquals("session-001", response.sessionId());
        assertEquals("Nhà hàng FoodHub ở số 123 đường ABC.", response.message());
    }
}
