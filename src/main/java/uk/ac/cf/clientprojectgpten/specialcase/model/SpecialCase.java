package uk.ac.cf.clientprojectgpten.specialcase.model;

import uk.ac.cf.clientprojectgpten.outcome.model.Complexity;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

    @Column(nullable = false, name = "updated_explanation", length = 4000)
    private String updatedExplanation;

//    @Column(nullable = false, name = "updated_title", length = 400)
//    private String updatedTitle;

    @Enumerated(EnumType.STRING)
    @Column(name = "complexity_override")
    private Complexity complexityOverride;

    @Column(nullable = false, name = "created_at")
    private LocalDateTime createdAt;

    @Column(nullable = false, name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "specialCase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SpecialCaseCondition> conditions = new ArrayList<>();
}
