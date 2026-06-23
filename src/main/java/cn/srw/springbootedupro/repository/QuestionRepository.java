package cn.srw.springbootedupro.repository;

import cn.srw.springbootedupro.entity.Question;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    Page<Question> findBySubject(String subject, Pageable pageable);

//    Page<Question> findByDifficulty(Question.Difficulty difficulty, Pageable pageable);

    Page<Question> findBySubjectAndDifficultyLevel(String subject, String questionLevel, Pageable pageable);

    Page<Question> findByQuestionContentContaining(String keyword, Pageable pageable);

    List<Question> findByIdIn(List<Long> ids);

    @Query(value = "SELECT * FROM questions q WHERE q.subject = :subject ORDER BY RAND() LIMIT :count", nativeQuery = true)
    List<Question> findRandomQuestionsBySubject(@Param("subject") String subject, @Param("count") int count);

    @Query(value = "SELECT * FROM questions q WHERE q.subject = :subject AND q.difficulty_level = :difficulty ORDER BY RAND() LIMIT :count", nativeQuery = true)
    List<Question> findRandomQuestionsBySubjectAndDifficulty(
            @Param("subject") String subject,
            @Param("difficulty") String difficulty, // New parameter for difficulty
            @Param("count") int count
    );

    @Query(value = "SELECT * FROM questions q WHERE q.subject = :subject AND q.grade = :grade AND q.question_type IN (:questionTypes) AND (:difficulty IS NULL OR q.difficulty_level = :difficulty) ORDER BY RAND() LIMIT :count", nativeQuery = true)
    List<Question> findQuestionsByConditions(
            @Param("subject") String subject,
            @Param("grade") String grade,
            @Param("questionTypes") List<String> questionTypes,
            @Param("difficulty") String difficulty,
            @Param("count") int count
    );

    @Query(value = "SELECT DISTINCT subject FROM questions", nativeQuery = true)
    List<String> findAllSubjects();

    @Query(value = "SELECT DISTINCT grade FROM questions WHERE subject = :subject", nativeQuery = true)
    List<String> findAllGradesBySubject(@Param("subject") String subject);

    @Query(value = "SELECT DISTINCT question_type FROM questions WHERE subject = :subject", nativeQuery = true)
    List<String> findAllQuestionTypesBySubject(@Param("subject") String subject);
}
