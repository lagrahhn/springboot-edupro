package cn.srw.springbootedupro.service;

import java.util.List;


public interface GenerateWord {

    public String generateWord();

    // 获取所有科目
    public List<String> getAllSubjects();

    // 根据科目获取所有年级
    public List<String> getAllGrades(String subject);

    // 根据科目获取所有题型
    public List<String> getAllQuestionTypes(String subject);
    
}
