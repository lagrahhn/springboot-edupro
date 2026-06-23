package cn.srw.springbootedupro.service.impl;

import cn.srw.springbootedupro.entity.Mistake;
import cn.srw.springbootedupro.entity.Question;
import cn.srw.springbootedupro.entity.User;
import cn.srw.springbootedupro.repository.MistakeRepository;
import cn.srw.springbootedupro.service.MistakeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MistakeServiceImpl implements MistakeService {

    private final MistakeRepository mistakeRepository;

    @Override
    public Page<Mistake> getUserMistakes(User user, Pageable pageable) {
        return mistakeRepository.findByUserId(user.getId(), pageable);
    }

    @Override
    @Transactional
    public void removeMistake(User user, Question question) {
        mistakeRepository.deleteByUserIdAndQuestionId(user.getId(), question.getId());
    }

    @Override
    public boolean isMistakeExists(User user, Question question) {
        return mistakeRepository.existsByUserIdAndQuestionId(user.getId(), question.getId());
    }

    @Override
    public Map<String, Long> countMistakesBySubject(User user) {
        List<Object[]> results = mistakeRepository.countMistakesBySubject(user.getId());
        Map<String, Long> countBySubject = new HashMap<>();
        
        for (Object[] result : results) {
            String subject = (String) result[0];
            Long count = ((Number) result[1]).longValue();
            countBySubject.put(subject, count);
        }
        
        return countBySubject;
    }

    @Override
    public Page<Question> getTopMistakeQuestions(User user, Pageable pageable) {
        return mistakeRepository.findTopMistakeQuestions(user.getId(), pageable);
    }
} 