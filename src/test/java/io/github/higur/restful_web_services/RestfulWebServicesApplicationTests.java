package io.github.higur.restful_web_services;

import io.github.higur.restful_web_services.config.TestcontainersConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfig.class)
class RestfulWebServicesApplicationTests {

    @Test
    void contextLoads() {
    }

}
