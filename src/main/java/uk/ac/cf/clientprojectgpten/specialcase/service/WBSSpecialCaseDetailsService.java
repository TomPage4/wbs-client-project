package uk.ac.cf.clientprojectgpten.specialcase.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.outcome.repository.OutcomeRepository;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.QuestionRepository;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSSpecialCaseDetailDTO;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSQuestionRouteViewDTO;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCaseCondition;
import uk.ac.cf.clientprojectgpten.specialcase.repository.SpecialCaseRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@AllArgsConstructor
public class WBSSpecialCaseDetailsService {

    private final QuestionRepository questionRepository;
    private final OutcomeRepository outcomeRepository;
    private final SpecialCaseRepository specialCaseRepository;

    public WBSSpecialCaseDetailDTO getSpecialCaseDetail(Long outcomeId) {

        Outcome outcome = outcomeRepository.findById(outcomeId)
                .orElseThrow(() -> new IllegalArgumentException("Outcome not found: " + outcomeId));

        Long categoryId = outcome.getCategory().getId();

        Question startQuestion = questionRepository.findFirstByCategoryIdAndIsStartTrue(categoryId);

        if (startQuestion == null) {
            throw new IllegalStateException("No start question found for category " + categoryId);
        }

        List<QuestionRoute> questionRoutes = new ArrayList<>();
        List<Question> currentQuestions = new ArrayList<>();
        List<Boolean> currentAnswers = new ArrayList<>();
        Set<Long> currentStack = new HashSet<>();

        collectRoutesToOutcome(startQuestion, outcome, currentQuestions, currentAnswers, questionRoutes, currentStack);

        Map<String, SpecialCase> signatureToSpecialCase = buildSignatureToSpecialCaseMap(outcomeId);

        List<WBSQuestionRouteViewDTO> routeViews = new ArrayList<>();

        int totalRoutes = questionRoutes.size();
        List<SpecialCase> specialCasesForOutcome = specialCaseRepository.findByOutcomeId(outcomeId);
        int specialCaseCount = specialCasesForOutcome.size();

        for (QuestionRoute route : questionRoutes) {
            WBSQuestionRouteViewDTO dto = new WBSQuestionRouteViewDTO();
            dto.setQuestions(buildDisplayQuestions(route));

            List<Long> questionIds = new ArrayList<>();
            List<Boolean> expectedAnswers = new ArrayList<>();

            for (int i = 0; i < route.questions.size(); i++) {
                Question question = route.questions.get(i);
                Boolean answer = route.answers.get(i);

                if (question != null) {
                    questionIds.add(question.getId());
                } else {
                    questionIds.add(null);
                }
                expectedAnswers.add(answer);
            }

            dto.setQuestionIds(questionIds);
            dto.setExpectedAnswers(expectedAnswers);

            String signature = buildRouteSignature(route);

            SpecialCase specialCase = signatureToSpecialCase.get(signature);
            if (specialCase != null) {
                dto.setHasSpecialCase(true);
                dto.setSpecialCaseId(specialCase.getId());
                dto.setAction("EDIT");
            } else {
                dto.setHasSpecialCase(false);
                dto.setSpecialCaseId(null);

                if (specialCaseCount < totalRoutes - 1) {
                    dto.setAction("CREATE");
                } else {
                    dto.setAction("NONE");
                }
            }

            routeViews.add(dto);
        }

        WBSSpecialCaseDetailDTO detail = new WBSSpecialCaseDetailDTO();
        detail.setOutcomeId(outcomeId);
        detail.setCategoryName(outcome.getCategory().getName());
        detail.setRoutes(routeViews);

        return detail;
    }

