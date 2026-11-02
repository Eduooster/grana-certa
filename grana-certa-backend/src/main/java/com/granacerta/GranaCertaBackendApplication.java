package com.granacerta;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GranaCertaBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(GranaCertaBackendApplication.class, args);
    }

}
