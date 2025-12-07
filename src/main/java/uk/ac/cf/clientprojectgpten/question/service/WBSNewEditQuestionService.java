package uk.ac.cf.clientprojectgpten.question.service;

import lombok.AllArgsConstructor;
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
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class WBSNewEditQuestionService {

    private final WBSViewQuestionRepository wbsViewQuestionRepository;
    private final CategoryRepository categoryRepository;
    private final OutcomeRepository outcomeRepository;

    public Question createQuestion(Long categoryId, WBSNewEditQuestionDTO form) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        LocalDateTime now = LocalDateTime.now();

        Question newQuestion = new Question();
        newQuestion.setCategory(category);
        newQuestion.setText(form.getText());
        newQuestion.setInfo(form.getInfo());
        newQuestion.setCreatedAt(now);
        newQuestion.setUpdatedAt(now);

        applyBranch(
                form.getYesNextQuestionId(),
                form.getYesOutcomeComplexity(),
                form.getYesOutcomeExplanation(),
                category,
                now,
                true,
                newQuestion
        );

        applyBranch(
                form.getNoNextQuestionId(),
                form.getNoOutcomeComplexity(),
                form.getNoOutcomeExplanation(),
                category,
                now,
                false,
                newQuestion
        );

        return wbsViewQuestionRepository.save(newQuestion);
    }

    public WBSNewEditQuestionDTO buildEditForm(Long questionId) {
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

    public Question updateQuestion(Long categoryId, Long questionId, WBSNewEditQuestionDTO form) {

        Question question = wbsViewQuestionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        Category category = question.getCategory();
        LocalDateTime now = LocalDateTime.now();

        question.setText(form.getText());
        question.setInfo(form.getInfo());
        question.setUpdatedAt(now);

        applyBranchForUpdate(
                form.getYesNextQuestionId(),
                form.getYesOutcomeComplexity(),
                form.getYesOutcomeExplanation(),
                category,
                now,
                true,
                question
        );

        applyBranchForUpdate(
                form.getNoNextQuestionId(),
                form.getNoOutcomeComplexity(),
                form.getNoOutcomeExplanation(),
                category,
                now,
                false,
                question
        );

        return wbsViewQuestionRepository.save(question);
    }

    public Long deleteQuestion(Long questionId) {
        Question question = wbsViewQuestionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        Long categoryId = question.getCategory().getId();
        wbsViewQuestionRepository.delete(question);
        return categoryId;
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
            Question next = wbsViewQuestionRepository.findById(nextQuestionId)
                    .orElseThrow(() -> new RuntimeException("Next question not found"));
            if (isYes) {
                question.setYesNextQuestion(next);
            } else {
                question.setNoNextQuestion(next);
            }
        } else if (outcomeSet) {
            if (outcomeComplexity == null || outcomeExplanation == null || outcomeExplanation.isBlank()) {
                throw new IllegalArgumentException("Final outcome requires both complexity and explanation.");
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
            Question next = wbsViewQuestionRepository.findById(nextQuestionId)
                    .orElseThrow(() -> new RuntimeException("Next question not found"));

            if (isYes) {
                question.setYesNextQuestion(next);
                question.setYesOutcome(null);
            } else {
                question.setNoNextQuestion(next);
                question.setNoOutcome(null);
            }
        } else if (outcomeSet) {
            if (outcomeComplexity == null || outcomeExplanation == null || outcomeExplanation.isBlank()) {
                throw new IllegalArgumentException("Final outcome requires both complexity and explanation.");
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
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        return category.getName();
    }

    public List<Question> findAvailableQuestions(List<Question> allQuestions, Long questionId) {

        List<Question> availableQuestions = new ArrayList<>();
        for (Question question : allQuestions) {
            if (!question.getId().equals(questionId)) {
                availableQuestions.add(question);
            }
        }

        return availableQuestions;
    }
}
