package utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class GeminiChatService {
    private static final String API_KEY = "AIzaSyC1wb2gHpK4CzvJEMj6lwZBp3FFfyRSWo0";
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1/models/gemini-2.0-flash:generateContent?key=" + API_KEY;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final List<Message> conversationHistory = new ArrayList<>();

    public static class Message {
        private final String role;
        private final String content;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }

        public String getRole() {
            return role;
        }

        public String getContent() {
            return content;
        }
    }

    public CompletableFuture<String> sendMessage(String userMessage) {
        // Add user message to history
        conversationHistory.add(new Message("user", userMessage));
        
        return CompletableFuture.supplyAsync(() -> {
            try {
                String response = callGeminiApi(userMessage);
                // Add model response to history
                conversationHistory.add(new Message("model", response));
                return response;
            } catch (Exception e) {
                e.printStackTrace();
                return "Sorry, I encountered an error: " + e.getMessage();
            }
        });
    }

    private String callGeminiApi(String message) throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(API_URL);
            httpPost.setHeader("Content-Type", "application/json");

            // Create request payload
            ObjectNode rootNode = objectMapper.createObjectNode();
            ArrayNode contentsArray = rootNode.putArray("contents");
            
            // Add conversation history
            for (Message msg : conversationHistory) {
                ObjectNode messageNode = contentsArray.addObject();
                messageNode.put("role", msg.getRole());
                
                ArrayNode partsArray = messageNode.putArray("parts");
                ObjectNode textPart = partsArray.addObject();
                textPart.put("text", msg.getContent());
            }
            
            // Add configuration
            ObjectNode generationConfig = rootNode.putObject("generationConfig");
            generationConfig.put("temperature", 0.7);
            generationConfig.put("topK", 40);
            generationConfig.put("topP", 0.95);
            generationConfig.put("maxOutputTokens", 2048);

            String jsonPayload = objectMapper.writeValueAsString(rootNode);
            httpPost.setEntity(new StringEntity(jsonPayload, ContentType.APPLICATION_JSON));

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    String result = EntityUtils.toString(entity);
                    return extractTextFromResponse(result);
                } else {
                    throw new IOException("Empty response from API");
                }
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private String extractTextFromResponse(String jsonResponse) throws JsonProcessingException {
        JsonNode rootNode = objectMapper.readTree(jsonResponse);
        JsonNode candidates = rootNode.path("candidates");
        
        if (candidates.isArray() && candidates.size() > 0) {
            JsonNode firstCandidate = candidates.get(0);
            JsonNode content = firstCandidate.path("content");
            JsonNode parts = content.path("parts");
            
            if (parts.isArray() && parts.size() > 0) {
                return parts.get(0).path("text").asText();
            }
        }
        
        // Fallback for error case
        JsonNode error = rootNode.path("error");
        if (!error.isMissingNode()) {
            return "Error: " + error.path("message").asText();
        }
        
        return "Unable to parse response from Gemini API";
    }
    
    public void clearHistory() {
        conversationHistory.clear();
    }
} 