package com.ai.AI_Learning_Platform.controller;

import com.ai.AI_Learning_Platform.model.Course;
import com.ai.AI_Learning_Platform.model.CourseContent;
import com.ai.AI_Learning_Platform.model.User;
import com.ai.AI_Learning_Platform.repository.CourseContentRepository;
import com.ai.AI_Learning_Platform.repository.CourseRepository;
import com.ai.AI_Learning_Platform.repository.UserRepository;
import com.ai.AI_Learning_Platform.service.CourseService;
import com.ai.AI_Learning_Platform.service.GeminiService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;

import java.util.*;

@RestController
@RequestMapping("/api/courses")
@CrossOrigin(value = "*")
@RequiredArgsConstructor
@ToString
public class CourseController {
    @Autowired
    private final CourseService courseService;
    @Autowired
    private final UserRepository userRepository;
    @Autowired
    private final GeminiService geminiService;
    @Autowired
    private final CourseRepository courseRepository;
    @Autowired
    private final CourseContentRepository courseContentRepository;

//    // Create Course
//    @PostMapping
//    public ResponseEntity<Course> createCourse(@RequestBody Course course) {
//        return ResponseEntity.ok(courseService.createCourse(course));
//    }

    @PostMapping("/user/{userId}")
    public ResponseEntity<?> createCourse(@PathVariable Long userId, @RequestBody Course course) {
        try {
            // Fetch user from DB
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "User not found"));
            }

            // Set user to the course and save
            course.setUser(user);
            Course savedCourse = courseService.createCourse(course, userId);

            return ResponseEntity.ok(savedCourse);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to create course", "details", e.getMessage()));
        }
    }

    @PostMapping("/course/user/{userId}")
    public ResponseEntity<?> generateAndSaveCourse(@PathVariable Long userId) {
        try {
            User user = userRepository.findById(userId).orElse(null);
            if (user == null || user.getMainInterest() == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "User not found or main interest is missing"));
            }

            ObjectMapper objectMapper = new ObjectMapper();

            // ✅ Corrected Gemini API Request Payload
            Map<String, Object> requestPayload = Map.of(
                    "contents", List.of(
                            Map.of(
                                    "role", "user",
                                    "parts", List.of(
                                            Map.of(
                                                    "text", "Generate a structured JSON response for a course based on the user's interest: "
                                                            + user.getMainInterest() + ". \n\n" +
                                                            "The response **must** follow this exact structure:\n\n" +
                                                            "{\n" +
                                                            "  \"title\": \"Course Title\",\n" +
                                                            "  \"description\": \"Brief overview of the course\",\n" +
                                                            "  \"level\": \"Beginner\", \n" +
                                                            "  \"contents\": [\n" +
                                                            "    {\"id\": 1, \"sectionTitle\": \"Introduction\", \"body\": \"Section details...\"},\n" +
                                                            "    {\"id\": 2, \"sectionTitle\": \"Next Topic\", \"body\": \"More details...\"}\n" +
                                                            "  ]\n" +
                                                            "}\n\n" +
                                                            "✅ Rules:\n" +
                                                            "- Ensure the response is **valid JSON** (no extra text).\n" +
                                                            "- Generate at least **4-5 sections**.\n" +
                                                            "- Set the `level` to `Beginner`, `Intermediate`, or `Advanced` based on difficulty.\n"
                                            )
                                    )
                            )
                    )
            );

            String requestBody = objectMapper.writeValueAsString(requestPayload);
            System.out.println("Sending JSON Request: " + requestBody);

            // ✅ Call Gemini API
            String aiResponse = geminiService.generateContent(requestBody);
            System.out.println("Raw AI Response: " + aiResponse);

            // ✅ Ensure AI response is JSON
            if (!aiResponse.trim().startsWith("{")) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid JSON response from AI", "response", aiResponse));
            }

            JsonNode jsonNode = objectMapper.readTree(aiResponse);

            // ✅ Validate JSON Fields
            if (!jsonNode.has("title") || !jsonNode.has("description") || !jsonNode.has("level")) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "AI response is missing required fields", "response", aiResponse));
            }

            // ✅ Save Course
            Course course = new Course();
            course.setTitle(jsonNode.get("title").asText());
            course.setDescription(jsonNode.get("description").asText());
            course.setLevel(jsonNode.get("level").asText());
            course.setCreatedByAI(true);
            course.setUser(user);

            Course savedCourse = courseRepository.save(course);

            // ✅ Save Course Contents
            List<CourseContent> contentList = new ArrayList<>();
            if (jsonNode.has("contents") && jsonNode.get("contents").isArray()) {
                for (JsonNode contentNode : jsonNode.get("contents")) {
                    if (!contentNode.has("sectionTitle") || !contentNode.has("body")) continue;

                    CourseContent content = new CourseContent();
                    content.setSectionTitle(contentNode.get("sectionTitle").asText());
                    content.setBody(contentNode.get("body").asText());
                    content.setCourse(savedCourse);
                    contentList.add(content);
                }
            }

            courseContentRepository.saveAll(contentList);
            return ResponseEntity.ok(savedCourse);

        } catch (HttpClientErrorException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Gemini API request failed", "details", e.getResponseBodyAsString()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Unexpected error", "details", e.getMessage()));
        }
    }




    @GetMapping("/course/user/{userId}")
    public ResponseEntity<?> fetchGeneratedCourse(@PathVariable Long userId) {
        try {
            // Step 1: Fetch user from DB
            User user = userRepository.findById(userId).orElse(null);
            if (user == null || user.getMainInterest() == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "User not found or interest missing"));
            }

            // Step 2: Generate Course JSON from AI
            String prompt = "Generate a detailed JSON course structure based on the user's interest: " + user.getMainInterest() +
                    ". Format it like this: { \"title\": \"Course Title\", \"description\": \"Brief overview\", " +
                    "\"contents\": [{ \"id\": 1, \"sectionTitle\": \"Intro\", \"body\": \"Content here...\" }], " +
                    "\"level\": \"Beginner\", \"createdByAI\": true }.";

            String aiResponse = geminiService.generateContent(prompt);

            // Step 3: Convert AI Response (JSON) to Course Object
            ObjectMapper objectMapper = new ObjectMapper();
            Course aiGeneratedCourse = objectMapper.readValue(aiResponse, Course.class);

            // Step 4: Set user and save to DB
            aiGeneratedCourse.setUser(user);
            Course savedCourse = courseService.createCourse(aiGeneratedCourse, userId);

            return ResponseEntity.ok(savedCourse);

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to process AI response", "details", e.getMessage()));
        }
    }


    // Get All Courses
    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    // Get Course by ID
    @GetMapping("/{id}")
    public ResponseEntity<Optional<Course>> getCourseById(@PathVariable UUID id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Course>> getCoursesByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(courseService.getCoursesByUserId(userId));
    }


    // ✅ Update Course (with optional user update)
    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(@PathVariable UUID id, @RequestParam(required = false) Long userId, @RequestBody Course updatedCourse) {
        return ResponseEntity.ok(courseService.updateCourse(id, userId, updatedCourse));
    }

    // Delete Course
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable UUID id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
}