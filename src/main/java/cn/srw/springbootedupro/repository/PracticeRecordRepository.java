package cn.srw.springbootedupro.repository;

import cn.srw.springbootedupro.entity.PracticeRecord;
import cn.srw.springbootedupro.entity.Question;
import cn.srw.springbootedupro.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PracticeRecordRepository extends JpaRepository<PracticeRecord, Long> {
    Page<PracticeRecord> findByUserId(Long userId, Pageable pageable);
    
    List<PracticeRecord> findByUserIdAndIsCorrectFalse(Long userId);
    
    List<PracticeRecord> findByUserIdAndQuestionId(Long userId, Long questionId);
    
    List<PracticeRecord> findByUserIdAndCreatedAtBetween(Long userId, LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT q.subject, COUNT(p) as count FROM PracticeRecord p JOIN Question q ON q.id = p.questionId WHERE p.userId = ?1 GROUP BY q.subject")
    List<Object[]> countPracticeRecordsBySubject(Long userId);
    
    @Query("SELECT p.isCorrect, COUNT(p) as count FROM PracticeRecord p WHERE p.userId = ?1 GROUP BY p.isCorrect")
    List<Object[]> countCorrectAndIncorrectRecords(Long userId);
} 