package com.ai.AI_Learning_Platform.controller;

import com.ai.AI_Learning_Platform.model.PromptRequest;
import com.ai.AI_Learning_Platform.service.GeminiService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gemini")
public class AIController {

    private final GeminiService geminiService;

    public AIController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @GetMapping("/course")
    public String generateCourse() {
        return geminiService.generateContent("Generate a JSON course structure with the following fields: title (string), description (string), contents (array of objects with id, sectionTitle, body), level (string), createdByAI (boolean). Provide only the JSON output with big content body.");
    }

    @GetMapping("/quiz")
    public String generateQuiz() {
        return geminiService.generateContent("Generate a quiz in JSON format.");
    }

    @GetMapping("/question")
    public String generateQuestion() {
        return geminiService.generateContent("Generate a multiple-choice question in JSON format.");
    }

    @PostMapping("/generate")
    public String generateContent(@RequestBody PromptRequest request) {
        return geminiService.generateContent(request.getPrompt());
    }
    @PostMapping("/generate")
    public String generateContent() {
        return geminiService.generateContent();
    }
}
