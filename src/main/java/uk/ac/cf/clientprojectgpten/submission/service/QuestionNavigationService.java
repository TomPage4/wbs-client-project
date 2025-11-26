package uk.ac.cf.clientprojectgpten.submission.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.submission.repository.SubmissionAnswerRepository;
import uk.ac.cf.clientprojectgpten.question.model.Question;

@Service
@RequiredArgsConstructor
public class QuestionNavigationService {

    private final SubmissionAnswerRepository answerRepo;

    public Question goBack(Long submissionId) {

        var lastAnswer = answerRepo.findLastAnswer(submissionId)
                .orElseThrow(() -> new RuntimeException("No previous question to go back to."));

        Question previousQuestion = lastAnswer.getQuestion();

        answerRepo.delete(lastAnswer);

        return previousQuestion;
    }
}