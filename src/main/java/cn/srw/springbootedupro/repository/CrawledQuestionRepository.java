package cn.srw.springbootedupro.repository;

import cn.srw.springbootedupro.entity.CrawledQuestion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CrawledQuestionRepository extends JpaRepository<CrawledQuestion, Long> {
    
    Page<CrawledQuestion> findBySubjectAndGrade(String subject, String grade, Pageable pageable);
    
    Page<CrawledQuestion> findByCrawlRecordId(Long crawlRecordId, Pageable pageable);
    
    List<CrawledQuestion> findByOriginalId(String originalId);
}