package cn.srw.springbootedupro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CrawledQuestionDTO {
    private Long id;
    private String originalId;
    private String questionContent;
    private String optionsContent;
    private String subject;
    private String grade;
    private String questionType;
    private int pageNum;
    private int questionNum;
    private LocalDateTime createdAt;
} 