package com.study.batch_partice.customer;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Exercises the customer HTTP API using an isolated in-memory database.
 */
@SpringBootTest(properties = {
	// Keep integration tests separate from the persistent local H2 database.
	"spring.datasource.url=jdbc:h2:mem:customer-api;MODE=Oracle;DB_CLOSE_DELAY=-1"
})
@AutoConfigureMockMvc
class CustomerApiIntegrationTest {

	private static final String CUSTOMERS_URL = "/api/v1/customers";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void createsAndReadsCustomer() throws Exception {
		String customerNo = newCustomerNo();
		String requestBody = """
			{
			  "customerNo": "%s",
			  "customerName": "API Test Customer",
			  "birthDate": "1995-02-01",
			  "phoneNo": "010-1234-5678"
			}
			""".formatted(customerNo);

		MvcResult result = mockMvc.perform(post(CUSTOMERS_URL)
				.contentType("application/json")
				.content(requestBody))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.customerNo").value(customerNo))
			.andExpect(jsonPath("$.status").value("ACTIVE"))
			.andReturn();

		String location = result.getResponse().getHeader("Location");
		assertNotNull(location);

		mockMvc.perform(get(location))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.customerNo").value(customerNo))
			.andExpect(jsonPath("$.customerName").value("API Test Customer"));
	}

	@Test
	void returnsConflictForDuplicateCustomerNumber() throws Exception {
		String customerNo = newCustomerNo();
		String requestBody = requestBody(customerNo, "1995-02-01");

		mockMvc.perform(post(CUSTOMERS_URL)
				.contentType("application/json")
				.content(requestBody))
			.andExpect(status().isCreated());

		mockMvc.perform(post(CUSTOMERS_URL)
				.contentType("application/json")
				.content(requestBody))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void rejectsFutureBirthDate() throws Exception {
		mockMvc.perform(post(CUSTOMERS_URL)
				.contentType("application/json")
				.content(requestBody(newCustomerNo(), "2099-01-01")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.errors").isArray());
	}

	@Test
	void returnsNotFoundForUnknownCustomer() throws Exception {
		mockMvc.perform(get(CUSTOMERS_URL + "/999999999"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404));
	}

	private String requestBody(String customerNo, String birthDate) {
		return """
			{
			  "customerNo": "%s",
			  "customerName": "API Test Customer",
			  "birthDate": "%s",
			  "phoneNo": "010-1234-5678"
			}
			""".formatted(customerNo, birthDate);
	}

	private String newCustomerNo() {
		return "T-" + UUID.randomUUID().toString().substring(0, 20);
	}
}
