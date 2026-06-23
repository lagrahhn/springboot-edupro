package cn.srw.springbootedupro.service;

import java.util.List;
import java.util.Map;

public interface CrawlerService {
    /**
     * 启动爬虫任务
     * @return 爬虫任务ID
     */
    Long startCrawlerTask();
    
    /**
     * 根据指定参数启动爬虫任务
     * @param header 科目标识(如czyy, czsx等)
     * @param urlCode 年级标识(如zj195864等)
     * @param typeCode 题型标识(如qt1205等)
     * @return 爬虫任务ID
     */
    Long startCrawlerTask(String header, String urlCode, String typeCode);
    
    /**
     * 获取爬虫任务状态
     * @param taskId 爬虫任务ID
     * @return 任务状态（PROCESSING, COMPLETED, ERROR）
     */
    String getCrawlerTaskStatus(Long taskId);
    
    /**
     * 获取所有爬虫任务记录
     * @return 爬虫任务记录列表
     */
    List<Map<String, Object>> getAllCrawlerTasks();
    
    /**
     * 获取最近的爬虫任务进度
     * @return 进度信息
     */
    Map<String, Object> getLatestCrawlerProgress();
    
    /**
     * 获取所有可用的爬虫配置
     * @return 爬虫配置列表，包含各学科年级题型等
     */
    List<Map<String, Object>> getAvailableCrawlerConfigs();
} 