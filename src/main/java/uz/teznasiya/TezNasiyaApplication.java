package uz.teznasiya;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TezNasiyaApplication {

    public static void main(String[] args) {
        SpringApplication.run(TezNasiyaApplication.class, args);
    }

}
