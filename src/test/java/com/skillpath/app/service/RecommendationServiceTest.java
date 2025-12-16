package com.skillpath.app.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillpath.app.ai.OpenAIService;
import com.skillpath.app.dto.RecommendationRequest;
import com.skillpath.app.dto.RecommendationResponse;
import com.skillpath.app.entity.Recommendation;
import com.skillpath.app.repository.RecommendationRepository;
import com.skillpath.app.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private OpenAIService openAIService;

    @Mock
    private RecommendationRepository recommendationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private RecommendationService recommendationService;

    @Test
    void generateRecommendation_Success() throws Exception {
        // Setup
        RecommendationRequest request = new RecommendationRequest();
        request.setGoal("Learn Java");
        String userEmail = "test@example.com";

        JsonNode mockAiResponse = new ObjectMapper().readTree("""
                {
                 "freeCourseTitle": "Free Java",
                 "freeCourseUrl": "http://free.com",
                 "paidCourseTitle": "Paid Java",
                 "paidCourseUrl": "http://paid.com",
                 "roadmap": ["Step 1"],
                 "motivation": "You can do it!"
                }
                """);

        com.skillpath.app.entity.User mockUser = new com.skillpath.app.entity.User();
        mockUser.setEmail(userEmail);

        when(openAIService.getRecommendation(any(RecommendationRequest.class))).thenReturn(mockAiResponse);
        when(userRepository.findByEmail(userEmail)).thenReturn(java.util.Optional.of(mockUser));
        when(objectMapper.writeValueAsString(any())).thenReturn("[\"Step 1\"]");
        when(recommendationRepository.save(any(Recommendation.class))).thenAnswer(i -> i.getArguments()[0]);

        // Execute
        RecommendationResponse response = recommendationService.generateRecommendation(request, userEmail);

        // Verify
        assertNotNull(response);
        assertEquals("Free Java", response.getFreeCourseTitle());
        verify(recommendationRepository).save(any(Recommendation.class));
    }
}
