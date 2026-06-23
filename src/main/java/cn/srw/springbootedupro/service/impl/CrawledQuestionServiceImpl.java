package cn.srw.springbootedupro.service.impl;

import cn.srw.springbootedupro.dto.CrawledQuestionDTO;
import cn.srw.springbootedupro.entity.CrawledQuestion;
import cn.srw.springbootedupro.repository.CrawledQuestionRepository;
import cn.srw.springbootedupro.service.CrawledQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CrawledQuestionServiceImpl implements CrawledQuestionService {

    private final CrawledQuestionRepository crawledQuestionRepository;

    @Override
    public Page<CrawledQuestion> findAll(Pageable pageable) {
        return crawledQuestionRepository.findAll(pageable);
    }

    @Override
    public Page<CrawledQuestion> findBySubjectAndGrade(String subject, String grade, Pageable pageable) {
        return crawledQuestionRepository.findBySubjectAndGrade(subject, grade, pageable);
    }

    @Override
    public CrawledQuestion findById(Long id) {
        return crawledQuestionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("题目不存在，ID: " + id));
    }

    /**
     * 将爬取的题目转换为DTO
     * @param question 爬取的题目
     * @return 转换后的DTO
     */
    @Override
    public CrawledQuestionDTO convertToDTO(CrawledQuestion question) {
        CrawledQuestionDTO dto = new CrawledQuestionDTO();
        dto.setId(question.getId());
        dto.setOriginalId(question.getOriginalId());
        dto.setQuestionContent(question.getQuestionContent());
        dto.setOptionsContent(question.getOptionsContent());
        dto.setSubject(question.getSubject());
        dto.setGrade(question.getGrade());
        dto.setQuestionType(question.getQuestionType());
        dto.setPageNum(question.getPageNum());
        dto.setQuestionNum(question.getQuestionNum());
        dto.setCreatedAt(question.getCreatedAt());
        return dto;
    }

    /**
     * 根据ID列表查找题目
     * @param ids 题目ID列表
     * @return 题目DTO列表
     */
    @Override
    public List<CrawledQuestionDTO> findQuestionsByIds(List<Long> ids) {
        List<CrawledQuestion> questions = crawledQuestionRepository.findAllById(ids);
        
        return questions.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
} 