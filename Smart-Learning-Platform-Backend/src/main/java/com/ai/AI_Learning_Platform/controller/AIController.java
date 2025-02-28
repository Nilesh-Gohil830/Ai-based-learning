package com.ai.AI_Learning_Platform.controller;

import com.ai.AI_Learning_Platform.model.PromptRequest;
import com.ai.AI_Learning_Platform.model.User;
import com.ai.AI_Learning_Platform.repository.UserRepository;
import com.ai.AI_Learning_Platform.service.GeminiService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/gemini")
@CrossOrigin(value = "*")
public class AIController {

    @Autowired
    private final GeminiService geminiService;
    @Autowired
    private final UserRepository userRepository;

    public AIController(GeminiService geminiService, UserRepository userRepository) {
        this.geminiService = geminiService;
        this.userRepository = userRepository;
    }

//    @GetMapping("/course")
//    public String generateCourse() {
//        return geminiService.generateContent("Generate a JSON course structure with a title, description, sections, and levels. Follow this format(give all these params and big content: { \\\\\\\"title\\\\\\\": \\\\\\\"Course Title\\\\\\\", \\\\\\\"description\\\\\\\": \\\\\\\"Brief overview\\\\\\\", \\\\\\\"contents\\\\\\\": [{\\\\\\\"id\\\\\\\": 1, \\\\\\\"sectionTitle\\\\\\\": \\\\\\\"Intro\\\\\\\", \\\\\\\"body\\\\\\\": \\\\\\\"Content here...\\\\\\\"}], \\\\\\\"level\\\\\\\": \\\\\\\"Beginner\\\\\\\", \\\\\\\"createdByAI\\\\\\\": true } ");
//    }

    @GetMapping("/course/user/{userId}")
    public String generateCourse(@PathVariable Long userId) {
        try {
            // Fetch user from DB
            User user = userRepository.findById(userId).orElse(null);
            if (user == null || user.getMainInterest() == null) {
                return "{\"error\": \"User not found or main interest is missing\"}";
            }

            // Properly escape the JSON format
            String prompt = "Generate a JSON course structure based on the user's interest: " + user.getMainInterest() +
                    ". Follow this exact JSON format: { \\\"title\\\": \\\"Course Title\\\", \\\"description\\\": \\\"Brief overview\\\", " +
                    "\\\"contents\\\": [{ \\\"id\\\": 1, \\\"sectionTitle\\\": \\\"Intro\\\", \\\"body\\\": \\\"Content here...\\\" }], " +
                    "\\\"level\\\": \\\"Beginner\\\", \\\"createdByAI\\\": true }.";

            // Call Gemini API
            String aiResponse = geminiService.generateContent(prompt);

            // Validate if response is valid JSON
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.readTree(aiResponse); // If invalid, will throw an exception

            return aiResponse;

        } catch (Exception e) {
            return "{\"error\": \"An unexpected error occurred\"}";
        }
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
