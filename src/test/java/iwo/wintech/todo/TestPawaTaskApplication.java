package iwo.wintech.todo;

import iwo.wintech.pawatask.starter.PawaTaskApplication;
import org.springframework.boot.SpringApplication;

public class TestPawaTaskApplication {

    static void main(String[] args) {
        SpringApplication.from(PawaTaskApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
