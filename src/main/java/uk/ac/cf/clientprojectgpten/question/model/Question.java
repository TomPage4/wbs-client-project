package uk.ac.cf.clientprojectgpten.question.model;

import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "question")
@Getter
@Setter
@NoArgsConstructor
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 500)
    private String text;

    @Column(length = 500)
    private String info;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "yes_next_question_id")
    private Question yesNextQuestion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "no_next_question_id")
    private Question noNextQuestion;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "yes_outcome_id")
    private Outcome yesOutcome;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "no_outcome_id")
    private Outcome noOutcome;

    @Column(nullable = false, name = "is_start")
    private boolean isStart = false;

    @Column(nullable = false, name = "created_at")
    private LocalDateTime createdAt;

    @Column(nullable = false, name = "updated_at")
    private LocalDateTime updatedAt;
}
