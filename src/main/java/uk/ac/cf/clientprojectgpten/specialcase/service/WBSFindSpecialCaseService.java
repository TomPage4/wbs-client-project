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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@AllArgsConstructor
public class WBSFindSpecialCaseService {

    private final SpecialCaseRepository specialCaseRepository;
    private final QuestionRepository questionRepository;
    private final OutcomeRepository outcomeRepository;

    public List<WBSSpecialCaseDTO> findOutcomesWithMultiplePaths(
        String sortBy,
        String direction,
        List<String> categories,
        List<String> specialCaseActiveFilter
    ) {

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

                String stringLastUpdated = null;
                if (specialCaseActive) {
                    SpecialCase specialCase = specialCaseRepository.findFirstByOutcomeIdOrderByUpdatedAtDesc(outcomeId);
                    if (specialCase != null && specialCase.getUpdatedAt() != null) {
                        LocalDateTime lastUpdated = specialCase.getUpdatedAt();
                        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                        stringLastUpdated = lastUpdated.format(dateFormatter);
                    }
                }

                WBSSpecialCaseDTO dto = new WBSSpecialCaseDTO();
                dto.setOutcomeId(outcomeId);
                dto.setCategory(outcome.getCategory().getName());
                dto.setSpecialCaseActive(specialCaseActive);
                dto.setLastUpdated(stringLastUpdated);

                result.add(dto);
            }
        }

        Set<String> categorySet;
        if (categories == null) {
            categorySet = Collections.emptySet();
        } else {
            categorySet = new HashSet<>(categories);
        }

        String activeFilter = null;
//        if (specialCaseActiveFilter != null && !specialCaseActiveFilter.isEmpty()) {
//            for (String specialCaseValue : specialCaseActiveFilter) {
//                if (specialCaseValue != null) {
//                    activeFilter = specialCaseValue.toLowerCase();
//                }
//            }
//        }

        if (specialCaseActiveFilter != null && !specialCaseActiveFilter.isEmpty()) {
            boolean hasTrue = false;
            boolean hasFalse = false;

            for (String value : specialCaseActiveFilter) {
                if (value == null) {
                    continue;
                }
                String normalised = value.toLowerCase();
                if ("true".equals(normalised)) {
                    hasTrue = true;
                } else if ("false".equals(normalised)) {
                    hasFalse = true;
                }
            }

            if (hasTrue && !hasFalse) {
                activeFilter = "true";
            } else if (!hasTrue && hasFalse) {
                activeFilter = "false";
            } else {
                activeFilter = null;
            }
        }

        Comparator<WBSSpecialCaseDTO> comparator;

        if ("category".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(
                    WBSSpecialCaseDTO::getCategory,
                    String.CASE_INSENSITIVE_ORDER
            );
        } else if ("lastUpdated".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(
                    WBSSpecialCaseDTO::getLastUpdated,
                    Comparator.nullsLast(String::compareTo)
            );
        } else {
            comparator = Comparator.comparing(WBSSpecialCaseDTO::getOutcomeId);
        }

        if ("desc".equalsIgnoreCase(direction)) {
            comparator = comparator.reversed();
        }

        List<WBSSpecialCaseDTO> filteredSortedOutcomes = new ArrayList<>();

        for (WBSSpecialCaseDTO dto : result) {

            if (!categorySet.isEmpty()) {
                String dtoCategory = dto.getCategory();
                if (dtoCategory == null || !categorySet.contains(dtoCategory)) {
                    continue;
                }
            }

            if (activeFilter != null) {
                boolean wantActive = Boolean.parseBoolean(activeFilter);
                Boolean dtoActive = dto.getSpecialCaseActive();

                if (dtoActive == null || dtoActive != wantActive) {
                    continue;
                }
            }

            filteredSortedOutcomes.add(dto);
        }

        filteredSortedOutcomes.sort(comparator);

        return filteredSortedOutcomes;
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

    public List<String> getAvailableSpecialCaseCategories(List<WBSSpecialCaseDTO> specialCases) {
        List<String> available = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        if (specialCases == null) {
            return available;
        }

        for (WBSSpecialCaseDTO dto : specialCases) {
            String cat = dto.getCategory();
            if (cat != null && !seen.contains(cat)) {
                seen.add(cat);
                available.add(cat);
            }
        }

        return available;
    }
}
