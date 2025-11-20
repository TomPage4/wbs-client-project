package uk.ac.cf.clientprojectgpten.outcome.model;

import uk.ac.cf.clientprojectgpten.category.model.Category;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "outcome")
@Getter
@Setter
@NoArgsConstructor
public class Outcome {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private Category category;
    @Column(nullable = false)
    private String title;
    @Column(nullable = false, name = "default_explanation")
    private String defaultExplanation;
    @Column(nullable = false, name = "created_at")
    private Instant createdAt = Instant.now();
    @Column(nullable = false, name = "updated_at")
    private Instant updatedAt = Instant.now();
}
