package com.skillpath.app.controller;

import com.skillpath.app.dto.RecommendationRequest;
import com.skillpath.app.dto.RecommendationResponse;
import com.skillpath.app.service.RateLimitingService;
import com.skillpath.app.service.RecommendationService;
import io.github.bucket4j.Bucket;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for managing AI-generated recommendations.
 * Handles generation, retrieval, progress updates, and deletion of learning
 * paths.
 */
@RestController
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Recommendations", description = "Operations related to AI recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final RateLimitingService rateLimitingService;

    /**
     * Generates a new learning path recommendation based on the user's goal.
     *
     * @param request        The recommendation request containing the user's goal.
     * @param authentication The current user's authentication details.
     * @return The generated recommendation response.
     */
    @PostMapping("/ai/recommend")
    @Operation(summary = "Generate Recommendation", description = "Generates a personalized learning path using AI based on the user's goal.", requestBody = @RequestBody(content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"goal\": \"Learn Python for Data Science\", \"currentLevel\": \"Beginner\", \"learningGoal\": \"Become a Data Analyst\", \"timeAvailability\": \"10 hours/week\", \"learningStyle\": [\"Visual\", \"Interactive\"], \"budget\": \"Free resources only\", \"aiPersonality\": \"Professional\"}"))))
    public RecommendationResponse getRecommendation(
            @Valid @org.springframework.web.bind.annotation.RequestBody RecommendationRequest request,
            Authentication authentication) {

        Bucket bucket = rateLimitingService.resolveBucket(authentication.getName());
        if (!bucket.tryConsume(1)) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS, "Rate limit exceeded. Try again later.");
        }

        return recommendationService.generateRecommendation(request, authentication.getName());
    }

    /**
     * Retrieves the history of generated recommendations for the authenticated
     * user.
     *
     * @param authentication The current user's authentication details.
     * @return A list of recommendation responses.
     */
    @GetMapping("/recommendations/history")
    @Operation(summary = "Get User History", description = "Retrieves the history of generated recommendations for the authenticated user.")
    public List<RecommendationResponse> getHistory(Authentication authentication) {
        return recommendationService.getHistory(authentication.getName());
    }

    /**
     * Updates the progress of a specific recommendation.
     *
     * @param id             The ID of the recommendation to update.
     * @param payload        The update payload containing progress and completed
     *                       steps.
     * @param authentication The current user's authentication details.
     */
    @PatchMapping("/recommendations/{id}/progress")
    @Operation(summary = "Update Progress", description = "Updates the progress and completed steps of a recommendation.")
    @SuppressWarnings("unchecked")
    public void updateProgress(
            @PathVariable UUID id,
            @org.springframework.web.bind.annotation.RequestBody Map<String, Object> payload,
            Authentication authentication) {
        Integer progress = (Integer) payload.get("progress");
        List<String> completedStepIds = (List<String>) payload.get("completedStepIds");
        recommendationService.updateProgress(id, progress, completedStepIds, authentication.getName());
    }

    /**
     * Deletes a specific recommendation.
     *
     * @param id             The ID of the recommendation to delete.
     * @param authentication The current user's authentication details.
     */
    @DeleteMapping("/recommendations/{id}")
    @Operation(summary = "Delete Recommendation", description = "Deletes a recommendation (User must own it).")
    public void deleteRecommendation(
            @PathVariable UUID id,
            Authentication authentication) {
        recommendationService.deleteRecommendation(id, authentication.getName());
    }

    /**
     * Generates a Mermaid diagram for a specific recommendation.
     *
     * @param id The ID of the recommendation.
     * @return A map containing the generated Mermaid diagram string.
     */
    @PostMapping("/recommendations/{id}/diagram")
    @Operation(summary = "Generate Diagram", description = "Generates the Mermaid diagram for an existing recommendation (Lazy Loading).")
    public Map<String, String> generateDiagram(@PathVariable UUID id) {
        String diagram = recommendationService.generateDiagram(id);
        return Map.of("mermaidDiagram", diagram);
    }
}
