package ar.edu.itba.pf.statis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class StatisApplication {

    public static void main(String[] args) {
        SpringApplication.run(StatisApplication.class, args);
    }
}
