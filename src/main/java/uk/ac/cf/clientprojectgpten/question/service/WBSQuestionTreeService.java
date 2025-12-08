package uk.ac.cf.clientprojectgpten.question.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.repository.CategoryRepository;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.outcome.repository.OutcomeRepository;
import uk.ac.cf.clientprojectgpten.question.dto.WBSQuestionTreeDTO;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.WBSQuestionTreeRepository;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;
import uk.ac.cf.clientprojectgpten.specialcase.repository.SpecialCaseRepository;

import java.util.*;

@Service
@AllArgsConstructor
public class WBSQuestionTreeService {

    CategoryRepository categoryRepository;
    WBSQuestionTreeRepository wbsQuestionTreeRepository;
    OutcomeRepository outcomeRepository;
    SpecialCaseRepository specialCaseRepository;

    public List<WBSQuestionTreeDTO> getQuestions(Long categoryId) {
        List<Question> allQuestions = wbsQuestionTreeRepository.findByCategoryId(categoryId);

        List<WBSQuestionTreeDTO> questionDTOs = new ArrayList<>();

        for (Question question : allQuestions) {

            Long yesQuestionId = null;
            Long noQuestionId = null;
            String yesOutcomeText = null;
            String noOutcomeText = null;
            Long yesOutcomeId = null;
            Long noOutcomeId = null;
            List<String> yesSpecialCaseTexts = new ArrayList<>();
            List<String> noSpecialCaseTexts = new ArrayList<>();

            if (question.getYesNextQuestion() != null) {
                yesQuestionId = question.getYesNextQuestion().getId();
            }

            if (question.getNoNextQuestion() != null) {
                noQuestionId = question.getNoNextQuestion().getId();
            }

            if (question.getYesOutcome() != null) {
                yesOutcomeId = question.getYesOutcome().getId();
                Outcome yesOutcome = outcomeRepository.findById(yesOutcomeId)
                        .orElseThrow(() -> new RuntimeException("No outcome found"));
                yesOutcomeText = yesOutcome.getDefaultExplanation();
                List<SpecialCase> specialCases = specialCaseRepository.findByOutcomeId(yesOutcomeId);
                for (SpecialCase specialCase : specialCases) {
                    yesSpecialCaseTexts.add(specialCase.getUpdatedExplanation());
                }
            }

            if (question.getNoOutcome() != null) {
                noOutcomeId = question.getNoOutcome().getId();
                Outcome noOutcome = outcomeRepository.findById(noOutcomeId)
                        .orElseThrow(() -> new RuntimeException("No outcome found"));
                noOutcomeText = noOutcome.getDefaultExplanation();
                List<SpecialCase> specialCases = specialCaseRepository.findByOutcomeId(noOutcomeId);
                for (SpecialCase specialCase : specialCases) {
                    noSpecialCaseTexts.add(specialCase.getUpdatedExplanation());
                }
            }

                WBSQuestionTreeDTO wbsQuestionTreeDTO = new WBSQuestionTreeDTO(
                        question.getId(),
                        question.getText(),
                        yesQuestionId,
                        noQuestionId,
                        yesOutcomeText,
                        noOutcomeText,
                        yesOutcomeId,
                        noOutcomeId,
                        yesSpecialCaseTexts,
                        noSpecialCaseTexts
                    );

            questionDTOs.add(wbsQuestionTreeDTO);
        }
        return questionDTOs;
    }

    public String findCategoryNameById(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        return category.getName();
    }

