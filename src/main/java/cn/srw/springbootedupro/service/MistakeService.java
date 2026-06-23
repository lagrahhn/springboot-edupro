package cn.srw.springbootedupro.service;

import cn.srw.springbootedupro.entity.Mistake;
import cn.srw.springbootedupro.entity.Question;
import cn.srw.springbootedupro.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;

public interface MistakeService {
    Page<Mistake> getUserMistakes(User user, Pageable pageable);
    
    void removeMistake(User user, Question question);
    
    boolean isMistakeExists(User user, Question question);
    
    Map<String, Long> countMistakesBySubject(User user);
    
    Page<Question> getTopMistakeQuestions(User user, Pageable pageable);
} 