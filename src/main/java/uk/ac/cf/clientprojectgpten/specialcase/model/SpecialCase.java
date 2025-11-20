package uk.ac.cf.clientprojectgpten.specialcase.model;

import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "special_case")
@Getter
@Setter
@NoArgsConstructor
public class SpecialCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "outcome_id", nullable = false)
    private Outcome outcome;
    @Column(nullable = false, name = "explanation_text")
    private String explanationText;
    @Column(nullable = false, name = "created_at")
    private Instant createdAt = Instant.now();
    @Column(nullable = false, name = "updated_at")
    private Instant updatedAt = Instant.now();
}
