package yjj.trade.yjjtradeos;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 启动类
 */
@SpringBootApplication
@MapperScan("yjj.trade.yjjtradeos.mapper")
@ServletComponentScan  // 扫描 Servlet 组件（Filter, Servlet, Listener）
@EnableScheduling  // 启用定时任务
public class YjjtradeOsApplication {

    public static void main(String[] args) {
        SpringApplication.run(YjjtradeOsApplication.class, args);
        System.out.println("========================================");
        System.out.println("看书来校园二手书籍交易系统启动成功！");
        System.out.println("========================================");
    }
}
