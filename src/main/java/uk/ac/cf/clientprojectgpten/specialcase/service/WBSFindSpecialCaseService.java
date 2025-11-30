package uk.ac.cf.clientprojectgpten.specialcase.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.outcome.repository.OutcomeRepository;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.QuestionRepository;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSSpecialCaseDTO;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;
import uk.ac.cf.clientprojectgpten.specialcase.repository.SpecialCaseRepository;

import java.util.*;

@Service
@AllArgsConstructor
public class WBSFindSpecialCaseService {

    private final SpecialCaseRepository specialCaseRepository;
    private final QuestionRepository questionRepository;
    private final OutcomeRepository outcomeRepository;

    public List<WBSSpecialCaseDTO> findOutcomesWithMultiplePaths() {

        List<WBSSpecialCaseDTO> result = new ArrayList<>();
        List<Question> startQuestions = questionRepository.findByIsStartTrue();
        Map<Long, Integer> outcomePathCounts = new HashMap<>();

        for (Question start : startQuestions) {
            Set<Long> currentPath = new HashSet<>();
            explorePaths(start, outcomePathCounts, currentPath);
        }

        for (Map.Entry<Long, Integer> entry : outcomePathCounts.entrySet()) {
            Long outcomeId = entry.getKey();
            Integer count = entry.getValue();

            if (count != null && count > 1) {
                Outcome outcome = outcomeRepository.findById(outcomeId)
                        .orElseThrow(() -> new IllegalStateException("Outcome not found: " + outcomeId));

                boolean specialCaseActive = specialCaseRepository.existsByOutcomeId(outcomeId);

                String lastUpdated = null;
                if (specialCaseActive) {
                    SpecialCase specialCase = specialCaseRepository.findFirstByOutcomeIdOrderByUpdatedAtDesc(outcomeId);
                    if (specialCase != null && specialCase.getUpdatedAt() != null) {
                        lastUpdated = specialCase.getUpdatedAt().toString();
                    }
                }

                WBSSpecialCaseDTO dto = new WBSSpecialCaseDTO();
                dto.setOutcomeId(outcomeId);
                dto.setCategory(outcome.getCategory().getName());
                dto.setSpecialCaseActive(specialCaseActive);
                dto.setLastUpdated(lastUpdated);

                result.add(dto);
            }
        }

        return result;
    }

    private void explorePaths(Question question, Map<Long, Integer> outcomePathCounts, Set<Long> currentPath) {

        if (question == null) {
            return;
        }

        Long questionId = question.getId();
        if (questionId != null) {
            if (currentPath.contains(questionId)) {
                return;
            }
            currentPath.add(questionId);
        }

        if (question.getYesNextQuestion() != null) {
            explorePaths(question.getYesNextQuestion(), outcomePathCounts, currentPath);
        } else if (question.getYesOutcome() != null) {
            Long outcomeId = question.getYesOutcome().getId();
            incrementCount(outcomePathCounts, outcomeId);
        }

        if (question.getNoNextQuestion() != null) {
            explorePaths(question.getNoNextQuestion(), outcomePathCounts, currentPath);
        } else if (question.getNoOutcome() != null) {
            Long outcomeId = question.getNoOutcome().getId();
            incrementCount(outcomePathCounts, outcomeId);
        }

        if (questionId != null) {
            currentPath.remove(questionId);
        }
    }

    private void incrementCount(Map<Long, Integer> map, Long outcomeId) {
        Integer current = map.get(outcomeId);
        if (current == null) {
            map.put(outcomeId, 1);
        } else {
            map.put(outcomeId, current + 1);
        }
    }
}
