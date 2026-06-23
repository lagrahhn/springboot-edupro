package cn.srw.springbootedupro.service.impl;

import cn.srw.springbootedupro.crawler.ZujuanProcessor;
import cn.srw.springbootedupro.entity.CrawlRecord;
import cn.srw.springbootedupro.repository.CrawlRecordRepository;
import cn.srw.springbootedupro.service.CrawlerService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import us.codecraft.webmagic.Spider;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrawlerServiceImpl implements CrawlerService {

    private final ZujuanProcessor zujuanProcessor;
    private final CrawlRecordRepository crawlRecordRepository;
    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;
    
    // 爬虫任务实例
    private Spider spiderInstance;
    
    @Override
    public Long startCrawlerTask() {
        // 默认爬取初中英语七年级上单选题
        return startCrawlerTask("czyy", "zj195864", "qt1205");
    }
    
    @Override
    public Long startCrawlerTask(String header, String urlCode, String typeCode) {
        log.info("开始爬虫任务... header={}, urlCode={}, typeCode={}", header, urlCode, typeCode);
        
        // 获取科目、年级、题型信息
        String subject = getSubjectName(header);
        String grade = getGradeName(urlCode);
        String questionType = getQuestionTypeName(header, typeCode);
        
        // 检查是否已有相同科目、年级、题型的正在进行的爬取任务
        CrawlRecord existingRecord = crawlRecordRepository.findBySubjectAndGradeAndQuestionTypeAndStatus(
                subject, grade, questionType, "PROCESSING");
        
        if (existingRecord != null) {
            log.info("已存在进行中的相同爬取任务，返回该任务ID: {}", existingRecord.getId());
            return existingRecord.getId();
        }
        
        // 创建爬虫记录
        CrawlRecord record = new CrawlRecord();
        record.setSubject(subject);
        record.setGrade(grade);
        record.setQuestionType(questionType);
        record.setStatus("PROCESSING");
        record.setStartTime(LocalDateTime.now());
        record.setCurrentPage(1);
        record.setTotalPages(1);
        
        // 设置初始URL
        String baseUrl = "https://zujuan.xkw.com";
        String startUrl = baseUrl + "/" + header + "/" + urlCode + "/" + typeCode + "o2p1";
        record.setUrl(startUrl);
        
        // 保存记录并获取ID
        Long recordId = crawlRecordRepository.save(record).getId();
        
        // 启动爬虫线程
        new Thread(() -> {
            try {
                // 创建并启动爬虫
                spiderInstance = Spider.create(zujuanProcessor)
                        .addUrl(startUrl)
                        .thread(1);  // 使用单线程避免IP被封
                
                spiderInstance.run();
                
                log.info("爬虫任务完成");
            } catch (Exception e) {
                log.error("爬虫过程中出错: ", e);
                // 更新记录状态为错误
                updateRecordStatus(recordId, "ERROR");
            }
        }).start();
        
        return recordId;
    }

    /**
     * 获取爬虫任务状态
     * @param taskId 任务ID
     * @return 任务状态
     */
    @Override
    public String getCrawlerTaskStatus(Long taskId) {
        Optional<CrawlRecord> recordOpt = crawlRecordRepository.findById(taskId);
        return recordOpt.map(CrawlRecord::getStatus).orElse("NOT_FOUND");
    }

    /**
     * 获取所有爬虫任务
     * @return 所有爬虫任务
     */
    @Override
    public List<Map<String, Object>> getAllCrawlerTasks() {
        List<CrawlRecord> records = crawlRecordRepository.findAll();
        return records.stream()
                .map(this::convertToDto)
                .toList();
    }

    /**
     * 获取最新爬虫进度
     * @return 最新爬虫进度
     */ 
    @Override
    public Map<String, Object> getLatestCrawlerProgress() {
        // 查找所有状态为PROCESSING的记录
        List<CrawlRecord> processingRecords = crawlRecordRepository.findAll().stream()
                .filter(record -> "PROCESSING".equals(record.getStatus()))
                .toList();
        
        if (!processingRecords.isEmpty()) {
            // 返回最近更新的进行中任务
            return processingRecords.stream()
                    .sorted((r1, r2) -> r2.getUpdatedAt().compareTo(r1.getUpdatedAt()))
                    .findFirst()
                    .map(this::convertToDto)
                    .orElse(null);
        }
        
        // 如果没有进行中的任务，则查找最新的已完成任务
        List<CrawlRecord> records = crawlRecordRepository.findAll();
        return records.stream()
                .sorted((r1, r2) -> r2.getUpdatedAt().compareTo(r1.getUpdatedAt()))
                .findFirst()
                .map(this::convertToDto)
                .orElse(null);
    }
    
    /**
     * 获取可用的爬虫配置
     * @return 可用的爬虫配置
     */
    @Override
    public List<Map<String, Object>> getAvailableCrawlerConfigs() {
        List<Map<String, Object>> configs = new ArrayList<>();
        
        try {
            // 读取数学配置
            Map<String, Object> mathConfig = loadSubjectConfig("static/spider/数学.json", "数学");
            if (mathConfig != null) {
                configs.add(mathConfig);
            }
            
            // 读取英语配置
            Map<String, Object> englishConfig = loadSubjectConfig("static/spider/英语.json", "英语");
            if (englishConfig != null) {
                configs.add(englishConfig);
            }
            
            // 读取语文配置
            Map<String, Object> chineseConfig = loadSubjectConfig("static/spider/语文.json", "语文");
            if (chineseConfig != null) {
                configs.add(chineseConfig);
            }
        } catch (Exception e) {
            log.error("加载爬虫配置失败", e);
        }
        
        return configs;
    }
    
    /**
     * 加载学科配置
     * @param resourcePath 配置文件路径
     * @param subjectName 学科名称
     * @return 学科配置
     */
    // 加载学科配置
    private Map<String, Object> loadSubjectConfig(String resourcePath, String subjectName) {
        try {
            Resource resource = resourceLoader.getResource("classpath:" + resourcePath);
            try (InputStream is = resource.getInputStream()) {
                JsonNode rootNode = objectMapper.readTree(is);
                
                Map<String, Object> config = new HashMap<>();
                config.put("name", subjectName);
                config.put("header", rootNode.get("header").asText());
                config.put("title", rootNode.get("title").asText());
                
                // 处理年级URL
                List<Map<String, String>> grades = new ArrayList<>();
                JsonNode urlNode = rootNode.get("url");
                if (urlNode.isArray() && urlNode.size() > 0) {
                    JsonNode gradeNode = urlNode.get(0);
                    gradeNode.fields().forEachRemaining(entry -> {
                        Map<String, String> grade = new HashMap<>();
                        grade.put("name", entry.getKey());
                        grade.put("code", entry.getValue().asText());
                        grades.add(grade);
                    });
                }
                config.put("grades", grades);
                
                // 处理题型
                List<Map<String, String>> types = new ArrayList<>();
                JsonNode typeNode = rootNode.get("type");
                if (typeNode.isArray()) {
                    for (JsonNode node : typeNode) {
                        node.fields().forEachRemaining(entry -> {
                            Map<String, String> type = new HashMap<>();
                            type.put("name", entry.getKey());
                            type.put("code", entry.getValue().asText());
                            types.add(type);
                        });
                    }
                }
                config.put("types", types);
                
                return config;
            }
        } catch (IOException e) {
            log.error("读取配置文件{}失败", resourcePath, e);
            return null;
        }
    }
    
    // 更新记录状态
    private void updateRecordStatus(Long recordId, String status) {
        Optional<CrawlRecord> recordOpt = crawlRecordRepository.findById(recordId);
        if (recordOpt.isPresent()) {
            CrawlRecord record = recordOpt.get();
            record.setStatus(status);
            if ("COMPLETED".equals(status) || "ERROR".equals(status)) {
                record.setEndTime(LocalDateTime.now());
            }
            crawlRecordRepository.save(record);
        }
    }
    
    // 将实体转换为DTO
    private Map<String, Object> convertToDto(CrawlRecord record) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", record.getId());
        dto.put("subject", record.getSubject());
        dto.put("grade", record.getGrade());
        dto.put("questionType", record.getQuestionType());
        dto.put("currentPage", record.getCurrentPage());
        dto.put("totalPages", record.getTotalPages());
        dto.put("status", record.getStatus());
        dto.put("startTime", record.getStartTime());
        dto.put("endTime", record.getEndTime());
        dto.put("createdAt", record.getCreatedAt());
        dto.put("updatedAt", record.getUpdatedAt());
        
        // 计算进度百分比
        if (record.getTotalPages() > 0) {
            int progressPercent = (int) (((double) record.getCurrentPage() / record.getTotalPages()) * 100);
            dto.put("progressPercent", Math.min(progressPercent, 100));
        } else {
            dto.put("progressPercent", 0);
        }
        
        return dto;
    }
    
    // 获取科目名称
    private String getSubjectName(String header) {
        switch (header) {
            case "czyy": return "初中英语";
            case "czsx": return "初中数学";
            case "czyw": return "初中语文";
            default: return header;
        }
    }
    
    // 获取年级名称
    private String getGradeName(String urlCode) {
        switch (urlCode) {
            case "zj195864": return "七年级上";
            case "zj211911": return "七年级下";
            case "zj195860": return "七年级上";
            case "zj212428": return "七年级下";
            case "zj195859": return "七年级上";
            case "zj214061": return "七年级下";
            default: return urlCode;
        }
    }
    
    // 获取题型名称
    private String getQuestionTypeName(String header, String typeCode) {
        System.out.println("header: " + header);
        // 英语题型
        if ("czyy".equals(header)) {
            switch (typeCode) {
                case "qt1205o2": return "单项选择";
                case "qt1214o2": return "完形填空";
                case "qt1228o2": return "语法选择";
                case "qt1215o2": return "阅读理解";
                case "qt1216o2": return "任务型阅读";
                case "qt1213o2": return "短文填空";
                case "qt1210o2": return "选词填空";
                case "qt1211o2": return "补全对话";
                default: return typeCode;
            }
        }
        // 数学题型
        else if ("czsx".equals(header)) {
            switch (typeCode) {
                case "qt1101o2": return "选择题";
                case "qt1104o2": return "多选题";
                case "qt1102o2": return "填空题";
                case "qt1103o2": return "解答题";
                case "qt1105o2": return "判断题";
                default: return typeCode;
            }
        }
        // 语文题型
        else if ("czyw".equals(header)) {
            switch (typeCode) {
                case "qt1001o2": return "选择题";
                case "qt1014o2": return "填空题";
                case "qt1002o2": return "字词书写";
                case "qt1013o2": return "基础知识综合";
                case "qt1005o2": return "名句名篇默写";
                case "qt1007o2": return "语言表达";
                case "qt1009o2": return "综合性学习";
                case "qt1003o2": return "现代文阅读";
                case "qt1004o2": return "文言文阅读";
                case "qt1006o2": return "诗歌鉴赏";
                case "qt1008o2": return "名著阅读";
                case "qt1010o2": return "作文";
                case "qt1015o2": return "翻译";
                default: return typeCode;
            }
        }
        return typeCode;
    }
} 