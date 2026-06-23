package cn.srw.springbootedupro.crawler;

import cn.srw.springbootedupro.entity.CrawlRecord;
import cn.srw.springbootedupro.entity.CrawledQuestion;
import cn.srw.springbootedupro.repository.CrawlRecordRepository;
import cn.srw.springbootedupro.repository.CrawledQuestionRepository;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import us.codecraft.webmagic.Page;
import us.codecraft.webmagic.Site;
import us.codecraft.webmagic.processor.PageProcessor;
import us.codecraft.webmagic.selector.Selectable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class ZujuanProcessor implements PageProcessor {

    private final Site site = Site.me()
            .setRetryTimes(3)
            .setSleepTime(20000)
            .setCharset("UTF-8")
            .setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");

    @Autowired
    private CrawlRecordRepository crawlRecordRepository;

    @Autowired
    private CrawledQuestionRepository crawledQuestionRepository;

    @Override
    public void process(Page page) {
        // 从URL中提取信息
        String url = page.getUrl().toString();
        CrawlerUrlInfo urlInfo = parseUrl(url);

        if(urlInfo.getPageNum() > 1000){
            log.info("总页数超过1000，停止爬取");
            updateCrawlRecordStatus(urlInfo, url, 0, "COMPLETED");
            page.setSkip(true);
            return;
        }
        
        // 提取题目
        List<Selectable> questionNodes = page.getHtml().css("div.tk-quest-item.quesroot").nodes();
        
        if (questionNodes.isEmpty()) {
            log.info("No more questions found at {}, stopping crawl", url);
            // 更新爬取记录状态为完成
            updateCrawlRecordStatus(urlInfo, url, questionNodes.size(), "COMPLETED");
            // 将下一页添加到目标URL
            page.setSkip(true);
            return;
        }
        
        List<CrawledQuestion> questions = new ArrayList<>();
        
        for (int i = 0; i < questionNodes.size(); i++) {
            Selectable node = questionNodes.get(i);
            String questionId = node.css("div.tk-quest-item", "questionid").toString();
            
            // 获取题目内容
            String questionHtml = node.css("div.exam-item__cnt").toString();
            
            // 提取选项表HTML
            String optionsTableHtml = extractOptionsTableHtml(questionHtml);
            
            // 清理HTML标签后的题目内容
            String questionContent = cleanHtml(questionHtml);
            
            // 提取难度级别
            String difficultyLevel = extractDifficultyLevel(node);
            
            // 提取知识点
            String knowledgePoints = extractKnowledgePoints(node);
            
            CrawledQuestion question = new CrawledQuestion();
            question.setOriginalId(questionId);
            question.setQuestionContent(questionContent);
            question.setOptionsContent(optionsTableHtml); // 保存原始选项HTML
            question.setSubject(urlInfo.getSubject());
            question.setGrade(urlInfo.getGrade());
            question.setQuestionType(urlInfo.getQuestionType());
            question.setPageNum(urlInfo.getPageNum());
            question.setQuestionNum(i + 1);
            question.setCrawlRecordId(getCrawlRecordId(urlInfo));
            
            // 设置新增字段
            question.setDifficultyLevel(difficultyLevel);
            question.setKnowledgePoints(knowledgePoints);
            
            questions.add(question);
        }
        
        // 保存题目
        crawledQuestionRepository.saveAll(questions);
        
        // 更新爬取记录
        updateCrawlRecordStatus(urlInfo, url, questionNodes.size(), "PROCESSING");
        
        // 添加下一页
        int nextPage = urlInfo.getPageNum() + 1;
        String nextUrl = generateNextPageUrl(url, nextPage);
        page.addTargetRequest(nextUrl);
        
        // 添加额外的延迟，确保两个页面之间有足够的时间间隔
        try {
            log.info("等待20秒后爬取下一页...");
            Thread.sleep(20000); // 20秒延迟
        } catch (InterruptedException e) {
            log.error("页面处理延迟被中断", e);
            Thread.currentThread().interrupt();
        }
    }

    // 提取难度级别
    private String extractDifficultyLevel(Selectable node) {
        // 查找难度信息，格式如：较易(0.85)
        String difficultyText = node.css("span.addi-info span.info-cnt", "text").all().stream()
                .filter(text -> text.contains("易") || text.contains("难"))
                .findFirst().orElse("");
        
        // 提取括号中的数字
        Pattern pattern = Pattern.compile("\\((\\d+\\.\\d+)\\)");
        Matcher matcher = pattern.matcher(difficultyText);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }
    
    // 提取知识点
    private String extractKnowledgePoints(Selectable node) {
        List<String> knowledgeItems = node.css("a.knowledge-item", "text").all();
        if (knowledgeItems.isEmpty()) {
            return "";
        }
        return String.join(",", knowledgeItems);
    }

    @Override
    public Site getSite() {
        return site;
    }
    
    // 提取选项表HTML
    private String extractOptionsTableHtml(String html) {
        Pattern pattern = Pattern.compile("<table[^>]*>(.*?)</table>", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(html);
        if (matcher.find()) {
            return matcher.group(0); // 返回整个table标签及其内容
        }
        return "";
    }
    
    // 解析URL，提取科目、年级、题型和页码
    private CrawlerUrlInfo parseUrl(String url) {
        // 例如：https://zujuan.xkw.com/czyy/zj195864/qt1205o2p1
        Pattern pattern = Pattern.compile("https://zujuan\\.xkw\\.com/(\\w+)/(\\w+)/(\\w+)o2p(\\d+)");
        Matcher matcher = pattern.matcher(url);
        
        CrawlerUrlInfo info = new CrawlerUrlInfo();
        if (matcher.find()) {
            info.setSubject(getSubjectName(matcher.group(1)));
            info.setGrade(getGradeName(matcher.group(2)));
            info.setQuestionType(getQuestionTypeName(matcher.group(1), matcher.group(3)));
            info.setPageNum(Integer.parseInt(matcher.group(4)));
        }
        return info;
    }
    
    // 获取科目名称
    private String getSubjectName(String code) {
        switch (code) {
            case "czyy": return "初中英语";
            case "czsx": return "初中数学";
            case "czyw": return "初中语文";
            // 可以添加更多科目映射
            default: return code;
        }
    }
    
    // 获取年级名称
    private String getGradeName(String code) {
        if (code.equals("zj195864")) {
            return "七年级上";
        } else if (code.equals("zj211911")) {
            return "七年级下";
        } else if (code.equals("zj195860")) {
            return "七年级上";
        } else if (code.equals("zj212428")) {
            return "七年级下";
        } else if (code.equals("zj195859")) {
            return "七年级上";
        } else if (code.equals("zj214061")) {
            return "七年级下";
        }
        return code;
    }
    
    // 获取题型名称
    private String getQuestionTypeName(String subject, String code) {
        // 英语题型
        if (subject.equals("czyy")) {
            if (code.equals("qt1205")) return "单项选择";
            if (code.equals("qt1214")) return "完形填空";
            if (code.equals("qt1228")) return "语法选择";
            if (code.equals("qt1215")) return "阅读理解";
            if (code.equals("qt1216")) return "任务型阅读";
            if (code.equals("qt1213")) return "短文填空";
            if (code.equals("qt1210")) return "选词填空";
            if (code.equals("qt1211")) return "补全对话";
        }
        // 数学题型
        else if (subject.equals("czsx")) {
            if (code.equals("qt1101")) return "选择题";
            if (code.equals("qt1104")) return "多选题";
            if (code.equals("qt1102")) return "填空题";
            if (code.equals("qt1103")) return "解答题";
            if (code.equals("qt1105")) return "判断题";
        }
        // 语文题型
        else if (subject.equals("czyw")) {
            if (code.equals("qt1001")) return "选择题";
            if (code.equals("qt1014")) return "填空题";
            if (code.equals("qt1002")) return "字词书写";
            if (code.equals("qt1013")) return "基础知识综合";
            if (code.equals("qt1005")) return "名句名篇默写";
            if (code.equals("qt1007")) return "语言表达";
            if (code.equals("qt1009")) return "综合性学习";
            if (code.equals("qt1003")) return "现代文阅读";
            if (code.equals("qt1004")) return "文言文阅读";
            if (code.equals("qt1006")) return "诗歌鉴赏";
            if (code.equals("qt1008")) return "名著阅读";
            if (code.equals("qt1010")) return "作文";
            if (code.equals("qt1015")) return "翻译";
        }
        return code;
    }
    
    // 清理HTML标签
    private String cleanHtml(String html) {
        return html.replaceAll("<.*?>", " ").trim().replaceAll("\\s+", " ");
    }
    
    // 生成下一页URL
    private String generateNextPageUrl(String currentUrl, int nextPage) {
        return currentUrl.replaceAll("p\\d+$", "p" + nextPage);
    }
    
    // 获取爬取记录ID
    private Long getCrawlRecordId(CrawlerUrlInfo urlInfo) {
        // 检查是否已有相同科目、年级、题型的爬取记录
        CrawlRecord record = crawlRecordRepository.findBySubjectAndGradeAndQuestionTypeAndStatus(
                urlInfo.getSubject(),
                urlInfo.getGrade(),
                urlInfo.getQuestionType(),
                "PROCESSING"
        );
        
        if (record == null) {
            // 创建新记录
            record = new CrawlRecord();
            record.setSubject(urlInfo.getSubject());
            record.setGrade(urlInfo.getGrade());
            record.setQuestionType(urlInfo.getQuestionType());
            record.setStatus("PROCESSING");
            record.setStartTime(LocalDateTime.now());
            record.setCurrentPage(1);
            record.setTotalPages(1); // 初始设为1，后续更新
            
            // 设置初始URL
            String baseUrl = "https://zujuan.xkw.com";
            record.setUrl(baseUrl + "/" + urlInfo.getSubject() + "/" + urlInfo.getGrade() + "/" + urlInfo.getQuestionType() + "o2p1");
            
            return crawlRecordRepository.save(record).getId();
        }
        
        return record.getId();
    }
    
    // 更新爬取记录状态
    private void updateCrawlRecordStatus(CrawlerUrlInfo urlInfo, String url, int questionCount, String status) {
        CrawlRecord record = crawlRecordRepository.findBySubjectAndGradeAndQuestionTypeAndStatus(
                urlInfo.getSubject(),
                urlInfo.getGrade(),
                urlInfo.getQuestionType(),
                "PROCESSING"
        );
        
        if (record != null) {
            record.setUrl(url);
            record.setCurrentPage(urlInfo.getPageNum());
            
            if (status.equals("COMPLETED")) {
                record.setStatus("COMPLETED");
                record.setEndTime(LocalDateTime.now());
                record.setTotalPages(urlInfo.getPageNum());
            } else {
                // 更新总页数为当前已知的最大页数
                if (urlInfo.getPageNum() > record.getTotalPages()) {
                    record.setTotalPages(urlInfo.getPageNum());
                }
            }
            
            crawlRecordRepository.save(record);
        }
    }
    
    @Data
    private static class CrawlerUrlInfo {
        private String subject;
        private String grade;
        private String questionType;
        private int pageNum;
    }
}