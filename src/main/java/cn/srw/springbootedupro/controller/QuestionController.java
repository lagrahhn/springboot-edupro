package cn.srw.springbootedupro.controller;

import cn.srw.springbootedupro.entity.Question;
import cn.srw.springbootedupro.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @PostMapping
    public ResponseEntity<Question> createQuestion(@RequestBody Question question) {
        return ResponseEntity.ok(questionService.createQuestion(question));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Question> getQuestionById(@PathVariable Long id) {
        return ResponseEntity.ok(questionService.getQuestionById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Question> updateQuestion(@PathVariable Long id, @RequestBody Question question) {
        return ResponseEntity.ok(questionService.updateQuestion(id, question));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<Page<Question>> getAllQuestions(@RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        Pageable pageable = PageRequest.of(page == null ? 0 : page, size == null ? 10 : size, Sort.unsorted());
        return ResponseEntity.ok(questionService.getAllQuestions(pageable));
    }

    @GetMapping("/subject/{subject}")
    public ResponseEntity<Page<Question>> getQuestionsBySubject(@PathVariable String subject, @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size, @RequestParam(required = false) String sort) {
        Pageable pageable = createPageable(page, size, sort);
        return ResponseEntity.ok(questionService.getQuestionsBySubject(subject, pageable));
    }

//    @GetMapping("/difficulty/{difficulty}")
//    public ResponseEntity<Page<Question>> getQuestionsByDifficulty(
//            @PathVariable String difficulty,
//            @RequestParam(required = false) Integer page,
//            @RequestParam(required = false) Integer size,
//            @RequestParam(required = false) String sort
//    ) {
//        Pageable pageable = createPageable(page, size, sort);
//        Question.Difficulty difficultyEnum = Question.Difficulty.valueOf(difficulty.toUpperCase());
//        return ResponseEntity.ok(questionService.getQuestionsByDifficulty(difficultyEnum, pageable));
//    }

    @GetMapping("/search")
    public ResponseEntity<Page<Question>> searchQuestions(@RequestParam String keyword, @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size, @RequestParam(required = false) String sort) {
        Pageable pageable = createPageable(page, size, sort);
        return ResponseEntity.ok(questionService.searchQuestions(keyword, pageable));
    }


//    @GetMapping("/random")
//    public ResponseEntity<List<Question>> getRandomQuestions(@RequestParam(defaultValue = "10") Integer count, @RequestParam(required = true) String subject) {
//        return ResponseEntity.ok(questionService.getRandomQuestions(count, subject));
//    }

    /**
     * 获取随机问题
     *
     * @param count      数量
     * @param subject    科目
     * @param difficulty 难度
     * @return
     */
    @GetMapping("/random")
    public ResponseEntity<List<Question>> getRandomQuestions(
            @RequestParam(defaultValue = "10") Integer count,
            @RequestParam() String subject,
            @RequestParam(required = false) String difficulty) {
        if (difficulty == null) {
            return ResponseEntity.ok(questionService.getRandomQuestions(count, subject));
        } else {
            return ResponseEntity.ok(questionService.getRandomQuestions(count, subject, difficulty));
        }
    }

    private Pageable createPageable(Integer page, Integer size, String sort) {
        int pageNumber = (page == null) ? 0 : page;
        int pageSize = (size == null) ? 10 : size;

        if (sort != null) {
            String[] sortParams = sort.split(",");
            String property = sortParams[0];
            Sort.Direction direction = (sortParams.length > 1 && sortParams[1].equalsIgnoreCase("desc")) ? Sort.Direction.DESC : Sort.Direction.ASC;
            return PageRequest.of(pageNumber, pageSize, Sort.by(direction, property));
        } else {
            return PageRequest.of(pageNumber, pageSize);
        }
    }
}
