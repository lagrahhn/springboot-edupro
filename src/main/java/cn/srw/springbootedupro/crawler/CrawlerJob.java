package cn.srw.springbootedupro.crawler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;
import us.codecraft.webmagic.Spider;

@Slf4j
@Component
@RequiredArgsConstructor
public class CrawlerJob extends QuartzJobBean {

    private final ZujuanProcessor zujuanProcessor;

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        log.info("Starting crawler job...");
        
        // 初始URL
        String startUrl = "https://zujuan.xkw.com/czyy/zj195864/qt1205o2p1";
        
        // 启动爬虫
        try {
            Spider.create(zujuanProcessor)
                    .addUrl(startUrl)
                    .thread(1)  // 使用单线程避免IP被封
                    .run();
            
            log.info("Crawler job completed successfully");

            // 暂停 1 分钟
            Thread.sleep(60000); // 60000 毫秒 = 1 分钟
        } catch (Exception e) {
            log.error("Error during crawling: ", e);
            throw new JobExecutionException(e);
        }
    }
}
