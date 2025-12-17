package uk.ac.cf.clientprojectgpten.question.service;

import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.repository.CategoryRepository;
import uk.ac.cf.clientprojectgpten.outcome.model.Complexity;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.outcome.repository.OutcomeRepository;
import uk.ac.cf.clientprojectgpten.question.dto.WBSNewEditQuestionDTO;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.WBSViewQuestionRepository;

import java.time.LocalDateTime;
import java.util.*;

@Service
@AllArgsConstructor
@PreAuthorize("hasRole('WBS_ADMIN')")
public class WBSNewEditQuestionService {

    private final WBSViewQuestionRepository wbsViewQuestionRepository;
    private final CategoryRepository categoryRepository;
    private final OutcomeRepository outcomeRepository;

    public void createQuestion(Long categoryId, WBSNewEditQuestionDTO form) {

        if (categoryId == null || categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID");
        }
        validateQuestionForm(form);

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        LocalDateTime now = LocalDateTime.now();

        Question newQuestion = new Question();
        newQuestion.setCategory(category);
        newQuestion.setText(form.getText().trim());
        newQuestion.setInfo(form.getInfo() != null ? form.getInfo().trim() : null);
        newQuestion.setCreatedAt(now);
        newQuestion.setUpdatedAt(now);

        applyBranch(
                form.getYesNextQuestionId(),
                form.getYesOutcomeComplexity(),
                safeTrim(form.getYesOutcomeExplanation()),
                category,
                now,
                true,
                newQuestion
        );

        applyBranch(
                form.getNoNextQuestionId(),
                form.getNoOutcomeComplexity(),
                safeTrim(form.getNoOutcomeExplanation()),
                category,
                now,
                false,
                newQuestion
        );

        wbsViewQuestionRepository.save(newQuestion);
    }

    public WBSNewEditQuestionDTO buildEditForm(Long questionId) {

        if (questionId == null || questionId <= 0) {
            throw new IllegalArgumentException("Invalid question ID");
        }

        Question question = wbsViewQuestionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        WBSNewEditQuestionDTO dto = new WBSNewEditQuestionDTO();
        dto.setText(question.getText());
        dto.setInfo(question.getInfo());

        if (question.getYesNextQuestion() != null) {
            dto.setYesNextQuestionId(question.getYesNextQuestion().getId());
        } else if (question.getYesOutcome() != null) {
            Outcome yesOutcome = question.getYesOutcome();
            dto.setYesOutcomeComplexity(yesOutcome.getComplexity());
            dto.setYesOutcomeExplanation(yesOutcome.getDefaultExplanation());
        }

        if (question.getNoNextQuestion() != null) {
            dto.setNoNextQuestionId(question.getNoNextQuestion().getId());
        } else if (question.getNoOutcome() != null) {
            Outcome noOutcome = question.getNoOutcome();
            dto.setNoOutcomeComplexity(noOutcome.getComplexity());
            dto.setNoOutcomeExplanation(noOutcome.getDefaultExplanation());
        }

        return dto;
    }

    public void updateQuestion(Long categoryId, Long questionId, WBSNewEditQuestionDTO form) {

        if (categoryId == null || categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID");
        }
        if (questionId == null || questionId <= 0) {
            throw new IllegalArgumentException("Invalid question ID");
        }
        validateQuestionForm(form);

        Question question = wbsViewQuestionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        if (!question.getCategory().getId().equals(categoryId)) {
            throw new IllegalArgumentException("Question does not belong to the given category");
        }

        Category category = question.getCategory();
        LocalDateTime now = LocalDateTime.now();

        question.setText(form.getText().trim());
        question.setInfo(form.getInfo() != null ? form.getInfo().trim() : null);
        question.setUpdatedAt(now);

        applyBranchForUpdate(
                form.getYesNextQuestionId(),
                form.getYesOutcomeComplexity(),
                safeTrim(form.getYesOutcomeExplanation()),
                category,
                now,
                true,
                question
        );

        applyBranchForUpdate(
                form.getNoNextQuestionId(),
                form.getNoOutcomeComplexity(),
                safeTrim(form.getNoOutcomeExplanation()),
                category,
                now,
                false,
                question
        );

        wbsViewQuestionRepository.save(question);
    }

    public void deleteQuestion(Long questionId) {

        if (questionId == null || questionId <= 0) {
            throw new IllegalArgumentException("Invalid question ID");
        }

        Question question = wbsViewQuestionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        wbsViewQuestionRepository.delete(question);
    }

