package cn.srw.springbootedupro.service.impl;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import cn.srw.springbootedupro.repository.QuestionRepository;
import cn.srw.springbootedupro.service.GenerateWord;

@Service
@RequiredArgsConstructor
public class GenerateWordImpl implements GenerateWord {

    @Override
    public String generateWord() {
        return "generateWord";
    }

    private final QuestionRepository questionRepository;

    /**
     * 获取所有科目
     */
    @Override
    public List<String> getAllSubjects() {
        return questionRepository.findAllSubjects();
    }

    /**
     * 获取所有年级
     */
    @Override
    public List<String> getAllGrades(String subject) {
        return questionRepository.findAllGradesBySubject(subject);
    }

    /**
     * 获取所有题型
     */
    @Override
    public List<String> getAllQuestionTypes(String subject) {
        return questionRepository.findAllQuestionTypesBySubject(subject);
    }
    
    
}
