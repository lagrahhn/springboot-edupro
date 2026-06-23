package cn.srw.springbootedupro.service.impl;

import cn.srw.springbootedupro.entity.Mistake;
import cn.srw.springbootedupro.entity.PracticeRecord;
import cn.srw.springbootedupro.entity.Question;
import cn.srw.springbootedupro.entity.User;
import cn.srw.springbootedupro.repository.MistakeRepository;
import cn.srw.springbootedupro.repository.PracticeRecordRepository;
import cn.srw.springbootedupro.repository.QuestionRepository;
import cn.srw.springbootedupro.service.PracticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PracticeServiceImpl implements PracticeService {

    private final PracticeRecordRepository practiceRecordRepository;
    private final MistakeRepository mistakeRepository;
    private final QuestionRepository questionRepository;

    /**
     * 保存练习记录
     * @param user 用户
     * @param question 题目
     * @param userAnswer 用户答案
     * @param isCorrect 是否正确
     * @return 练习记录
     */
    @Override
    @Transactional
    public PracticeRecord savePracticeRecord(User user, Question question, String userAnswer, boolean isCorrect) {
        PracticeRecord practiceRecord = new PracticeRecord();
        practiceRecord.setUserId(user.getId());
        practiceRecord.setQuestionId(question.getId());
        practiceRecord.setUserAnswer(userAnswer);
        practiceRecord.setIsCorrect(isCorrect);
        
        // 如果答错了，记录到错题表
        if (!isCorrect) {
            if (!mistakeRepository.existsByUserIdAndQuestionId(user.getId(), question.getId())) {
                Mistake mistake = new Mistake();
                mistake.setUserId(user.getId());
                mistake.setQuestionId(question.getId());
                mistakeRepository.save(mistake);
            }
        }
        
        return practiceRecordRepository.save(practiceRecord);
    }

    /**
     * 获取用户练习记录
     * @param user 用户
     * @param pageable 分页信息
     * @return 用户练习记录
     */
    @Override
    public Page<PracticeRecord> getUserPracticeRecords(User user, Pageable pageable) {
        return practiceRecordRepository.findByUserId(user.getId(), pageable);
    }

    /**
     * 获取用户错题记录
     * @param user 用户
     * @return 用户错题记录
     */
    @Override
    public List<PracticeRecord> getUserWrongAnswers(User user) {
        return practiceRecordRepository.findByUserIdAndIsCorrectFalse(user.getId());
    }

    /**
     * 获取用户题目尝试记录
     * @param user 用户
     * @param question 题目
     * @return 用户题目尝试记录
     */
    @Override
    public List<PracticeRecord> getUserQuestionAttempts(User user, Question question) {
        return practiceRecordRepository.findByUserIdAndQuestionId(user.getId(), question.getId());
    }

    /**
     * 获取用户练习记录在指定时间范围内的记录
     * @param user 用户
     * @param start 开始时间
     * @param end 结束时间
     * @return 用户练习记录在指定时间范围内的记录
     */
    @Override
    public List<PracticeRecord> getUserPracticeRecordsBetween(User user, LocalDateTime start, LocalDateTime end) {
        return practiceRecordRepository.findByUserIdAndCreatedAtBetween(user.getId(), start, end);
    }

    /**
     * 获取用户练习记录按科目统计
     * @param user 用户
     * @return 用户练习记录按科目统计
     */
    @Override
    public Map<String, Long> countPracticeRecordsBySubject(User user) {
        List<Object[]> results = practiceRecordRepository.countPracticeRecordsBySubject(user.getId());
        Map<String, Long> countBySubject = new HashMap<>();
        
        for (Object[] result : results) {
            String subject = (String) result[0];
            Long count = ((Number) result[1]).longValue();
            countBySubject.put(subject, count);
        }
        
        return countBySubject;
    }

    /**
     * 获取用户练习记录按正确性统计
     * @param user 用户
     * @return 用户练习记录按正确性统计
     */
    @Override
    public Map<Boolean, Long> countCorrectAndIncorrectRecords(User user) {
        List<Object[]> results = practiceRecordRepository.countCorrectAndIncorrectRecords(user.getId());
        Map<Boolean, Long> countByCorrectness = new HashMap<>();
        
        for (Object[] result : results) {
            Boolean isCorrect = (Boolean) result[0];
            Long count = ((Number) result[1]).longValue();
            countByCorrectness.put(isCorrect, count);
        }
        
        return countByCorrectness;
    }

    /**
     * 获取推荐题目
     * @param user 用户
     * @param count 推荐数量
     * @return 推荐题目
     */
    @Override
    public List<Question> getRecommendedQuestions(User user, int count) {
        // 基于错题推荐
        Page<Question> mistakeQuestions = mistakeRepository.findTopMistakeQuestions(user.getId(), PageRequest.of(0, count));
        List<Question> recommendedQuestions = mistakeQuestions.getContent();
        
        // 如果错题不足，补充一些用户做得少的科目的题目
        if (recommendedQuestions.size() < count) {
            Map<String, Long> countBySubject = countPracticeRecordsBySubject(user);
            
            // 找出用户练习最少的科目
            String leastPracticedSubject = countBySubject.entrySet().stream()
                    .min(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(null);
            
            if (leastPracticedSubject != null) {
                int remaining = count - recommendedQuestions.size();
                Page<Question> additionalQuestions = questionRepository.findBySubject(
                        leastPracticedSubject, PageRequest.of(0, remaining));
                
                // 过滤掉已经推荐的题目
                List<Long> recommendedIds = recommendedQuestions.stream()
                        .map(Question::getId)
                        .collect(Collectors.toList());
                
                List<Question> filteredQuestions = additionalQuestions.getContent().stream()
                        .filter(q -> !recommendedIds.contains(q.getId()))
                        .collect(Collectors.toList());
                
                recommendedQuestions.addAll(filteredQuestions.subList(0, Math.min(remaining, filteredQuestions.size())));
            }
        }
        
        return recommendedQuestions;
    }
}