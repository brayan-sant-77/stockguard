package br.com.stockguard;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "app.security.enabled=true",
        "app.security.username=test-user",
        "app.security.password=test-password"
})
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldProtectApiAndAcceptConfiguredBasicCredentials() throws Exception {
        mockMvc.perform(get("/reports/stock-summary"))
                .andExpect(status().isUnauthorized());

        String encodedCredentials = Base64.getEncoder().encodeToString(
                "test-user:test-password".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(get("/reports/stock-summary")
                        .header("Authorization", "Basic " + encodedCredentials))
                .andExpect(status().isOk());
    }
}
