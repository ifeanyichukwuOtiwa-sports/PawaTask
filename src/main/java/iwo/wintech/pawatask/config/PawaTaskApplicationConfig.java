package iwo.wintech.pawatask.config;

import com.github.f4b6a3.uuid.UuidCreator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;
import java.util.function.Supplier;

@ComponentScan(basePackages = {"iwo.wintech.pawatask"})
@Configuration
public class PawaTaskApplicationConfig {

    @Bean("uuidSupplier")
    public Supplier<UUID> uuidSupplier() {
        return UuidCreator::getTimeOrdered;
    }
}
