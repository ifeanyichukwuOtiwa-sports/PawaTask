package iwo.wintech.pawatask.starter;

import iwo.wintech.pawatask.config.PawaTaskApplicationConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

import java.time.ZoneOffset;
import java.util.TimeZone;

@SpringBootApplication
@Import(PawaTaskApplicationConfig.class)
public class PawaTaskApplication {
    private PawaTaskApplication() {}


    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone(ZoneOffset.UTC));
        SpringApplication.run(PawaTaskApplication.class, args);
    }

}
