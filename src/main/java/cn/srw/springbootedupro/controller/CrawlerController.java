package cn.srw.springbootedupro.controller;

import cn.srw.springbootedupro.service.CrawlerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/spider")
@RequiredArgsConstructor
public class CrawlerController {

    private final CrawlerService crawlerService;
    
    /**
     * 显示爬虫控制页面
     */
    @GetMapping
    public String showSpiderPage(Model model) {
        // 获取最新的爬虫进度
        Map<String, Object> progress = crawlerService.getLatestCrawlerProgress();
        model.addAttribute("progress", progress);
        
        List<Map<String, Object>> tasks = crawlerService.getAllCrawlerTasks();
        model.addAttribute("tasks", tasks);
        
        // 获取可用的爬虫配置
        model.addAttribute("configs", crawlerService.getAvailableCrawlerConfigs());
        
        return "spider/index";
    }
    
    /**
     * 启动爬虫任务
     */
    @PostMapping("/start")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> startCrawler() {
        Long taskId = crawlerService.startCrawlerTask();
        return ResponseEntity.ok(Map.of(
                "success", true,
                "taskId", taskId,
                "message", "爬虫任务已启动"
        ));
    }
    
    /**
     * 根据参数启动爬虫任务
     */
    @PostMapping("/start-task")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> startCrawlerTask(
            @RequestParam String header,
            @RequestParam String urlCode,
            @RequestParam String typeCode) {
        log.info("启动自定义爬虫任务: header={}, urlCode={}, typeCode={}", header, urlCode, typeCode);
        Long taskId = crawlerService.startCrawlerTask(header, urlCode, typeCode);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "taskId", taskId,
                "message", "爬虫任务已启动"
        ));
    }
    
    /**
     * 获取爬虫任务状态
     */
    @GetMapping("/status/{taskId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getTaskStatus(@PathVariable Long taskId) {
        String status = crawlerService.getCrawlerTaskStatus(taskId);
        Map<String, Object> progress = crawlerService.getLatestCrawlerProgress();
        
        return ResponseEntity.ok(Map.of(
                "status", status,
                "progress", progress
        ));
    }
    
    /**
     * 获取最新爬虫进度
     */
    @GetMapping("/progress")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getProgress() {
        Map<String, Object> progress = crawlerService.getLatestCrawlerProgress();
        return ResponseEntity.ok(progress);
    }
    
    /**
     * 获取可用的爬虫配置
     */
    @GetMapping("/configs")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getConfigs() {
        List<Map<String, Object>> configs = crawlerService.getAvailableCrawlerConfigs();
        return ResponseEntity.ok(configs);
    }
} 