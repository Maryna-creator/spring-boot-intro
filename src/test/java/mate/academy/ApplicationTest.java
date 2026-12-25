package mate.academy;

import mate.academy.config.CustomMySqlContainer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ApplicationTest {

    static {
        CustomMySqlContainer.getInstance();
    }

    @Test
    void contextLoads() {
    }
}