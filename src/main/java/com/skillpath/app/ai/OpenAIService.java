package com.skillpath.app.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
public class OpenAIService {

    private final WebClient webClient;
    private final String apiKey;
    private final String model;
    private final String apiUrl;
    private final ObjectMapper objectMapper;

    public OpenAIService(WebClient webClient,
                         @Value("${openai.api.key}") String apiKey,
                         @Value("${openai.model}") String model,
                         @Value("${openai.api.url}") String apiUrl,
                         ObjectMapper objectMapper) {
        this.webClient = webClient;
        this.apiKey = apiKey;
        this.model = model;
        this.apiUrl = apiUrl;
        this.objectMapper = objectMapper;
    }

    public JsonNode getRecommendation(com.skillpath.app.dto.RecommendationRequest request) {
        String prompt = """
                Act as an expert educational AI. Generate a personalized learning roadmap JSON.
                
                User Profile:
                - Topic: %s
                - Level: %s
                - Goal: %s
                - Timeline: %s
                - Hours/Week: %s
                - Style: %s
                - Practice: %s
                - Budget: %s
                - Barriers: %s
                - Personality: %s
                - Ideal Result: %s
                
                Instructions:
                1. Output ONLY valid JSON matching this structure.
                2. Language: ENGLISH.
                3. Personality: %s.
                
                JSON Structure:
                {
                  "title": "Short title (max 5 words)",
                  "freeCourseTitle": "Free course title",
                  "freeCourseUrl": "Valid URL (NO GUESSING)",
                  "paidCourseTitle": "Paid course title",
                  "paidCourseUrl": "Valid URL (NO GUESSING)",
                  "motivation": "Motivational message based on profile",
                  "roadmap": {
                    "overview": {
                      "goal": "Final goal description",
                      "levelPath": "Start -> End Level",
                      "estimatedDuration": "Total duration",
                      "weeklyDedication": "Hours/week",
                      "learningStyleContext": "Fit for user style"
                    },
                    "phases": [
                      {
                        "name": "Phase Name",
                        "difficulty": "Beginner/Intermediate/Advanced",
                        "duration": "Phase duration",
                        "objective": "Phase objective",
                        "nodes": [
                          {
                            "name": "Topic Name",
                            "type": "Core/Complementary/Optional",
                            "description": "Short description",
                            "practices": [{"purpose": "...", "outcome": "...", "effort": "..."}],
                            "resources": [{"title": "...", "url": "...", "type": "Free/Paid"}]
                          }
                        ],
                        "risks": ["Risk 1", "Risk 2"]
                      }
                    ]
                  }
                }
                """
                .formatted(
                        request.getGoal(),
                        request.getCurrentLevel(),
                        request.getLearningGoal(),
                        request.getTimeAvailability(),
                        request.getHoursPerWeek(),
                        request.getLearningStyle(),
                        request.getPracticeImportance(),
                        request.getBudget(),
                        request.getBarriers(),
                        request.getAiPersonality(),
                        request.getIdealResult(),
                        request.getAiPersonality());

        return callOpenAI(prompt);
    }

    public String getDiagram(JsonNode roadmap) {
        String prompt = """
                Generate a valid Mermaid.js flowchart string (graph TD) representing the following learning roadmap.
                IMPORTANT:
                1. Use simple alphanumeric IDs (e.g., A1, B2).
                2. Node text MUST be enclosed in double quotes (e.g., A1["React Hooks"]) to handle special characters.
                3. NEVER use generic names like 'Node 1'. Use the actual node names from the roadmap.
                4. Return ONLY the Mermaid string, no markdown code blocks, no JSON.
                
                Roadmap JSON:
                %s
                """.formatted(roadmap.toString());

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", "You are a helper that outputs raw text."),
                        Map.of("role", "user", "content", prompt)));

        try {
            String response = webClient.post()
                    .uri(apiUrl)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (response == null) {
                throw new RuntimeException("OpenAI returned null response");
            }

            // System.out.println("Raw OpenAI Response: " + response); // Uncomment for debugging

            JsonNode root = objectMapper.readTree(response);
            JsonNode choices = root.path("choices");
            if (choices.isMissingNode() || choices.isEmpty()) {
                System.err.println("OpenAI Response missing 'choices': " + response);
                throw new RuntimeException("OpenAI response missing 'choices' field");
            }

            JsonNode message = choices.get(0).path("message");
            if (message.isMissingNode()) {
                throw new RuntimeException("OpenAI response missing 'message' field");
            }

            String content = message.path("content").asText();
            return content; // Diagram returns String, not JsonNode

        } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
            String errorBody = e.getResponseBodyAsString();
            System.err.println("OpenAI API Error: " + errorBody);
            throw new RuntimeException("OpenAI API Error: " + e.getStatusCode() + " - " + errorBody, e);
        } catch (Exception e) {
            System.err.println("General Error in getDiagram: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to generate diagram: " + e.getMessage(), e);
        }
    }

    private JsonNode callOpenAI(String prompt) {
        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", "You are a helpful assistant that outputs JSON."),
                        Map.of("role", "user", "content", prompt)),
                "response_format", Map.of("type", "json_object"));

        try {
            String response = webClient.post()
                    .uri(apiUrl)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (response == null) {
                throw new RuntimeException("OpenAI returned null response");
            }

            // System.out.println("Raw OpenAI Response: " + response);

            JsonNode root = objectMapper.readTree(response);
            JsonNode choices = root.path("choices");
            if (choices.isMissingNode() || choices.isEmpty()) {
                System.err.println("OpenAI Response missing 'choices': " + response);
                throw new RuntimeException("OpenAI response missing 'choices' field");
            }

            String content = choices.get(0).path("message").path("content").asText();
            return objectMapper.readTree(content);

        } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
            String errorBody = e.getResponseBodyAsString();
            System.err.println("OpenAI API Error: " + errorBody);
            throw new RuntimeException("OpenAI API Error: " + e.getStatusCode() + " - " + errorBody, e);
        } catch (Exception e) {
            System.err.println("General Error calling OpenAI: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to get response from OpenAI: " + e.getMessage(), e);
        }
    }
}