    public String buildMermaidString(Long categoryId, List<WBSQuestionTreeDTO> questions) {
        StringBuilder stringBuilder = new StringBuilder();

        int specialCaseCounter = 1;
        Map<Long, List<String>> yesSpecialIdsByQuestion = new HashMap<>();
        Map<Long, List<String>> noSpecialIdsByQuestion = new HashMap<>();

        stringBuilder.append("flowchart TD\n");

        for (WBSQuestionTreeDTO question : questions) {
            stringBuilder.append("Q").append(question.getQuestionId());
            stringBuilder.append("{\"");
            stringBuilder.append(question.getQuestionText());
            stringBuilder.append("\"}");
            stringBuilder.append("\n");

            stringBuilder
                    .append("click Q")
                    .append(question.getQuestionId())
                    .append(" \"/wbs/")
                    .append(categoryId)
                    .append("/questions/")
                    .append(question.getQuestionId())
                    .append("/edit\" ")
                    .append("\"Edit question ")
                    .append(question.getQuestionId())
                    .append("\"")
                    .append("\n");
        }

        for (WBSQuestionTreeDTO question : questions) {
            if (question.getYesOutcomeId() != null) {
                stringBuilder.append("O").append(question.getYesOutcomeId());
                stringBuilder.append("([\"");
                stringBuilder.append(question.getYesOutcomeText());
                stringBuilder.append("\"])");
                stringBuilder.append("\n");

                stringBuilder
                        .append("click O")
                        .append(question.getYesOutcomeId())
                        .append(" \"/wbs/")
                        .append(categoryId)
                        .append("/questions/")
                        .append(question.getQuestionId())
                        .append("/edit\" ")
                        .append("\"Go to parent question ")
                        .append(question.getQuestionId())
                        .append("\"")
                        .append("\n");
            }
        }

        for (WBSQuestionTreeDTO question : questions) {
            if (question.getNoOutcomeId() != null) {
                stringBuilder.append("O").append(question.getNoOutcomeId());
                stringBuilder.append("([\"");
                stringBuilder.append(question.getNoOutcomeText());
                stringBuilder.append("\"])");
                stringBuilder.append("\n");

                stringBuilder
                        .append("click O")
                        .append(question.getNoOutcomeId())
                        .append(" \"/wbs/")
                        .append(categoryId)
                        .append("/questions/")
                        .append(question.getQuestionId())
                        .append("/edit\" ")
                        .append("\"Go to parent question ")
                        .append(question.getQuestionId())
                        .append("\"")
                        .append("\n");
            }
        }

        for (WBSQuestionTreeDTO question : questions) {
            if (!question.getYesSpecialCaseText().isEmpty()) {
                List<String> idsForQuestion = yesSpecialIdsByQuestion
                        .computeIfAbsent(question.getQuestionId(), q -> new ArrayList<>());

                for (String specialCase : question.getYesSpecialCaseText()) {
                    String specialId = "S" + specialCaseCounter++;
                    idsForQuestion.add(specialId);

                    stringBuilder.append(specialId);
                    stringBuilder.append("([\"");
                    stringBuilder.append(specialCase);
                    stringBuilder.append("\"])");
                    stringBuilder.append("\n");

                    if (question.getYesOutcomeId() != null) {
                        stringBuilder
                                .append("click ")
                                .append(specialId)
                                .append(" \"/wbs/special-cases/")
                                .append(question.getYesOutcomeId())
                                .append("\" ")
                                .append("\"View special cases for outcome ")
                                .append(question.getYesOutcomeId())
                                .append("\"")
                                .append("\n");
                    }
                }
            }
        }

        for (WBSQuestionTreeDTO question : questions) {
            if (!question.getNoSpecialCaseText().isEmpty()) {
                List<String> idsForQuestion = noSpecialIdsByQuestion
                        .computeIfAbsent(question.getQuestionId(), q -> new ArrayList<>());

                for (String specialCase : question.getNoSpecialCaseText()) {
                    String specialId = "S" + specialCaseCounter++;
                    idsForQuestion.add(specialId);

                    stringBuilder.append(specialId);
                    stringBuilder.append("([\"");
                    stringBuilder.append(specialCase);
                    stringBuilder.append("\"])");
                    stringBuilder.append("\n");

                    if (question.getNoOutcomeId() != null) {
                        stringBuilder
                                .append("click ")
                                .append(specialId)
                                .append(" \"/wbs/special-cases/")
                                .append(question.getNoOutcomeId())
                                .append("\" ")
                                .append("\"View special cases for outcome ")
                                .append(question.getNoOutcomeId())
                                .append("\"")
                                .append("\n");
                    }
                }
            }
        }

        for (WBSQuestionTreeDTO question : questions) {
            if (question.getYesNextQuestionId() != null) {
                stringBuilder.append("Q").append(question.getQuestionId());
                stringBuilder.append(" -->|Yes| ");
                stringBuilder.append("Q").append(question.getYesNextQuestionId());
                stringBuilder.append("\n");
            }
            if (question.getNoNextQuestionId() != null) {
                stringBuilder.append("Q").append(question.getQuestionId());
                stringBuilder.append(" -->|No| ");
                stringBuilder.append("Q").append(question.getNoNextQuestionId());
                stringBuilder.append("\n");
            }
            if (question.getYesOutcomeId() != null) {
                stringBuilder.append("Q").append(question.getQuestionId());
                stringBuilder.append(" -->|Yes| ");
                stringBuilder.append("O").append(question.getYesOutcomeId());
                stringBuilder.append("\n");
            }
            if (question.getNoOutcomeId() != null) {
                stringBuilder.append("Q").append(question.getQuestionId());
                stringBuilder.append(" -->|No| ");
                stringBuilder.append("O").append(question.getNoOutcomeId());
                stringBuilder.append("\n");
            }

            List<String> yesIds = yesSpecialIdsByQuestion.get(question.getQuestionId());
            if (yesIds != null && !yesIds.isEmpty()) {
                for (String id : yesIds) {
                    stringBuilder.append("Q").append(question.getQuestionId());
                    stringBuilder.append(" -->|\"Yes (Special Case)\"| ");
                    stringBuilder.append(id);
                    stringBuilder.append("\n");
                }
            }

            List<String> noIds = noSpecialIdsByQuestion.get(question.getQuestionId());
            if (noIds != null && !noIds.isEmpty()) {
                for (String id : noIds) {
                    stringBuilder.append("Q").append(question.getQuestionId());
                    stringBuilder.append(" -->|\"No (Special Case)\"| ");
                    stringBuilder.append(id);
                    stringBuilder.append("\n");
                }
            }
        }
        return stringBuilder.toString();
    }
}
