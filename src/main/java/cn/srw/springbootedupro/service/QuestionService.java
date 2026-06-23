package cn.srw.springbootedupro.service;

import cn.srw.springbootedupro.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * {@code QuestionService} 接口定义了对题目（Question）进行 CRUD 操作以及其他查询的业务逻辑。
 * 它提供了管理测验题目的核心功能，包括创建、检索、更新、删除以及各种筛选和搜索操作。
 */
public interface QuestionService {

    /**
     * 创建一道新题目并将其保存到数据库。
     *
     * @param question 待创建的题目对象，其中包含题目的所有信息。
     *                 如果题目ID已存在，可能会导致更新操作而非创建，具体行为取决于实现。
     * @return 成功创建并保存到数据库的题目对象，通常会包含数据库生成的ID。
     * @throws IllegalArgumentException 如果传入的题目对象为 {@code null} 或包含无效数据（例如，缺少必要字段）。
     */
    Question createQuestion(Question question);

    /**
     * 根据题目ID获取题目对象。
     *
     * @param id 题目ID
     * @return 获取到的题目对象，如果题目不存在则返回 {@code null}。
     * @throws NoSuchElementException 如果题目不存在，则抛出此异常。
     */
    Question getQuestionById(Long id);

    /**
     * 根据题目ID更新题目对象。
     *
     * @param id       待更新的题目ID
     * @param question 更新的题目对象
     * @return 更新后的题目对象
     * @throws NoSuchElementException 如果根据id查找题目不存在，则抛出此异常。
     */
    Question updateQuestion(Long id, Question question);

    /**
     * 根据题目ID删除题目对象。
     *
     * @param id 待删除的题目ID
     * @throws NoSuchElementException 如果根据id查找题目不存在，则抛出此异常。
     */
    void deleteQuestion(Long id);

    /**
     * 获取所有题目对象。
     *
     * @param pageable 分页信息，用于控制返回的题目数量和起始位置。
     * @return 包含所有题目对象的分页结果。
     */
    Page<Question> getAllQuestions(Pageable pageable);

    /**
     * 根据题目主题获取题目对象。
     *
     * @param subject  科目
     * @param pageable 分页信息，用于控制返回的题目数量和起始位置。
     * @return 包含所有符合条件的题目对象的分页结果。
     */
    Page<Question> getQuestionsBySubject(String subject, Pageable pageable);


    /**
     * 根据题目主题和难度获取题目对象。
     *
     * @param subject    科目
     * @param difficulty 难度
     * @param pageable   分页信息，用于控制返回的题目数量和起始位置。
     * @return 符合条件的题目对象
     */
    Page<Question> getQuestionsBySubjectAndDifficulty(String subject, String difficulty, Pageable pageable);

    /**
     * 搜索题目对象。
     *
     * @param keyword  关键词
     * @param pageable 分页信息，用于控制返回的题目数量和起始位置。
     * @return 包含所有符合条件的题目对象的分页结果。
     */
    Page<Question> searchQuestions(String keyword, Pageable pageable);

    /**
     * 获取随机题目对象。
     *
     * @param count   随机题目数量
     * @param subject 科目
     * @return 包含所有符合条件的随机题目对象的列表。
     */
    List<Question> getRandomQuestions(int count, String subject);

    List<Question> getRandomQuestions(int count, String subject, String difficulty);
    
    /**
     * 根据多个条件查询题目
     *
     * @param subject       科目
     * @param grade         年级
     * @param questionTypes 题型数组
     * @param difficulty    难度
     * @param quantity      数量限制
     * @return 符合条件的题目列表
     */
    List<Question> findQuestionsByConditions(String subject, String grade, String[] questionTypes, String difficulty, int quantity);
}
