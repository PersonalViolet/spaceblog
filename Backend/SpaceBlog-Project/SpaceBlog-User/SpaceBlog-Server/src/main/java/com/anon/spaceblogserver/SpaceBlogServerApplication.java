package com.anon.spaceblogserver;

import org.dromara.x.file.storage.spring.EnableFileStorage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication(scanBasePackages = {
        "com.anon.spaceblogserver",
        "com.anon.framework",
        "com.anon.common"
})
@EnableTransactionManagement
@EnableFileStorage
@EnableScheduling
@EnableAspectJAutoProxy(exposeProxy = true)
@EnableAsync
public class SpaceBlogServerApplication {

    public static void main(String[] args) {
        String version = System.getProperty("java.version");
        System.out.println("Java Version: " + version);
        SpringApplication.run(SpaceBlogServerApplication.class, args);
    }

}