    private void applyBranch(
            Long nextQuestionId,
            Complexity outcomeComplexity,
            String outcomeExplanation,
            Category category,
            LocalDateTime now,
            boolean isYes,
            Question question
    ) {
        boolean nextSet = nextQuestionId != null;
        boolean outcomeSet = outcomeComplexity != null || (outcomeExplanation != null && !outcomeExplanation.isBlank());

        if (nextSet && outcomeSet) {
            throw new IllegalArgumentException("Choose either a next question or a final outcome.");
        }

        if (nextSet) {
            if (nextQuestionId <= 0) {
                throw new IllegalArgumentException("Invalid next question ID");
            }
            Question nextQuestion = wbsViewQuestionRepository.findById(nextQuestionId)
                    .orElseThrow(() -> new RuntimeException("Next question not found"));

            if (isYes) {
                question.setYesNextQuestion(nextQuestion);
            } else {
                question.setNoNextQuestion(nextQuestion);
            }
        } else if (outcomeSet) {
            if (outcomeComplexity == null || outcomeExplanation == null || outcomeExplanation.isBlank()) {
                throw new IllegalArgumentException("Final outcome requires both complexity and explanation.");
            }
            if (outcomeExplanation.length() > 500) {
                throw new IllegalArgumentException("Outcome explanation too long");
            }

            Outcome outcome = new Outcome();
            outcome.setCategory(category);
            outcome.setComplexity(outcomeComplexity);
            outcome.setDefaultExplanation(outcomeExplanation);
            outcome.setCreatedAt(now);
            outcome.setUpdatedAt(now);

            outcomeRepository.save(outcome);

            if (isYes) {
                question.setYesOutcome(outcome);
            } else {
                question.setNoOutcome(outcome);
            }
        }
    }

    private void applyBranchForUpdate(
            Long nextQuestionId,
            Complexity outcomeComplexity,
            String outcomeExplanation,
            Category category,
            LocalDateTime now,
            boolean isYes,
            Question question
    ) {
        boolean nextSet = nextQuestionId != null;
        boolean outcomeSet = outcomeComplexity != null || (outcomeExplanation != null && !outcomeExplanation.isBlank());

        if (nextSet && outcomeSet) {
            throw new IllegalArgumentException("Choose either a next question OR a final outcome");
        }

        if (nextSet) {
            if (nextQuestionId <= 0) {
                throw new IllegalArgumentException("Invalid next question ID");
            }

            if (question.getId() != null && question.getId().equals(nextQuestionId)) {
                throw new IllegalArgumentException("That next question would create a loop.");
            }

            Question nextQuestion = wbsViewQuestionRepository.findById(nextQuestionId)
                    .orElseThrow(() -> new RuntimeException("Next question not found"));

            List<Question> allQuestions = wbsViewQuestionRepository.findAll();
            if (question.getId() != null && wouldCreateLoop(question.getId(), nextQuestionId, allQuestions)) {
                throw new IllegalArgumentException("That next question would create a loop.");
            }

            if (isYes) {
                question.setYesNextQuestion(nextQuestion);
                question.setYesOutcome(null);
            } else {
                question.setNoNextQuestion(nextQuestion);
                question.setNoOutcome(null);
            }
        } else if (outcomeSet) {
            if (outcomeComplexity == null || outcomeExplanation == null || outcomeExplanation.isBlank()) {
                throw new IllegalArgumentException("Final outcome requires both complexity and explanation.");
            }
            if (outcomeExplanation.length() > 500) {
                throw new IllegalArgumentException("Outcome explanation too long");
            }

            Outcome outcome;
            if (isYes) {
                outcome = question.getYesOutcome();
            } else {
                outcome = question.getNoOutcome();
            }

            if (outcome == null) {
                outcome = new Outcome();
                outcome.setCategory(category);
                outcome.setCreatedAt(now);
            }

            outcome.setComplexity(outcomeComplexity);
            outcome.setDefaultExplanation(outcomeExplanation);
            outcome.setUpdatedAt(now);

            outcomeRepository.save(outcome);

            if (isYes) {
                question.setYesNextQuestion(null);
                question.setYesOutcome(outcome);
            } else {
                question.setNoNextQuestion(null);
                question.setNoOutcome(outcome);
            }
        } else {
            if (isYes) {
                question.setYesNextQuestion(null);
                question.setYesOutcome(null);
            } else {
                question.setNoNextQuestion(null);
                question.setNoOutcome(null);
            }
        }
    }

    public String getCategoryName(Long categoryId) {
        if (categoryId == null || categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID");
        }

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        return category.getName();
    }

