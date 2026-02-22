package iwo.wintech.pawatask.starter;

import com.redis.testcontainers.RedisContainer;
import iwo.wintech.pawatask.api.PawaTaskRestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.client.RestClient;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {
    @Bean
    public RestClient.Builder restClient() {
        return RestClient.builder();
    }

    @Bean
    @ServiceConnection
    public MySQLContainer mysqlContainer() {
        return new MySQLContainer(DockerImageName.parse("mysql:8.4.8-oracle").asCompatibleSubstituteFor("mysql"));
    }

    @Bean
    @ServiceConnection
    RedisContainer redisContainer() {
        return new RedisContainer(DockerImageName.parse("redis:8.6.0-alpine3.23").asCompatibleSubstituteFor("redis"));
    }

    @Bean
    @Lazy
    public PawaTaskRestClient client(final RestClient.Builder restClient,
                                     @Value("${local.server.port}") final int serverPort) {
        final String baseUrl = "http://localhost:" + serverPort;
        return new PawaTaskRestClient(baseUrl, restClient);
    }

}
