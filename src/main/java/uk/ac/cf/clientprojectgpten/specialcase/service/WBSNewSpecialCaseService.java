package uk.ac.cf.clientprojectgpten.specialcase.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.outcome.repository.OutcomeRepository;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.QuestionRepository;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSQuestionRouteViewDTO;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSSpecialCaseDetailDTO;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCaseCondition;
import uk.ac.cf.clientprojectgpten.specialcase.repository.SpecialCaseRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class WBSNewSpecialCaseService {

    private final SpecialCaseRepository specialCaseRepository;
    private final OutcomeRepository outcomeRepository;
    private final WBSSpecialCaseDetailsService wbsSpecialCaseDetailsService;
    private final QuestionRepository questionRepository;

    public SpecialCase saveSpecialCase(SpecialCase formSpecialCase, int routeIndex) {

        Long outcomeId = formSpecialCase.getOutcome().getId();
        Outcome outcome = outcomeRepository.findById(outcomeId)
                .orElseThrow(() -> new IllegalArgumentException("Outcome not found: " + outcomeId));

        SpecialCase newSpecialCase = new SpecialCase();
        newSpecialCase.setOutcome(outcome);
        newSpecialCase.setUpdatedExplanation(formSpecialCase.getUpdatedExplanation());
        newSpecialCase.setComplexityOverride(formSpecialCase.getComplexityOverride());

        LocalDateTime now = LocalDateTime.now();
        newSpecialCase.setCreatedAt(now);
        newSpecialCase.setUpdatedAt(now);

        WBSSpecialCaseDetailDTO detail = wbsSpecialCaseDetailsService.getSpecialCaseDetail(outcomeId);

        if (routeIndex < 0 || routeIndex >= detail.getRoutes().size()) {
            throw new IllegalArgumentException("Invalid route index " + routeIndex);
        }

        WBSQuestionRouteViewDTO selectedRoute = detail.getRoutes().get(routeIndex);

        List<Long> questionIds = selectedRoute.getQuestionIds();
        List<Boolean> expectedAnswers = selectedRoute.getExpectedAnswers();

        if (questionIds == null || expectedAnswers == null || questionIds.size() != expectedAnswers.size()) {
            throw new IllegalStateException("Route questions/answers are not properly initialised");
        }

        List<SpecialCaseCondition> conditions = new ArrayList<>();

        for (int i = 0; i < questionIds.size(); i++) {
            Long questionId = questionIds.get(i);
            Boolean expected = expectedAnswers.get(i);

            Question question = questionRepository.findById(questionId)
                    .orElseThrow(() -> new IllegalArgumentException("Question not found: " + questionId));

            SpecialCaseCondition condition = new SpecialCaseCondition();
            condition.setSpecialCase(newSpecialCase);
            condition.setQuestion(question);
            condition.setExpectedAnswer(expected != null && expected.booleanValue());

            conditions.add(condition);
        }

        newSpecialCase.setConditions(conditions);

        return specialCaseRepository.save(newSpecialCase);
    }

    public SpecialCase findById(Long id) {
        return specialCaseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Special case not found: " + id));
    }

    public SpecialCase updateSpecialCase(Long id, SpecialCase formSpecialCase) {
        SpecialCase existing = specialCaseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Special case not found: " + id));

        existing.setUpdatedExplanation(formSpecialCase.getUpdatedExplanation());
        existing.setComplexityOverride(formSpecialCase.getComplexityOverride());
        existing.setUpdatedAt(LocalDateTime.now());

        return specialCaseRepository.save(existing);
    }

    public Long deleteAndReturnOutcomeId(Long id) {
        SpecialCase existing = specialCaseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Special case not found: " + id));

        Long outcomeId = existing.getOutcome().getId();

        // Because of cascade = ALL + orphanRemoval = true on conditions,
        // this will also delete all related SpecialCaseCondition rows.
        specialCaseRepository.delete(existing);

        return outcomeId;
    }
}