    public List<Question> findAvailableQuestions(List<Question> allQuestions, Long questionId) {

        List<Question> availableQuestions = new ArrayList<>();
        if (allQuestions == null) {
            return availableQuestions;
        }

        if (questionId == null) {
            for (Question question : allQuestions) {
                if (question != null && question.getId() != null) {
                    availableQuestions.add(question);
                }
            }
            return availableQuestions;
        }

        Map<Long, List<Long>> reverseGraph = new HashMap<>();
        for (Question question : allQuestions) {
            if (question == null || question.getId() == null) {
                continue;
            }
            addReverseEdge(reverseGraph, question.getId(), question.getYesNextQuestion());
            addReverseEdge(reverseGraph, question.getId(), question.getNoNextQuestion());
        }

        Set<Long> forbiddenQuestionIds = collectAncestors(questionId, reverseGraph);

        for (Question question : allQuestions) {
            if (question == null || question.getId() == null) {
                continue;
            }
            if (!forbiddenQuestionIds.contains(question.getId())) {
                availableQuestions.add(question);
            }
        }

        return availableQuestions;
    }

    private void addReverseEdge(Map<Long, List<Long>> reverseGraph, Long fromQuestionId, Question toQuestion) {
        if (toQuestion == null || toQuestion.getId() == null) {
            return;
        }
        reverseGraph.computeIfAbsent(toQuestion.getId(), key -> new ArrayList<>()).add(fromQuestionId);
    }

    private Set<Long> collectAncestors(Long targetQuestionId, Map<Long, List<Long>> reverseGraph) {
        Set<Long> visitedQuestionIds = new HashSet<>();
        Deque<Long> stack = new ArrayDeque<>();
        stack.push(targetQuestionId);

        while (!stack.isEmpty()) {
            Long currentQuestionId = stack.pop();
            if (!visitedQuestionIds.add(currentQuestionId)) {
                continue;
            }

            List<Long> parentQuestionIds = reverseGraph.getOrDefault(currentQuestionId, Collections.emptyList());
            for (Long parentQuestionId : parentQuestionIds) {
                if (!visitedQuestionIds.contains(parentQuestionId)) {
                    stack.push(parentQuestionId);
                }
            }
        }

        return visitedQuestionIds;
    }

    private boolean wouldCreateLoop(Long fromQuestionId, Long candidateNextQuestionId, List<Question> allQuestions) {
        if (fromQuestionId == null || candidateNextQuestionId == null) {
            return false;
        }
        if (fromQuestionId.equals(candidateNextQuestionId)) {
            return true;
        }

        Map<Long, List<Long>> adjacencyGraph = buildAdjacencyGraph(allQuestions);
        return canReach(candidateNextQuestionId, fromQuestionId, adjacencyGraph);
    }

    private Map<Long, List<Long>> buildAdjacencyGraph(List<Question> allQuestions) {
        Map<Long, List<Long>> adjacencyGraph = new HashMap<>();
        if (allQuestions == null) {
            return adjacencyGraph;
        }

        for (Question question : allQuestions) {
            if (question == null || question.getId() == null) {
                continue;
            }

            List<Long> nextQuestionIds = adjacencyGraph.computeIfAbsent(question.getId(), key -> new ArrayList<>());

            if (question.getYesNextQuestion() != null && question.getYesNextQuestion().getId() != null) {
                nextQuestionIds.add(question.getYesNextQuestion().getId());
            }
            if (question.getNoNextQuestion() != null && question.getNoNextQuestion().getId() != null) {
                nextQuestionIds.add(question.getNoNextQuestion().getId());
            }
        }

        return adjacencyGraph;
    }

    private boolean canReach(Long startQuestionId, Long targetQuestionId, Map<Long, List<Long>> adjacencyGraph) {
        if (startQuestionId == null || targetQuestionId == null) {
            return false;
        }

        Set<Long> visitedQuestionIds = new HashSet<>();
        Deque<Long> stack = new ArrayDeque<>();
        stack.push(startQuestionId);

        while (!stack.isEmpty()) {
            Long currentQuestionId = stack.pop();
            if (!visitedQuestionIds.add(currentQuestionId)) {
                continue;
            }
            if (currentQuestionId.equals(targetQuestionId)) {
                return true;
            }

            List<Long> nextQuestionIds = adjacencyGraph.getOrDefault(currentQuestionId, Collections.emptyList());
            for (Long nextQuestionId : nextQuestionIds) {
                if (nextQuestionId != null && !visitedQuestionIds.contains(nextQuestionId)) {
                    stack.push(nextQuestionId);
                }
            }
        }

        return false;
    }

    private void validateQuestionForm(WBSNewEditQuestionDTO form) {
        if (form == null) {
            throw new IllegalArgumentException("Question form must not be null");
        }
        if (form.getText() == null || form.getText().trim().isBlank()) {
            throw new IllegalArgumentException("Question text is required");
        }
        if (form.getText().length() > 500) {
            throw new IllegalArgumentException("Question text too long");
        }
        if (form.getInfo() != null && form.getInfo().length() > 500) {
            throw new IllegalArgumentException("Question info too long");
        }
    }

    private String safeTrim(String value) {
        return value != null ? value.trim() : null;
    }
}
