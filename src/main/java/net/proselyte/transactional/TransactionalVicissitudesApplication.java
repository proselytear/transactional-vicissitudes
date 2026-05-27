package net.proselyte.transactional;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class TransactionalVicissitudesApplication {

    public static void main(String[] args) {
        SpringApplication.run(TransactionalVicissitudesApplication.class, args);
    }
}
