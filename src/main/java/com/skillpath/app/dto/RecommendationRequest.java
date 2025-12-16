package com.skillpath.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class RecommendationRequest {
    @NotBlank(message = "Goal is required")
    @Size(max = 100, message = "Goal must be less than 100 characters")
    private String goal;

    private String currentLevel;
    private String learningGoal;
    private String timeAvailability;
    private String hoursPerWeek;
    private List<String> learningStyle;
    private String practiceImportance;
    private String budget;
    private List<String> barriers;
    private String aiPersonality;

    @Size(max = 500, message = "Ideal result description must be less than 500 characters")
    private String idealResult;
}
