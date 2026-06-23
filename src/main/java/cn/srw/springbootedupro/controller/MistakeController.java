package cn.srw.springbootedupro.controller;

import cn.srw.springbootedupro.entity.Mistake;
import cn.srw.springbootedupro.entity.Question;
import cn.srw.springbootedupro.entity.User;
import cn.srw.springbootedupro.service.MistakeService;
import cn.srw.springbootedupro.service.QuestionService;
import cn.srw.springbootedupro.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 需要用户身份认证信息
 */
@RestController
@RequestMapping("/api/mistakes")
@RequiredArgsConstructor
public class MistakeController {

    private final MistakeService mistakeService;
    private final UserService userService;
    private final QuestionService questionService;

    @GetMapping
    public ResponseEntity<Page<Mistake>> getUserMistakes(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.getUserByUsername(authentication.getName());
        Pageable pageable = PageRequest.of(page, size);
        
        return ResponseEntity.ok(mistakeService.getUserMistakes(user, pageable));
    }

    @DeleteMapping("/{questionId}")
    public ResponseEntity<Void> removeMistake(@PathVariable Long questionId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.getUserByUsername(authentication.getName());
        Question question = questionService.getQuestionById(questionId);
        
        mistakeService.removeMistake(user, question);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/check/{questionId}")
    public ResponseEntity<Boolean> checkMistakeExists(@PathVariable Long questionId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.getUserByUsername(authentication.getName());
        Question question = questionService.getQuestionById(questionId);
        
        boolean exists = mistakeService.isMistakeExists(user, question);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/stats/by-subject")
    public ResponseEntity<Map<String, Long>> getStatsBySubject() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.getUserByUsername(authentication.getName());
        
        return ResponseEntity.ok(mistakeService.countMistakesBySubject(user));
    }

    @GetMapping("/top")
    public ResponseEntity<Page<Question>> getTopMistakeQuestions(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.getUserByUsername(authentication.getName());
        Pageable pageable = PageRequest.of(page, size);
        
        return ResponseEntity.ok(mistakeService.getTopMistakeQuestions(user, pageable));
    }
} 