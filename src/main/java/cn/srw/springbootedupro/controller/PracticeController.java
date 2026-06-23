package cn.srw.springbootedupro.controller;

import cn.srw.springbootedupro.dto.PracticeSubmitRequest;
import cn.srw.springbootedupro.entity.PracticeRecord;
import cn.srw.springbootedupro.entity.Question;
import cn.srw.springbootedupro.entity.User;
import cn.srw.springbootedupro.service.PracticeService;
import cn.srw.springbootedupro.service.QuestionService;
import cn.srw.springbootedupro.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * 需要用户身份认证信息
 */
@RestController
@RequestMapping("/api/practice")
@RequiredArgsConstructor
public class PracticeController {

    private final PracticeService practiceService;
    private final UserService userService;
    private final QuestionService questionService;

    @PostMapping("/submit")
    public ResponseEntity<PracticeRecord> submitPractice(@RequestBody PracticeSubmitRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.getUserByUsername(authentication.getName());
        Question question = questionService.getQuestionById(request.getQuestionId());
        
        boolean isCorrect = question.getAnswer().equals(request.getUserAnswer());
        PracticeRecord record = practiceService.savePracticeRecord(user, question, request.getUserAnswer(), isCorrect);
        
        return ResponseEntity.ok(record);
    }

    @GetMapping("/history")
    public ResponseEntity<Page<PracticeRecord>> getPracticeHistory(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.getUserByUsername(authentication.getName());
        Pageable pageable = PageRequest.of(page, size);
        
        return ResponseEntity.ok(practiceService.getUserPracticeRecords(user, pageable));
    }

    @GetMapping("/mistakes")
    public ResponseEntity<List<PracticeRecord>> getUserMistakes() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.getUserByUsername(authentication.getName());
        
        return ResponseEntity.ok(practiceService.getUserWrongAnswers(user));
    }

    @GetMapping("/question/{questionId}")
    public ResponseEntity<List<PracticeRecord>> getQuestionAttempts(@PathVariable Long questionId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.getUserByUsername(authentication.getName());
        Question question = questionService.getQuestionById(questionId);
        
        return ResponseEntity.ok(practiceService.getUserQuestionAttempts(user, question));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<PracticeRecord>> getPracticeByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.getUserByUsername(authentication.getName());
        
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);
        
        return ResponseEntity.ok(practiceService.getUserPracticeRecordsBetween(user, start, end));
    }

    @GetMapping("/stats/by-subject")
    public ResponseEntity<Map<String, Long>> getStatsBySubject() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.getUserByUsername(authentication.getName());
        
        return ResponseEntity.ok(practiceService.countPracticeRecordsBySubject(user));
    }

    @GetMapping("/stats/by-correctness")
    public ResponseEntity<Map<Boolean, Long>> getStatsByCorrectness() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.getUserByUsername(authentication.getName());
        
        return ResponseEntity.ok(practiceService.countCorrectAndIncorrectRecords(user));
    }

    @GetMapping("/recommended")
    public ResponseEntity<List<Question>> getRecommendedQuestions(
            @RequestParam(defaultValue = "10") Integer count
    ) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.getUserByUsername(authentication.getName());
        
        return ResponseEntity.ok(practiceService.getRecommendedQuestions(user, count));
    }
} 