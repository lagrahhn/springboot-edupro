package cn.srw.springbootedupro.service.impl;

import org.springframework.stereotype.Service;
import cn.srw.springbootedupro.entity.Question;

import org.apache.poi.xwpf.usermodel.*;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import com.itextpdf.html2pdf.HtmlConverter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 试卷生成服务，负责根据题目列表生成不同格式的试卷文件
 */
@Service
public class PaperGenerateService {

    private final TemplateEngine templateEngine;

    public PaperGenerateService() {
        // 初始化Thymeleaf模板引擎
        ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
        templateResolver.setPrefix("templates/paper/");
        templateResolver.setSuffix(".html");
        templateResolver.setTemplateMode("HTML");
        templateResolver.setCharacterEncoding("UTF-8");

        this.templateEngine = new TemplateEngine();
        this.templateEngine.setTemplateResolver(templateResolver);
    }

    /**
     * 生成HTML格式的试卷
     *
     * @param questions 题目列表
     * @param template  模板名称
     * @param title     试卷标题
     * @param subject   科目
     * @param grade     年级
     * @return HTML字符串
     */
    public String generateHtml(List<Question> questions, String template, String title, String subject, String grade) {
        // 准备模板上下文
        Context context = new Context();
        context.setVariable("title", title);
        context.setVariable("subject", subject);
        context.setVariable("grade", grade);
        context.setVariable("questions", questions);
        
        // 使用合适的模板
        String templateName = getTemplateName(template);
        
        // 处理题目分类
        Map<String, List<Question>> questionsByType = groupQuestionsByType(questions);
        context.setVariable("questionsByType", questionsByType);
        
        // 处理模板
        return templateEngine.process(templateName, context);
    }

    /**
     * 生成Word格式的试卷
     *
     * @param questions 题目列表
     * @param template  模板名称
     * @param title     试卷标题
     * @param subject   科目
     * @param grade     年级
     * @return Word文档字节数组
     * @throws IOException 如果生成过程中发生IO错误
     */
    public byte[] generateWord(List<Question> questions, String template, String title, String subject, String grade) throws IOException {
        // 创建Word文档
        try (XWPFDocument document = new XWPFDocument()) {
            // 创建标题段落
            XWPFParagraph titleParagraph = document.createParagraph();
            titleParagraph.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = titleParagraph.createRun();
            titleRun.setText(title);
            titleRun.setBold(true);
            titleRun.setFontSize(16);
            
            // 创建信息段落
            XWPFParagraph infoParagraph = document.createParagraph();
            infoParagraph.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun infoRun = infoParagraph.createRun();
            infoRun.setText("科目: " + subject + "  年级: " + grade);
            infoRun.setFontSize(12);
            
            // 添加题目
            int questionIndex = 1;
            for (Question question : questions) {
                XWPFParagraph questionParagraph = document.createParagraph();
                XWPFRun questionRun = questionParagraph.createRun();
                questionRun.setText(questionIndex + ". " + question.getQuestionContent());
                questionRun.setFontSize(12);
                
                // 添加选项（如果有）
                if (question.getOptionsContent() != null && !question.getOptionsContent().isEmpty()) {
                    String[] options = question.getOptionsContent().split("\n");
                    for (String option : options) {
                        XWPFParagraph optionParagraph = document.createParagraph();
                        optionParagraph.setIndentationLeft(20 * 20); // 20磅缩进
                        XWPFRun optionRun = optionParagraph.createRun();
                        optionRun.setText(option);
                        optionRun.setFontSize(12);
                    }
                }
                
                questionIndex++;
            }
            
            // 导出Word文档
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.write(out);
            return out.toByteArray();
        }
    }

    /**
     * 生成PDF格式的试卷
     *
     * @param questions 题目列表
     * @param template  模板名称
     * @param title     试卷标题
     * @param subject   科目
     * @param grade     年级
     * @return PDF文档字节数组
     * @throws IOException 如果生成过程中发生IO错误
     */
    public byte[] generatePdf(List<Question> questions, String template, String title, String subject, String grade) throws IOException {
        // 先生成HTML
        String html = generateHtml(questions, template, title, subject, grade);
        
        // 将HTML转换为PDF
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ByteArrayInputStream inputStream = new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8));
        HtmlConverter.convertToPdf(inputStream, outputStream);
        
        return outputStream.toByteArray();
    }
    
    /**
     * 根据模板名称获取实际的模板文件名
     *
     * @param template 模板名称
     * @return 模板文件名
     */
    private String getTemplateName(String template) {
        switch (template) {
            case "chinese":
            case "chinese_composition":
            case "chinese_reading":
                return "chinese_template";
                
            case "math":
            case "math_calculation":
            case "math_geometry":
                return "math_template";
                
            case "english":
            case "english_listening":
            case "english_writing":
                return "english_template";
                
            default:
                return "default_template";
        }
    }
    
    /**
     * 将题目按类型分组
     *
     * @param questions 题目列表
     * @return 按类型分组的题目Map
     */
    private Map<String, List<Question>> groupQuestionsByType(List<Question> questions) {
        Map<String, List<Question>> result = new HashMap<>();
        
        // 使用Java Stream API按题型分组
        Map<String, List<Question>> grouped = questions.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        Question::getQuestionType,
                        java.util.stream.Collectors.toList()
                ));
        
        return grouped;
    }
} 