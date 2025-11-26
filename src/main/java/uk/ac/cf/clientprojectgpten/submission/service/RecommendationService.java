package uk.ac.cf.clientprojectgpten.submission.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.outcome.model.Complexity;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCaseCondition;
import uk.ac.cf.clientprojectgpten.submission.dto.RecommendationResultDTO;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionAnswer;
import uk.ac.cf.clientprojectgpten.submission.repository.SubmissionAnswerRepository;
import uk.ac.cf.clientprojectgpten.specialcase.repository.SpecialCaseRepository;
import uk.ac.cf.clientprojectgpten.outcome.repository.OutcomeRepository;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class RecommendationService {

    private final SubmissionAnswerRepository SubmissionAnswerRepository;
    private final SpecialCaseRepository SpecialCaseRepository;
    private final OutcomeRepository OutcomeRepository;

    public RecommendationResultDTO createRecommendation(Long outcomeId, Long submissionId) {

        List<SubmissionAnswer> answers = SubmissionAnswerRepository.findByQuestionnaireSubmissionIdOrderByAnswerOrderAsc(submissionId);

        Map<Long, Boolean> answerMap = new HashMap<>();

        for (SubmissionAnswer answer : answers) {
            Long key = answer.getQuestion().getId();
            Boolean value = answer.isAnswer();

            answerMap.put(key, value);
        }

        List<SpecialCase> specialCases = SpecialCaseRepository.findByOutcomeId(outcomeId);

        for (SpecialCase specialCase : specialCases) {

            boolean allConditionsMatch = true;

            for (SpecialCaseCondition condition : specialCase.getConditions()) {

                Long questionId = condition.getQuestion().getId();
                Boolean userAnswer = answerMap.get(questionId);

                if (userAnswer == null || userAnswer != condition.isExpectedAnswer()) {
                    allConditionsMatch = false;
                    break;
                }
            }

            if (allConditionsMatch) {

                if (allConditionsMatch) {

                    String title = specialCase.getUpdatedTitle();

                    Complexity base = specialCase.getOutcome().getComplexity();

                    Complexity effective;
                    if (specialCase.getComplexityOverride() != null) {
                        effective = specialCase.getComplexityOverride();
                    } else {
                        effective = base;
                    }

                    boolean complex = (effective == Complexity.COMPLEX);

                    return new RecommendationResultDTO(
                            submissionId,
                            specialCase.getOutcome().getId(),
                            complex,
                            title,
                            specialCase.getUpdatedExplanation(),
                            specialCase.getId()
                    );
                }
            }
        }
        Outcome outcome = OutcomeRepository.findById(outcomeId)
                .orElseThrow(() -> new IllegalArgumentException("Outcome not found: " + outcomeId));

        boolean complex = outcome.getComplexity() == Complexity.COMPLEX;

        return new RecommendationResultDTO(
                submissionId,
                outcome.getId(),
                complex,
                outcome.getTitle(),
                outcome.getDefaultExplanation(),
                null
        );
    }
}
