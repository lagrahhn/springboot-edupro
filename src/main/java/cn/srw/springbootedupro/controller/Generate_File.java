package cn.srw.springbootedupro.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.srw.springbootedupro.service.GenerateWord;
import cn.srw.springbootedupro.service.QuestionService;
import cn.srw.springbootedupro.service.impl.PaperGenerateService;
import cn.srw.springbootedupro.entity.Question;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/paper")
public class Generate_File {
    
    @Autowired
    private QuestionService questionService;
    
    @Autowired
    private PaperGenerateService paperGenerateService;

    @Autowired
    private GenerateWord generateWord;


    @GetMapping("/getAllSubjects")
    public List<String> getAllSubjects() {
        return generateWord.getAllSubjects();
    }
    
    @GetMapping("/getAllGrades")
    public List<String> getAllGrades(@RequestParam String subject) {
        return generateWord.getAllGrades(subject);
    }
    
    @GetMapping("/getAllQuestionTypes")
    public List<String> getAllQuestionTypes(@RequestParam String subject) {
        return generateWord.getAllQuestionTypes(subject);
    }

    /**
     * 生成试卷接口
     * @param subject 科目
     * @param grade 年级
     * @param questionType 题型，多个题型用逗号分隔
     * @param difficulty 难度
     * @param quantity 数量
     * @param fileType 文件类型 (html, word, pdf)
     * @param template 模板
     * @param title 标题
     * @return 生成的文件内容
     */
    @GetMapping("/generate")
    public ResponseEntity<?> generatePaper(
            @RequestParam String subject,
            @RequestParam String grade,
            @RequestParam String questionType,
            @RequestParam(required = false) String difficulty,
            @RequestParam int quantity,
            @RequestParam String fileType,
            @RequestParam String template,
            @RequestParam(required = false) String title) {
        
        System.out.println("Received request to generate paper:");
        System.out.println("  Subject: " + subject);
        System.out.println("  Grade: " + grade);
        System.out.println("  Question Type: " + questionType);
        System.out.println("  Difficulty: " + (difficulty != null ? difficulty : "N/A"));
        System.out.println("  Quantity: " + quantity);
        System.out.println("  File Type: " + fileType);
        System.out.println("  Template: " + template);
        System.out.println("  Title: " + (title != null ? title : "N/A"));
        try {
            // 查询符合条件的题目
            List<Question> questions = questionService.findQuestionsByConditions(
                    subject, grade, questionType.split(","), difficulty, quantity);
            
            if (questions.isEmpty()) {
                System.out.println("No questions found for the given criteria.");
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "未找到符合条件的题目，请尝试修改筛选条件或增加题目数量。");
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .contentType(MediaType.APPLICATION_JSON) // Ensure JSON content type for error
                    .body(errorResponse);
            }
            System.out.println("Successfully retrieved " + questions.size() + " questions.");

            
            // 确保标题不为空
            if (title == null || title.isEmpty()) {
                title = subject + grade + "练习题";
                System.out.println("Generated default title: " + title);
            }
            
            // 根据文件类型生成相应格式的试卷
            byte[] content;
            String contentType;
            String filename;
            
            switch (fileType.toLowerCase()) {
                case "html":
                    String htmlString = paperGenerateService.generateHtml(questions, template, title, subject, grade);
                    content = htmlString.getBytes("UTF-8");
                    contentType = MediaType.TEXT_HTML_VALUE + ";charset=UTF-8"; // Specify charset
                    filename = title + ".html";
                    System.out.println("Generated HTML content. Size: " + content.length + " bytes.");
                    break;
                    // content = paperGenerateService.generateHtml(questions, template, title, subject, grade).getBytes("UTF-8");
                    // contentType = MediaType.TEXT_HTML_VALUE;
                    // filename = title + ".html";
                    // break;
                    
                case "word":
                    content = paperGenerateService.generateWord(questions, template, title, subject, grade);
                    contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
                    filename = title + ".docx";
                    System.out.println("Generated Word content. Size: " + content.length + " bytes.");
                    break;
                    // content = paperGenerateService.generateWord(questions, template, title, subject, grade);
                    // contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
                    // filename = title + ".docx";
                    // break;
                    
                case "pdf":
                    content = paperGenerateService.generatePdf(questions, template, title, subject, grade);
                    contentType = MediaType.APPLICATION_PDF_VALUE;
                    filename = title + ".pdf";
                    System.out.println("Generated PDF content. Size: " + content.length + " bytes.");
                    break;
                    // content = paperGenerateService.generatePdf(questions, template, title, subject, grade);
                    // contentType = MediaType.APPLICATION_PDF_VALUE;
                    // filename = title + ".pdf";
                    // break;
                    
                default:
                    System.out.println("Unsupported file type requested: " + fileType);
                    Map<String, String> badRequestResponse = new HashMap<>();
                    badRequestResponse.put("message", "不支持的文件类型: " + fileType);
                    return ResponseEntity.badRequest()
                            .contentType(MediaType.APPLICATION_JSON) // Ensure JSON content type for error
                            .body(badRequestResponse);
                    // return ResponseEntity.badRequest().body(Map.of("message", "不支持的文件类型"));
            }
            
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));
            headers.setCacheControl("no-cache, no-store, must-revalidate"); // Stronger cache control
            headers.setPragma("no-cache");
            headers.setExpires(0);
            // headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
            if (!fileType.equalsIgnoreCase("html")) {
                headers.setContentDispositionFormData("attachment", filename);
                System.out.println("Set Content-Disposition for download: " + filename);
            }else {
                System.out.println("Returning HTML for inline display.");
            }
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(content);
            
        } catch (Exception e) {
            System.err.println("Error generating paper: " + e.getMessage());
            e.printStackTrace();

            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "生成试卷失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON) // Ensure JSON content type for error
                    .body(errorResponse);
        }
    }
}