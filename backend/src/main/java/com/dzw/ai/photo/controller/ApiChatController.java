package com.dzw.ai.photo.controller;

import com.dzw.ai.photo.service.ApiChatService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@RestController
@RequestMapping("/chat")
public class ApiChatController {
    private final ApiChatService apiChatService;

    public ApiChatController(ApiChatService apiChatService) {
        this.apiChatService = apiChatService;
    }

    @PostMapping("/ask")
    public ResponseEntity<Map<String, Object>> ask(@RequestBody Map<String, String> body, HttpSession session) {
        if (session.getAttribute("user") == null) {
            return ResponseEntity.status(UNAUTHORIZED).body(errorResponse("Please login first"));
        }

        String message = body.get("message");
        String model = body.get("model");

        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(errorResponse("Question is empty"));
        }

        try {
            String answer = apiChatService.Querychat(message, model);
            Map<String, Object> map = successResponse("Query success");
            map.put("answer", answer);
            return ResponseEntity.ok(map);
        } catch (RuntimeException e) {
            return ResponseEntity.internalServerError().body(errorResponse(e.getMessage()));
        }
    }

    private static Map<String, Object> successResponse(String message) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("success", true);
        map.put("message", message);
        return map;
    }

    private static Map<String, Object> errorResponse(String message) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("success", false);
        map.put("message", message);
        return map;
    }
}
