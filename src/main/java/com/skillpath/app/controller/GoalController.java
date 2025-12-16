package com.skillpath.app.controller;

import com.skillpath.app.entity.Goal;
import com.skillpath.app.service.GoalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller for managing predefined learning goals.
 * Provides endpoints for retrieving, creating, updating, and deleting goals.
 */
@RestController
@RequestMapping("/goals")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Goals", description = "Operations related to learning goals")
public class GoalController {

    private final GoalService goalService;

    /**
     * Retrieves all available learning goals.
     *
     * @return A list of all goals.
     */
    @GetMapping
    @Operation(summary = "Get all goals", description = "Returns a list of predefined learning goals.")
    public List<Goal> getGoals() {
        return goalService.getAllGoals();
    }

    /**
     * Creates a new learning goal.
     *
     * @param goal The goal to create.
     * @return The created goal.
     */
    @org.springframework.web.bind.annotation.PostMapping
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create Goal", description = "Creates a new learning goal (Admin only).", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @io.swagger.v3.oas.annotations.media.Content(mediaType = "application/json", examples = @io.swagger.v3.oas.annotations.media.ExampleObject(value = "{\"name\": \"Full Stack Web Development\", \"description\": \"Master frontend and backend technologies.\", \"category\": \"General\"}"))))
    public Goal createGoal(@org.springframework.web.bind.annotation.RequestBody Goal goal) {
        return goalService.createGoal(goal);
    }

    /**
     * Updates an existing learning goal.
     *
     * @param id   The ID of the goal to update.
     * @param goal The updated goal details.
     * @return The updated goal.
     */
    @org.springframework.web.bind.annotation.PutMapping("/{id}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update Goal", description = "Updates an existing learning goal (Admin only).", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @io.swagger.v3.oas.annotations.media.Content(mediaType = "application/json", examples = @io.swagger.v3.oas.annotations.media.ExampleObject(value = "{\"name\": \"Advanced Data Science\", \"description\": \"Deep dive into machine learning and AI.\", \"category\": \"Riwi\"}"))))
    public Goal updateGoal(@org.springframework.web.bind.annotation.PathVariable java.util.UUID id,
            @org.springframework.web.bind.annotation.RequestBody Goal goal) {
        return goalService.updateGoal(id, goal);
    }

    /**
     * Deletes a learning goal.
     *
     * @param id The ID of the goal to delete.
     */
    @org.springframework.web.bind.annotation.DeleteMapping("/{id}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete Goal", description = "Deletes a learning goal (Admin only).")
    public void deleteGoal(@org.springframework.web.bind.annotation.PathVariable java.util.UUID id) {
        goalService.deleteGoal(id);
    }
}
