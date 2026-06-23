package cn.srw.springbootedupro.service;

import cn.srw.springbootedupro.entity.PracticeRecord;
import cn.srw.springbootedupro.entity.Question;
import cn.srw.springbootedupro.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface PracticeService {
    PracticeRecord savePracticeRecord(User user, Question question, String userAnswer, boolean isCorrect);
    
    Page<PracticeRecord> getUserPracticeRecords(User user, Pageable pageable);
    
    List<PracticeRecord> getUserWrongAnswers(User user);
    
    List<PracticeRecord> getUserQuestionAttempts(User user, Question question);
    
    List<PracticeRecord> getUserPracticeRecordsBetween(User user, LocalDateTime start, LocalDateTime end);
    
    Map<String, Long> countPracticeRecordsBySubject(User user);
    
    Map<Boolean, Long> countCorrectAndIncorrectRecords(User user);
    
    List<Question> getRecommendedQuestions(User user, int count);
} 