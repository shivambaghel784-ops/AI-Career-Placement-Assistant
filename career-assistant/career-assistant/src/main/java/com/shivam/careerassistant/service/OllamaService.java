package com.shivam.careerassistant.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
public class OllamaService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    public String generateResponse(String prompt) {

        try {
            String requestBody = objectMapper.createObjectNode()
                    .put("model", "llama3.2:1b")
                    .put("prompt", prompt)
                    .put("stream", false)
                    .toString();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:11434/api/generate"))
                    .timeout(Duration.ofMinutes(5))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                throw new RuntimeException(
                        "Ollama API error: " + response.body()
                );
            }

            JsonNode jsonResponse =
                    objectMapper.readTree(response.body());

            return jsonResponse.path("response").asText();

        } catch (Exception exception) {
            throw new RuntimeException(
                    "Could not connect to Ollama. Make sure Ollama is running and llama3.2:1b is installed.",
                    exception
            );
        }
    }
}