package com.study.batch_partice.product;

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

@SpringBootTest
@AutoConfigureMockMvc
class ProductApiIntegrationTest {

	private static final String PRODUCTS_URL = "/api/v1/products";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void createsAndReadsProductAndRule() throws Exception {
		String productCode = newProductCode();
		MvcResult productResult = mockMvc.perform(post(PRODUCTS_URL)
				.contentType("application/json")
				.content(productRequest(productCode)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.productCode").value(productCode))
			.andExpect(jsonPath("$.productStatus").value("ACTIVE"))
			.andReturn();

		String productLocation = productResult.getResponse().getHeader("Location");
		assertNotNull(productLocation);
		mockMvc.perform(get(productLocation))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.productName").value("API Test Product"));

		MvcResult ruleResult = mockMvc.perform(post(productLocation + "/rules")
				.contentType("application/json")
				.content(productRuleRequest("2026-01-01", null)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.ruleStatus").value("ACTIVE"))
			.andReturn();

		String ruleLocation = ruleResult.getResponse().getHeader("Location");
		assertNotNull(ruleLocation);
		mockMvc.perform(get(ruleLocation))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.minAge").value(18));
		mockMvc.perform(get(productLocation + "/rules"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].productRuleId").exists());
	}

	@Test
	void returnsConflictForDuplicateProductCode() throws Exception {
		String requestBody = productRequest(newProductCode());
		mockMvc.perform(post(PRODUCTS_URL).contentType("application/json").content(requestBody))
			.andExpect(status().isCreated());

		mockMvc.perform(post(PRODUCTS_URL).contentType("application/json").content(requestBody))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void rejectsOverlappingActiveRulePeriods() throws Exception {
		MvcResult productResult = mockMvc.perform(post(PRODUCTS_URL)
				.contentType("application/json")
				.content(productRequest(newProductCode())))
			.andExpect(status().isCreated())
			.andReturn();

		String productLocation = productResult.getResponse().getHeader("Location");
		assertNotNull(productLocation);
		mockMvc.perform(post(productLocation + "/rules")
				.contentType("application/json")
				.content(productRuleRequest("2026-01-01", "2026-12-31")))
			.andExpect(status().isCreated());

		mockMvc.perform(post(productLocation + "/rules")
				.contentType("application/json")
				.content(productRuleRequest("2026-12-31", null)))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void validatesProductRuleRequest() throws Exception {
		MvcResult productResult = mockMvc.perform(post(PRODUCTS_URL)
				.contentType("application/json")
				.content(productRequest(newProductCode())))
			.andExpect(status().isCreated())
			.andReturn();

		String productLocation = productResult.getResponse().getHeader("Location");
		assertNotNull(productLocation);
		mockMvc.perform(post(productLocation + "/rules")
				.contentType("application/json")
				.content(productRuleRequest("2026-01-01", "2025-12-31")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.errors").isArray());
	}

	@Test
	void returnsNotFoundForUnknownProduct() throws Exception {
		mockMvc.perform(get(PRODUCTS_URL + "/999999999"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404));
	}

	private String productRequest(String productCode) {
		return """
			{
			  "productCode": "%s",
			  "productName": "API Test Product"
			}
			""".formatted(productCode);
	}

	private String productRuleRequest(String effectiveFrom, String effectiveTo) {
		String endDate = effectiveTo == null ? "null" : "\"" + effectiveTo + "\"";
		return """
			{
			  "minAge": 18,
			  "maxAge": 65,
			  "minCoverage": 1000000.00,
			  "maxCoverage": 50000000.00,
			  "premiumRate": 1.25000000,
			  "effectiveFrom": "%s",
			  "effectiveTo": %s
			}
			""".formatted(effectiveFrom, endDate);
	}

	private String newProductCode() {
		return "T-" + UUID.randomUUID().toString().substring(0, 20);
	}
}
