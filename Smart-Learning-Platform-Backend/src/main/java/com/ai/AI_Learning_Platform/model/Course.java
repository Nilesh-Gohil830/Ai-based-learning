package com.ai.AI_Learning_Platform.model;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "courses")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String title;
    private String description;
    private String content;
    private String level;

    @JsonProperty("createdByAI")  // Ensures Jackson recognizes the field correctly
    private Boolean createdByAI;
}
