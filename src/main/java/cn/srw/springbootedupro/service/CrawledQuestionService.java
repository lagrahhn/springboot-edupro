package cn.srw.springbootedupro.service;

import cn.srw.springbootedupro.dto.CrawledQuestionDTO;
import cn.srw.springbootedupro.entity.CrawledQuestion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CrawledQuestionService {
    Page<CrawledQuestion> findAll(Pageable pageable);
    
    Page<CrawledQuestion> findBySubjectAndGrade(String subject, String grade, Pageable pageable);
    
    CrawledQuestion findById(Long id);
    
    CrawledQuestionDTO convertToDTO(CrawledQuestion question);
    
    List<CrawledQuestionDTO> findQuestionsByIds(List<Long> ids);
} 