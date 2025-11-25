package uk.ac.cf.clientprojectgpten.specialcase.model;

import uk.ac.cf.clientprojectgpten.question.model.Question;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "special_case_condition")
@Getter
@Setter
@NoArgsConstructor
public class SpecialCaseCondition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "special_case_id", nullable = false)
    private SpecialCase specialCase;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(nullable = false, name = "expected_answer")
    private boolean expectedAnswer;
}
