package com.dzw.ai.photo.service.impl;

import com.dzw.ai.photo.service.ApiChatService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;

@Service
public class ApiChatServiceImpl implements ApiChatService {
    @Value("${deepseek.api.key}")
    private String apiKeyFromConfig;

    @Value("${deepseek.api.url}")
    private String apiUrl;

    @Value("${deepseek.api.model}")
    private String defaultModel;

    @Override
    public String Querychat(String message, String model) {
        String userContent = message == null ? "" : message.trim();
        if (userContent.isEmpty()) {
            return "Question is empty";
        }

        String resolvedModel = (model == null || model.isBlank()) ? defaultModel : model.trim();
        String apiKey = apiKeyFromConfig;
        if (apiKey == null || apiKey.isBlank()) {
            apiKey = System.getenv("DEEPSEEK_API_KEY");
        }

        if (apiKey == null || apiKey.isBlank()) {
            return "DEEPSEEK_API_KEY is not set";
        }

        if (apiUrl == null || apiUrl.isBlank()) {
            return "DEEPSEEK_API_URL is not set";
        }

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            HashMap<String, Object> requestMap = new HashMap<>();
            requestMap.put("model", resolvedModel);
            requestMap.put("stream", false);

            ArrayList<HashMap<String, String>> messages = new ArrayList<>();
            messages.add(new HashMap<String, String>() {{
                put("role", "system");
                put("content", "You are a helpful assistant for a photo management system. Answer in Chinese when the user asks in Chinese.");
            }});
            messages.add(new HashMap<String, String>() {{
                put("role", "user");
                put("content", userContent);
            }});
            requestMap.put("messages", messages);

            String requestBody = objectMapper.writeValueAsString(requestMap);
            HttpURLConnection connection = (HttpURLConnection) new URL(apiUrl).openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Authorization", "Bearer " + apiKey);
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(60000);
            connection.setDoOutput(true);

            try (OutputStream os = connection.getOutputStream()) {
                os.write(requestBody.getBytes(StandardCharsets.UTF_8));
            }

            int statusCode = connection.getResponseCode();
            InputStream inputStream = statusCode >= 200 && statusCode < 300
                    ? connection.getInputStream()
                    : connection.getErrorStream();
            String response = readAll(inputStream);

            if (statusCode < 200 || statusCode >= 300) {
                throw new RuntimeException("DeepSeek request failed, status code: " + statusCode + ", response: " + response);
            }

            JsonNode root = objectMapper.readTree(response);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                String reply = choices.get(0).path("message").path("content").asText(null);
                if (reply != null && !reply.isBlank()) {
                    return reply;
                }
            }

            throw new RuntimeException("Failed to parse reply from DeepSeek response");
        } catch (IOException e) {
            throw new RuntimeException("DeepSeek request failed: " + e.getClass().getSimpleName() + " - " + e.getMessage(), e);
        }
    }

    private String readAll(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }
}
