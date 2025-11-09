package com.intern.instrument_service_backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "spring.flyway.mixed=true")
class InstrumentServiceBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