    private void collectRoutesToOutcome(Question question,
                                        Outcome targetOutcome,
                                        List<Question> currentQuestions,
                                        List<Boolean> currentAnswers,
                                        List<QuestionRoute> result,
                                        Set<Long> currentStack) {

        if (question == null) {
            return;
        }

        Long questionId = question.getId();
        if (questionId != null) {
            if (currentStack.contains(questionId)) {
                return;
            }
            currentStack.add(questionId);
        }

        if (question.getYesNextQuestion() != null) {
            currentQuestions.add(question);
            currentAnswers.add(Boolean.TRUE);

            collectRoutesToOutcome(question.getYesNextQuestion(),
                    targetOutcome, currentQuestions, currentAnswers, result, currentStack);

            currentQuestions.removeLast();
            currentAnswers.removeLast();
        } else if (question.getYesOutcome() != null) {
            if (question.getYesOutcome().getId().equals(targetOutcome.getId())) {
                currentQuestions.add(question);
                currentAnswers.add(Boolean.TRUE);
                result.add(new QuestionRoute(copyList(currentQuestions), copyBooleanList(currentAnswers)));
                currentQuestions.removeLast();
                currentAnswers.removeLast();
            }
        }

        if (question.getNoNextQuestion() != null) {
            currentQuestions.add(question);
            currentAnswers.add(Boolean.FALSE);

            collectRoutesToOutcome(question.getNoNextQuestion(),
                    targetOutcome, currentQuestions, currentAnswers, result, currentStack);

            currentQuestions.removeLast();
            currentAnswers.removeLast();
        } else if (question.getNoOutcome() != null) {
            if (question.getNoOutcome().getId().equals(targetOutcome.getId())) {
                currentQuestions.add(question);
                currentAnswers.add(Boolean.FALSE);
                result.add(new QuestionRoute(copyList(currentQuestions), copyBooleanList(currentAnswers)));
                currentQuestions.removeLast();
                currentAnswers.removeLast();
            }
        }

        if (questionId != null) {
            currentStack.remove(questionId);
        }
    }

    private List<Question> copyList(List<Question> source) {
        return new ArrayList<>(source);
    }

    private List<Boolean> copyBooleanList(List<Boolean> source) {
        return new ArrayList<>(source);
    }

    private Map<String, SpecialCase> buildSignatureToSpecialCaseMap(Long outcomeId) {
        Map<String, SpecialCase> map = new HashMap<>();

        List<SpecialCase> specialCases = specialCaseRepository.findByOutcomeId(outcomeId);

        for (SpecialCase specialCase : specialCases) {
            List<SpecialCaseCondition> conditions = specialCase.getConditions();

            String signature = buildSpecialCaseSignature(conditions);
            map.put(signature, specialCase);
        }

        return map;
    }

    private String buildSpecialCaseSignature(List<SpecialCaseCondition> conditions) {
        StringBuilder stringBuilder = new StringBuilder();
        for (SpecialCaseCondition condition : conditions) {
            Long questionId = condition.getQuestion().getId();
            boolean answerYes = condition.isExpectedAnswer();
            stringBuilder.append(questionId);
            stringBuilder.append(":");
            stringBuilder.append(answerYes ? "Y" : "N");
            stringBuilder.append("|");
        }
        return stringBuilder.toString();
    }

    private String buildRouteSignature(QuestionRoute route) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < route.questions.size(); i++) {
            Question question = route.questions.get(i);
            Boolean yes = route.answers.get(i);
            stringBuilder.append(question.getId());
            stringBuilder.append(":");
            stringBuilder.append(yes ? "Y" : "N");
            stringBuilder.append("|");
        }
        return stringBuilder.toString();
    }

    private List<String> buildDisplayQuestions(QuestionRoute route) {
        List<String> questions = new ArrayList<>();
        for (int i = 0; i < route.questions.size(); i++) {
            Question question = route.questions.get(i);
            Boolean yes = route.answers.get(i);
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("Q").append(i + 1).append(": ");
            stringBuilder.append(question.getText());
            stringBuilder.append(" > ");
            stringBuilder.append(yes ? "Yes" : "No");
            questions.add(stringBuilder.toString());
        }
        return questions;
    }

    private static class QuestionRoute {
        private final List<Question> questions;
        private final List<Boolean> answers;

        private QuestionRoute(List<Question> questions, List<Boolean> answers) {
            this.questions = questions;
            this.answers = answers;
        }
    }
}
