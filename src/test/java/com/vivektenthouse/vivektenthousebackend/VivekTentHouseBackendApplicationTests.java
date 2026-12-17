package com.vivektenthouse.vivektenthousebackend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
// Dummy values only: no Cloudinary call is made by the context-load test.
@TestPropertySource(properties = {
        "cloudinary.cloud-name=test-cloud",
        "cloudinary.api-key=test-key",
        "cloudinary.api-secret=test-secret"
})
class VivekTentHouseBackendApplicationTests {

    @Test
    void contextLoads() {
    }

}
