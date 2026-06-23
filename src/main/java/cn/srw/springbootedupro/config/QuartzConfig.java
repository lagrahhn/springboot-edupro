package cn.srw.springbootedupro.config;

import cn.srw.springbootedupro.crawler.CrawlerJob;
import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.quartz.TriggerBuilder;

/**
 * 定时任务配置类
 * 注意：现在爬虫任务已改为通过网页界面手动触发，不再使用定时任务
 */
@Configuration
@Deprecated
public class QuartzConfig {

    /**
     * 爬虫任务详情配置
     * 此配置已被禁用，改为通过网页界面手动触发
     */
    /*
    @Bean
    public JobDetail crawlerJobDetail() {
        return JobBuilder.newJob(CrawlerJob.class)
                .withIdentity("crawlerJob")
                .storeDurably()
                .build();
    }
    */

    /**
     * 爬虫任务触发器配置
     * 此配置已被禁用，改为通过网页界面手动触发
     */
    /*
    @Bean
    public Trigger crawlerJobTrigger() {
        // 设置在2025年5月24日早上9点执行
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(2025, java.util.Calendar.MAY, 24, 8, 0, 0);
        
        TriggerBuilder<SimpleTrigger> triggerBuilder = TriggerBuilder.newTrigger()
                .forJob(crawlerJobDetail())
                .withIdentity("crawlerTrigger")
                .startAt(calendar.getTime()) // 设置指定的启动时间
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withRepeatCount(0) // 不重复
                        .withIntervalInSeconds(1)); // 可选，设置为1秒后结束

        return triggerBuilder.build();
    }
    */
}