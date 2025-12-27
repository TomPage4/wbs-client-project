package uk.ac.cf.clientprojectgpten.specialcase.service;

import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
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
@PreAuthorize("hasRole('WBS_ADMIN')")
public class WBSNewEditSpecialCaseService {

    private final SpecialCaseRepository specialCaseRepository;
    private final OutcomeRepository outcomeRepository;
    private final WBSSpecialCaseDetailsService wbsSpecialCaseDetailsService;
    private final QuestionRepository questionRepository;

    public WBSSpecialCaseDetailDTO getSpecialCaseDetail(Long outcomeId, int routeIndex) {
        if (outcomeId == null || outcomeId <= 0) {
            throw new IllegalArgumentException("Invalid outcome id");
        }
        if (routeIndex < 0) {
            throw new IllegalArgumentException("Invalid route index " + routeIndex);
        }

        WBSSpecialCaseDetailDTO detail = wbsSpecialCaseDetailsService.getSpecialCaseDetail(outcomeId);

        if (detail == null || detail.getRoutes() == null || routeIndex >= detail.getRoutes().size()) {
            throw new IllegalArgumentException("Invalid route index " + routeIndex);
        }

        return detail;
    }

    public SpecialCase findByIdValidated(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid special case id");
        }

        return specialCaseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Special case not found: " + id));
    }

    public Long deleteAndReturnOutcomeId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid special case id");
        }

        SpecialCase existing = specialCaseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Special case not found: " + id));

        Long outcomeId = existing.getOutcome().getId();

        specialCaseRepository.delete(existing);

        return outcomeId;
    }

    public SpecialCase saveSpecialCase(SpecialCase formSpecialCase, int routeIndex) {

        if (formSpecialCase == null || formSpecialCase.getOutcome() == null || formSpecialCase.getOutcome().getId() == null || formSpecialCase.getOutcome().getId() <= 0) {
            throw new IllegalArgumentException("Invalid outcome data for special case.");
        }

        if (formSpecialCase.getUpdatedExplanation() != null
                && formSpecialCase.getUpdatedExplanation().length() > 1000) {
            throw new IllegalArgumentException("Updated explanation too long.");
        }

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
        if (detail == null || detail.getRoutes() == null) {
            throw new IllegalStateException("No routes available for outcome " + outcomeId);
        }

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

            if (questionId == null || questionId <= 0) {
                throw new IllegalArgumentException("Invalid question id in route: " + questionId);
            }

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
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid special case id");
        }

        return specialCaseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Special case not found: " + id));
    }

    public SpecialCase updateSpecialCase(Long id, SpecialCase formSpecialCase) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid special case id");
        }
        if (formSpecialCase == null) {
            throw new IllegalArgumentException("Special case form must not be null");
        }
        if (formSpecialCase.getUpdatedExplanation() != null
                && formSpecialCase.getUpdatedExplanation().length() > 1000) {
            throw new IllegalArgumentException("Updated explanation too long.");
        }

        SpecialCase existing = specialCaseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Special case not found: " + id));

        existing.setUpdatedExplanation(formSpecialCase.getUpdatedExplanation());
        existing.setComplexityOverride(formSpecialCase.getComplexityOverride());
        existing.setUpdatedAt(LocalDateTime.now());

        return specialCaseRepository.save(existing);
    }
}
