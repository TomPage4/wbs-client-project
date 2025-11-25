package uk.ac.cf.clientprojectgpten.submission.model;

import uk.ac.cf.clientprojectgpten.question.model.Question;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "submission_answer")
@Getter
@Setter
@NoArgsConstructor
public class SubmissionAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "submission_id", nullable = false)
    private QuestionnaireSubmission questionnaireSubmission;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(nullable = false)
    private boolean answer;

    @Column(nullable = false, name = "answer_order")
    private int answerOrder;
    
    @Column(nullable = false, name = "answer_time")
    private LocalDateTime answerTime;
}
