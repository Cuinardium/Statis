
package ar.edu.itba.pf.statis.testsupport;

import ar.edu.itba.pf.statis.testsupport.config.MockOAuth2ServerInitializer;
import ar.edu.itba.pf.statis.testsupport.config.PostgresContainerConfig;
import ar.edu.itba.pf.statis.testsupport.util.TestScenarioFactory;
import ar.edu.itba.pf.statis.testsupport.util.TokenHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(PostgresContainerConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@ContextConfiguration(initializers = {MockOAuth2ServerInitializer.class})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class IntegrationTestBase {

    @Autowired protected TokenHelper tokenHelper;
    @Autowired protected TestScenarioFactory factory;
    @Autowired protected TestRestTemplate restTemplate;


    @BeforeEach
    void clearDatabase() {
        factory.reset();
    }

}
