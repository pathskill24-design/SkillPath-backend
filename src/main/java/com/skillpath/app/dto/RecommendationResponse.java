package com.skillpath.app.dto;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class RecommendationResponse {
   private String title;
   private String freeCourseTitle;
   private String freeCourseUrl;
   private String paidCourseTitle;
   private String paidCourseUrl;
   private Object roadmap;
   private String motivation;
   private String mermaidDiagram;
   private UUID id;
   private Integer progress;
   private List<String> completedStepIds;
}
