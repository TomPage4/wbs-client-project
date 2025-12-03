package uk.ac.cf.clientprojectgpten.submission.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.repository.CategoryRepository;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.YesNoQuestionRepository;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionAnswer;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;
import uk.ac.cf.clientprojectgpten.submission.repository.YesNoAnswerRepository;
import uk.ac.cf.clientprojectgpten.submission.repository.YesNoSubmissionRepository;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;

import java.time.LocalDateTime;

// core logic for running the yes/no questionnaire flow
@Service
@RequiredArgsConstructor
public class QuestionnaireService {

    private final CategoryRepository categoryRepository;
    private final YesNoQuestionRepository questionRepository;
    private final YesNoSubmissionRepository submissionRepository;
    private final YesNoAnswerRepository answerRepository;

    // delete not complete qeustionnaire form user landing
    @Transactional
    public void deleteSubmission(Long submissionId) {
        submissionRepository.deleteById(submissionId);
    }

    @Transactional
    public QuestionnaireSubmission startNewSubmission(Long categoryId,
                                                      UserAccount user,
                                                      Hospital hospital,
                                                      boolean isEducation) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + categoryId));

        QuestionnaireSubmission submission = new QuestionnaireSubmission();
        submission.setCategory(category);
        submission.setUser(user);
        submission.setHospital(hospital);
        submission.setSubmissionStatus(SubmissionStatus.IN_PROGRESS);


        submission.setEducation(isEducation);

        // This fixes the "Column 'created_at' cannot be null" error
        submission.setCreatedAt(LocalDateTime.now());
        submission.setStartedAt(LocalDateTime.now());
        submission.setUpdatedAt(LocalDateTime.now());

        return submissionRepository.save(submission);
    }


    // getting the start question for a category
    public Question getStartQuestion(Category category) {
        return questionRepository.findByCategoryAndIsStartTrue(category)
                .orElseThrow(() -> new IllegalStateException(
                        "No start question defined for category " + category.getId()));
    }

    // load a submission I’m working on
    public QuestionnaireSubmission getSubmission(Long submissionId) {
        return submissionRepository.findById(submissionId)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found: " + submissionId));
    }

    // load a specific question
    public Question getQuestion(Long questionId) {
        return questionRepository.findById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found: " + questionId));
    }

    // recording an answer and deciding the next question or final outcome
    @Transactional
    public Question recordAnswerAndGetNext(QuestionnaireSubmission submission,
                                           Question currentQuestion,
                                           boolean answerValue) {

        int nextOrder = submission.getAnswers().size() + 1;

        SubmissionAnswer answer = new SubmissionAnswer();
        answer.setQuestionnaireSubmission(submission);
        answer.setQuestion(currentQuestion);
        answer.setAnswer(answerValue);
        answer.setAnswerOrder(nextOrder);
        answer.setAnswerTime(LocalDateTime.now());

        answerRepository.save(answer);
        submission.getAnswers().add(answer);
        submission.setUpdatedAt(LocalDateTime.now());

        Question nextQuestion = null;
        Outcome outcome = null;

        // branching based on yes/no selected
        if (answerValue) {
            nextQuestion = currentQuestion.getYesNextQuestion();
            if (nextQuestion == null) {
                outcome = currentQuestion.getYesOutcome();
            }
        } else {
            nextQuestion = currentQuestion.getNoNextQuestion();
            if (nextQuestion == null) {
                outcome = currentQuestion.getNoOutcome();
            }
        }

        // reached a final outcome
        if (outcome != null) {
            submission.setFinalOutcome(outcome);
            submission.setSubmissionStatus(SubmissionStatus.COMPLETED);
            submission.setCompletedAt(LocalDateTime.now());
            submissionRepository.save(submission);
            return null;
        }

        return nextQuestion;
    }
    // remove the last answer from the submission and database
    @Transactional
    public void deleteAnswer(SubmissionAnswer answer) {

        answerRepository.delete(answer);
    }

    @Transactional
    public Question restartSubmission(QuestionnaireSubmission submission) {

        // delete all answers from DB
        answerRepository.deleteAll(submission.getAnswers());

        // clear answers
        submission.getAnswers().clear();

        // reset submission fields
        submission.setSubmissionStatus(SubmissionStatus.IN_PROGRESS);
        submission.setUpdatedAt(LocalDateTime.now());
        submission.setCompletedAt(null);
        submission.setFinalOutcome(null);

        // save
        submissionRepository.save(submission);

        // return start question
        return getStartQuestion(submission.getCategory());
    }


}