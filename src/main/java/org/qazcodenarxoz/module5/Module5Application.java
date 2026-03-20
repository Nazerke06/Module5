package org.qazcodenarxoz.module5;

import org.qazcodenarxoz.module5.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(JwtProperties.class)
public class Module5Application {

    public static void main(String[] args) {
        SpringApplication.run(Module5Application.class, args);
    }

}
