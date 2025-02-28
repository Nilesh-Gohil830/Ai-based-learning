package com.ai.AI_Learning_Platform.controller;

import com.ai.AI_Learning_Platform.model.PromptRequest;
import com.ai.AI_Learning_Platform.service.GeminiService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gemini")
@CrossOrigin(value = "*")
public class AIController {

    private final GeminiService geminiService;

    public AIController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @GetMapping("/course")
    public String generateCourse() {
        return geminiService.generateContent("Generate a JSON course structure with a title, description, sections, and levels. Follow this format(give all these params and big content: { \\\\\\\"title\\\\\\\": \\\\\\\"Course Title\\\\\\\", \\\\\\\"description\\\\\\\": \\\\\\\"Brief overview\\\\\\\", \\\\\\\"contents\\\\\\\": [{\\\\\\\"id\\\\\\\": 1, \\\\\\\"sectionTitle\\\\\\\": \\\\\\\"Intro\\\\\\\", \\\\\\\"body\\\\\\\": \\\\\\\"Content here...\\\\\\\"}], \\\\\\\"level\\\\\\\": \\\\\\\"Beginner\\\\\\\", \\\\\\\"createdByAI\\\\\\\": true } ");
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
}
