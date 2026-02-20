package iwo.wintech.todo;

import iwo.wintech.todo.starter.PawaTaskApplication;
import org.springframework.boot.SpringApplication;

public class TestPawaTaskApplication {

    public static void main(String[] args) {
        SpringApplication.from(PawaTaskApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
