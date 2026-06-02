package org.yu.ai;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;

/**
 * AI模块
 *
 * @author ruoyi
 */
@EnableDubbo
@SpringBootApplication
public class AiApplication {
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(AiApplication.class);
        application.setApplicationStartup(new BufferingApplicationStartup(2048));
        application.run(args);
        System.out.println("\n"+
            "*****************************************************\n"+
            "*                    AI模块启动成功                   *\n"+
            "*****************************************************\n");
    }
}
