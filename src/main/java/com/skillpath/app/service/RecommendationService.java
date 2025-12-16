package com.skillpath.app.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillpath.app.ai.OpenAIService;
import com.skillpath.app.dto.RecommendationRequest;
import com.skillpath.app.dto.RecommendationResponse;
import com.skillpath.app.entity.Recommendation;
import com.skillpath.app.entity.User;
import com.skillpath.app.repository.RecommendationRepository;
import com.skillpath.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing recommendations.
 * Handles business logic for AI generation, database operations, and diagram
 * generation.
 */
@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final OpenAIService openAIService;
    private final RecommendationRepository recommendationRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    /**
     * Generates a recommendation using AI and saves it to the database.
     *
     * @param request   The recommendation request.
     * @param userEmail The email of the requesting user.
     * @return The generated recommendation response.
     */
    public RecommendationResponse generateRecommendation(RecommendationRequest request, String userEmail) {
        JsonNode aiResponse = openAIService.getRecommendation(request);

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "User not found"));

        Recommendation recommendation = new Recommendation();
        recommendation.setGoalName(request.getGoal());
        recommendation.setTitle(aiResponse.path("title").asText(request.getGoal())); // Fallback to goal if missing
        recommendation.setFreeCourseTitle(aiResponse.path("freeCourseTitle").asText());
        recommendation.setFreeCourseUrl(aiResponse.path("freeCourseUrl").asText());
        recommendation.setPaidCourseTitle(aiResponse.path("paidCourseTitle").asText());
        recommendation.setPaidCourseUrl(aiResponse.path("paidCourseUrl").asText());
        recommendation.setMotivation(aiResponse.path("motivation").asText());
        recommendation.setMermaidDiagram(null); // Diagram is generated lazily
        recommendation.setUser(user);

        try {
            recommendation.setRoadmap(objectMapper.writeValueAsString(aiResponse.path("roadmap")));
        } catch (JsonProcessingException e) {
            recommendation.setRoadmap("[]");
        }

        recommendationRepository.save(recommendation);

        return mapToResponse(recommendation, aiResponse.path("roadmap"));
    }

    /**
     * Generates a Mermaid diagram for a recommendation if it doesn't exist.
     *
     * @param id The ID of the recommendation.
     * @return The Mermaid diagram string.
     */
    public String generateDiagram(java.util.UUID id) {
        Recommendation recommendation = recommendationRepository.findById(id)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Recommendation not found"));

        try {
            JsonNode roadmapNode = objectMapper.readTree(recommendation.getRoadmap());
            String diagram = openAIService.getDiagram(roadmapNode);

            recommendation.setMermaidDiagram(diagram);
            recommendationRepository.save(recommendation);

            return diagram;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse roadmap for diagram generation", e);
        }
    }

    /**
     * Retrieves the recommendation history for a user.
     *
     * @param userEmail The email of the user.
     * @return A list of recommendation responses.
     */
    public List<RecommendationResponse> getHistory(String userEmail) {
        List<Recommendation> recommendations = recommendationRepository.findByUserEmail(userEmail);
        return recommendations.stream().map(rec -> {
            try {
                JsonNode roadmapNode = objectMapper.readTree(rec.getRoadmap());
                return mapToResponse(rec, roadmapNode);
            } catch (JsonProcessingException e) {
                // Fallback for bad JSON
                return mapToResponse(rec, objectMapper.createObjectNode());
            }
        }).collect(Collectors.toList());
    }

    private RecommendationResponse mapToResponse(Recommendation entity, JsonNode roadmapNode) {
        RecommendationResponse response = new RecommendationResponse();
        response.setTitle(entity.getTitle());
        response.setFreeCourseTitle(entity.getFreeCourseTitle());
        response.setFreeCourseUrl(entity.getFreeCourseUrl());
        response.setPaidCourseTitle(entity.getPaidCourseTitle());
        response.setPaidCourseUrl(entity.getPaidCourseUrl());
        response.setMotivation(entity.getMotivation());
        response.setMermaidDiagram(entity.getMermaidDiagram());
        response.setId(entity.getId());
        response.setProgress(entity.getProgress());
        response.setCompletedStepIds(entity.getCompletedStepIds());

        response.setRoadmap(roadmapNode);

        return response;
    }

    /**
     * Updates the progress of a recommendation.
     *
     * @param id               The ID of the recommendation.
     * @param progress         The new progress percentage.
     * @param completedStepIds The list of completed step IDs.
     * @param userEmail        The email of the user (for authorization).
     */
    public void updateProgress(java.util.UUID id, Integer progress, List<String> completedStepIds, String userEmail) {
        Recommendation recommendation = recommendationRepository.findById(id)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Recommendation not found"));

        if (!recommendation.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Unauthorized");
        }

        recommendation.setProgress(progress);
        recommendation.setCompletedStepIds(completedStepIds);
        recommendationRepository.save(recommendation);
    }

    /**
     * Deletes a recommendation.
     *
     * @param id        The ID of the recommendation.
     * @param userEmail The email of the user (for authorization).
     */
    public void deleteRecommendation(java.util.UUID id, String userEmail) {
        Recommendation recommendation = recommendationRepository.findById(id)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Recommendation not found"));

        if (!recommendation.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Unauthorized");
        }

        recommendationRepository.delete(recommendation);
    }
}
