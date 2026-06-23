package cn.srw.springbootedupro.repository;

import cn.srw.springbootedupro.entity.CrawlRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CrawlRecordRepository extends JpaRepository<CrawlRecord, Long> {
    CrawlRecord findBySubjectAndGradeAndQuestionTypeAndStatus(
            String subject, String grade, String questionType, String status);
}
