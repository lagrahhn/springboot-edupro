package cn.srw.springbootedupro.service.impl;

import cn.srw.springbootedupro.entity.Question;
import cn.srw.springbootedupro.repository.QuestionRepository;
import cn.srw.springbootedupro.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;

    private final Random random = new Random();

    @Override
    public Question createQuestion(Question question) {
        if (question == null) {
            throw new IllegalArgumentException("问题对象不能为空");
        }
        if (question.getQuestionContent() == null || question.getQuestionType() == null || question.getSubject() == null || question.getGrade() == null) {
            throw new IllegalArgumentException("题目内容、题目类型、科目、年级不能为空");
        }
        return questionRepository.save(question);
    }

    @Override
    public Question getQuestionById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("题目不存在，ID: " + id));
    }

    @Override
    public Question updateQuestion(Long id, Question question) {
        if (!questionRepository.existsById(id)) {
            throw new NoSuchElementException("题目不存在，ID: " + id);
        }
        question.setId(id);
        return questionRepository.save(question);
    }

    @Override
    public void deleteQuestion(Long id) {
        if (!questionRepository.existsById(id)) {
            throw new NoSuchElementException("题目不存在，ID: " + id);
        }
        questionRepository.deleteById(id);
    }

    @Override
    public Page<Question> getAllQuestions(Pageable pageable) {
        Pageable unpaged = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.unsorted());
        return questionRepository.findAll(unpaged);
    }

    @Override
    public Page<Question> getQuestionsBySubject(String subject, Pageable pageable) {
        return questionRepository.findBySubject(subject, pageable);
    }

    @Override
    public Page<Question> getQuestionsBySubjectAndDifficulty(String subject, String difficulty, Pageable pageable) {
        return questionRepository.findBySubjectAndDifficultyLevel(subject, difficulty, pageable);
    }

    /**
     * 搜索题目
     *
     * @param keyword  关键词
     * @param pageable 分页信息
     * @return 搜索结果
     */
    @Override
    public Page<Question> searchQuestions(String keyword, Pageable pageable) {
        return questionRepository.findByQuestionContentContaining(keyword, pageable);
    }

    @Override
    public List<Question> getRandomQuestions(int count, String subject) {
        return questionRepository.findRandomQuestionsBySubject(subject, count);
    }

    @Override
    public List<Question> getRandomQuestions(int count, String subject, String difficulty) {
        return questionRepository.findRandomQuestionsBySubjectAndDifficulty(subject, difficulty, count);
    }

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
    @Override
    public List<Question> findQuestionsByConditions(String subject, String grade, String[] questionTypes, String difficulty, int quantity) {
        List<String> questionTypeList = java.util.Arrays.asList(questionTypes);
        return questionRepository.findQuestionsByConditions(subject, grade, questionTypeList, difficulty, quantity);
    }

}
