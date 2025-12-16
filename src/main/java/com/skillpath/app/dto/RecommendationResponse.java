package com.skillpath.app.dto;

import lombok.Data;
import java.util.List;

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
   private java.util.UUID id;
   private Integer progress;
   private List<String> completedStepIds;
}
