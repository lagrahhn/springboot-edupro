package cn.srw.springbootedupro.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsResponse {
    private Long totalQuestions;
    private Long totalPracticeRecords;
    private Long correctAnswers;
    private Long wrongAnswers;
    private Double correctRate;
    private Map<String, Long> practiceBySubject;
    private Map<String, Long> mistakesBySubject;
} 