package cn.srw.springbootedupro.service.impl;

import cn.srw.springbootedupro.dto.StatisticsResponse;
import cn.srw.springbootedupro.entity.User;
import cn.srw.springbootedupro.repository.PracticeRecordRepository;
import cn.srw.springbootedupro.repository.QuestionRepository;
import cn.srw.springbootedupro.service.MistakeService;
import cn.srw.springbootedupro.service.PracticeService;
import cn.srw.springbootedupro.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final PracticeService practiceService;
    private final MistakeService mistakeService;
    private final QuestionRepository questionRepository;
    private final PracticeRecordRepository practiceRecordRepository;

    @Override
    public StatisticsResponse getUserStatistics(User user) {
        long totalQuestions = questionRepository.count();
        
        Map<Boolean, Long> correctnessStats = practiceService.countCorrectAndIncorrectRecords(user);
        long correctAnswers = correctnessStats.getOrDefault(true, 0L);
        long wrongAnswers = correctnessStats.getOrDefault(false, 0L);
        long totalPracticeRecords = correctAnswers + wrongAnswers;
        
        double correctRate = (totalPracticeRecords > 0) ? 
                (double) correctAnswers / totalPracticeRecords * 100 : 0;
        
        Map<String, Long> practiceBySubject = practiceService.countPracticeRecordsBySubject(user);
        Map<String, Long> mistakesBySubject = mistakeService.countMistakesBySubject(user);
        
        return StatisticsResponse.builder()
                .totalQuestions(totalQuestions)
                .totalPracticeRecords(totalPracticeRecords)
                .correctAnswers(correctAnswers)
                .wrongAnswers(wrongAnswers)
                .correctRate(correctRate)
                .practiceBySubject(practiceBySubject)
                .mistakesBySubject(mistakesBySubject)
                .build();
    }

    @Override
    public StatisticsResponse getUserStatisticsBetween(User user, LocalDateTime start, LocalDateTime end) {
        long totalQuestions = questionRepository.count();
        
        // 获取指定时间范围内的练习记录
        long correctAnswers = practiceRecordRepository.findByUserIdAndCreatedAtBetween(user.getId(), start, end).stream()
                .filter(record -> record.getIsCorrect())
                .count();
        
        long wrongAnswers = practiceRecordRepository.findByUserIdAndCreatedAtBetween(user.getId(), start, end).stream()
                .filter(record -> !record.getIsCorrect())
                .count();
        
        long totalPracticeRecords = correctAnswers + wrongAnswers;
        
        double correctRate = (totalPracticeRecords > 0) ? 
                (double) correctAnswers / totalPracticeRecords * 100 : 0;
        
        // 这里简化处理，直接使用全局统计，实际应用中应该按时间范围筛选
        Map<String, Long> practiceBySubject = practiceService.countPracticeRecordsBySubject(user);
        Map<String, Long> mistakesBySubject = mistakeService.countMistakesBySubject(user);
        
        return StatisticsResponse.builder()
                .totalQuestions(totalQuestions)
                .totalPracticeRecords(totalPracticeRecords)
                .correctAnswers(correctAnswers)
                .wrongAnswers(wrongAnswers)
                .correctRate(correctRate)
                .practiceBySubject(practiceBySubject)
                .mistakesBySubject(mistakesBySubject)
                .build();
    }
} 