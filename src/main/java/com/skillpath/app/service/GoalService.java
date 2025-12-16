package com.skillpath.app.service;

import com.skillpath.app.entity.Goal;
import com.skillpath.app.repository.GoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for managing learning goals.
 * Handles CRUD operations for goals.
 */
@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepository goalRepository;

    /**
     * Retrieves all goals.
     *
     * @return List of all goals.
     */
    public List<Goal> getAllGoals() {
        return goalRepository.findAll();
    }

    /**
     * Creates a new goal.
     *
     * @param goal The goal to create.
     * @return The created goal.
     */
    public Goal createGoal(Goal goal) {
        return goalRepository.save(goal);
    }

    /**
     * Updates an existing goal.
     *
     * @param id          The ID of the goal to update.
     * @param goalDetails The new goal details.
     * @return The updated goal.
     */
    public Goal updateGoal(java.util.UUID id, Goal goalDetails) {
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Goal not found"));

        goal.setName(goalDetails.getName());
        goal.setDescription(goalDetails.getDescription());
        goal.setCategory(goalDetails.getCategory());

        return goalRepository.save(goal);
    }

    /**
     * Deletes a goal.
     *
     * @param id The ID of the goal to delete.
     */
    public void deleteGoal(java.util.UUID id) {
        goalRepository.deleteById(id);
    }
}
