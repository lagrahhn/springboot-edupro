package cn.srw.springbootedupro.repository;

import cn.srw.springbootedupro.entity.Mistake;
import cn.srw.springbootedupro.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MistakeRepository extends JpaRepository<Mistake, Long> {
    Page<Mistake> findByUserId(Long userId, Pageable pageable);
    
    boolean existsByUserIdAndQuestionId(Long userId, Long questionId);
    
    void deleteByUserIdAndQuestionId(Long userId, Long questionId);
    
    @Query("SELECT q.subject, COUNT(m) as count FROM Mistake m JOIN Question q ON q.id = m.questionId WHERE m.userId = ?1 GROUP BY q.subject")
    List<Object[]> countMistakesBySubject(Long userId);
    
    @Query("SELECT q FROM Question q JOIN Mistake m ON q.id = m.questionId WHERE m.userId = ?1 GROUP BY q.id ORDER BY COUNT(m) DESC")
    Page<Question> findTopMistakeQuestions(Long userId, Pageable pageable);
} 