package org.example.dulypaiddemo;

import ch.qos.logback.classic.Logger;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class DulypaidDempApplication {

    public static void main(String[] args) {
        Logger log = (Logger) org.slf4j.LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
//        log.info("jackson-databind: {}",
//                ObjectMapper.class
//                .getPackage().getImplementationVersion());
//        log.info("jackson-core: {}", JsonFactory.class
//                .getPackage().getImplementationVersion());
        SpringApplication.run(DulypaidDempApplication.class, args);
    }

}
