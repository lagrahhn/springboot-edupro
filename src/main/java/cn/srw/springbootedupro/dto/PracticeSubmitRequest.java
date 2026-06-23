package cn.srw.springbootedupro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PracticeSubmitRequest {
    private Long questionId;
    private String userAnswer;
} 