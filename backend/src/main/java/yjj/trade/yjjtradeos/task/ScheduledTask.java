package yjj.trade.yjjtradeos.task;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import yjj.trade.yjjtradeos.service.EmailCodeService;

/**
 * 定时任务
 */
@Slf4j
@Component
public class ScheduledTask {

    @Autowired
    private EmailCodeService emailCodeService;

    /**
     * 清理过期验证码
     * 每小时执行一次
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void cleanExpiredEmailCodes() {
        log.info("开始执行定时任务：清理过期验证码");
        try {
            emailCodeService.cleanExpiredCodes();
            log.info("定时任务执行完成：清理过期验证码");
        } catch (Exception e) {
            log.error("定时任务执行失败：清理过期验证码，错误：{}", e.getMessage(), e);
        }
    }
}
