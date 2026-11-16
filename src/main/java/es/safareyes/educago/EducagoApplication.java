package es.safareyes.educago;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EducagoApplication {

    public static void main(String[] args) {
        SpringApplication.run(EducagoApplication.class, args);
    }

}
