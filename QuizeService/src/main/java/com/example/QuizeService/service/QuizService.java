package com.example.QuizeService.service;

import com.example.QuizeService.dao.QuizDao;
import com.example.QuizeService.feign.QuizeInterface;
import com.example.QuizeService.model.QuestionWrapper;
import com.example.QuizeService.model.Quiz;
import com.example.QuizeService.model.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
//import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class QuizService {

    @Autowired
    QuizDao quizDao;

    @Autowired
    QuizeInterface quizInterface;


    public ResponseEntity<String> createQuiz(String category, int numQ, String title) {

        List<Integer> questions = quizInterface.getQuestionsForQuiz(category, numQ).getBody();
        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setQuestionIds(questions);
        quizDao.save(quiz);

        return new ResponseEntity<>("Success", HttpStatus.CREATED);

    }

    public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(Integer id) {

        Quiz quiz = quizDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Quiz not found with id: " + id
                ));

        List<Integer> questionIds = quiz.getQuestionIds();

        ResponseEntity<List<QuestionWrapper>> questions =
                quizInterface.getQuestionsFromId(questionIds);

        return ResponseEntity
                .status(questions.getStatusCode())
                .body(questions.getBody());
    }

    public ResponseEntity<Integer> calculateResult(
            Integer id, List<Response> responses) {

        ResponseEntity<Integer> score =
                quizInterface.getScore(responses);

        return ResponseEntity
                .status(score.getStatusCode())
                .body(score.getBody());
    }
}
