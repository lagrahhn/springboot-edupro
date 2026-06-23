package cn.srw.springbootedupro.controller;

import cn.srw.springbootedupro.dto.CrawledQuestionDTO;
import cn.srw.springbootedupro.entity.CrawledQuestion;
import cn.srw.springbootedupro.service.CrawledQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/crawled-questions")
@RequiredArgsConstructor
public class CrawledQuestionController {

    private final CrawledQuestionService crawledQuestionService;

    /**
     * 获取所有题目
     * @param page 页码
     * @param size 每页大小
     * @return 所有题目
     */
    @GetMapping
    public ResponseEntity<Page<CrawledQuestion>> getAllQuestions(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return ResponseEntity.ok(crawledQuestionService.findAll(pageable));
    }

    /**
     * 根据ID获取题目
     * @param id 题目ID
     * @return 题目
     */
    @GetMapping("/{id}")
    public ResponseEntity<CrawledQuestionDTO> getQuestionById(@PathVariable Long id) {
        CrawledQuestion question = crawledQuestionService.findById(id);
        return ResponseEntity.ok(crawledQuestionService.convertToDTO(question));
    }

    /**
     * 根据科目和年级获取题目
     * @param subject 科目
     * @param grade 年级
     * @param page 页码
     * @param size 每页大小
     * @return 指定科目和年级的题目
     */
    @GetMapping("/filter")
    public ResponseEntity<Page<CrawledQuestion>> getQuestionsBySubjectAndGrade(
            @RequestParam String subject,
            @RequestParam String grade,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return ResponseEntity.ok(crawledQuestionService.findBySubjectAndGrade(subject, grade, pageable));
    }

    /**
     * 批量获取题目
     * @param ids 题目ID列表
     * @return 题目DTO列表
     */
    @GetMapping("/batch")
    public ResponseEntity<List<CrawledQuestionDTO>> getQuestionsBatch(@RequestParam List<Long> ids) {
        return ResponseEntity.ok(crawledQuestionService.findQuestionsByIds(ids));
    }
} 