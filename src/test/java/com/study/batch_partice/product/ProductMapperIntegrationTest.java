package com.study.batch_partice.product;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.study.batch_partice.product.infrastructure.persistence.ProductInsertRow;
import com.study.batch_partice.product.infrastructure.persistence.ProductMapper;
import com.study.batch_partice.product.infrastructure.persistence.ProductRuleInsertRow;
import com.study.batch_partice.product.infrastructure.persistence.ProductRuleRow;
import com.study.batch_partice.product.infrastructure.persistence.ProductRow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest
@Transactional
class ProductMapperIntegrationTest {

	@Autowired
	private ProductMapper productMapper;

	@Test
	void insertsAndReadsProductAndRule() {
		String productCode = "TEST-" + UUID.randomUUID().toString().substring(0, 8);
		productMapper.insertProduct(new ProductInsertRow(productCode, "Test Product", "ACTIVE"));

		ProductRow product = productMapper.findProductByCode(productCode);
		assertNotNull(product);
		assertEquals("Test Product", product.getProductName());
		assertEquals("ACTIVE", product.getProductStatus());
		assertNotNull(product.getCreatedAt());

		ProductRuleInsertRow ruleInsert = new ProductRuleInsertRow(
			product.getProductId(),
			18,
			65,
			new BigDecimal("1000000.00"),
			new BigDecimal("50000000.00"),
			new BigDecimal("1.25000000"),
			LocalDate.of(2026, 1, 1),
			null,
			"ACTIVE"
		);
		productMapper.insertProductRule(ruleInsert);

		ProductRuleRow activeRule = productMapper.findActiveProductRule(
			product.getProductId(),
			LocalDate.of(2026, 12, 18)
		);
		assertNotNull(activeRule);
		assertEquals(product.getProductId(), activeRule.getProductId());
		assertEquals(LocalDate.of(2026, 1, 1), activeRule.getEffectiveFrom());
		assertNull(activeRule.getEffectiveTo());
		assertEquals(new BigDecimal("1000000.00"), activeRule.getMinCoverage());
		assertEquals(1, productMapper.findProductRulesByProductId(product.getProductId()).size());
		assertNotNull(productMapper.findProductRuleByIdAndProductId(
			activeRule.getProductRuleId(),
			product.getProductId()
		));
		assertNull(productMapper.findProductRuleByIdAndProductId(
			activeRule.getProductRuleId(),
			product.getProductId() + 1
		));
	}

	@Test
	void returnsOnlyRulesEffectiveOnRequestedDate() {
		String productCode = "TEST-" + UUID.randomUUID().toString().substring(0, 8);
		productMapper.insertProduct(new ProductInsertRow(productCode, "Dated Test Product", "ACTIVE"));
		ProductRow product = productMapper.findProductByCode(productCode);

		productMapper.insertProductRule(new ProductRuleInsertRow(
			product.getProductId(),
			18,
			65,
			new BigDecimal("1000000.00"),
			new BigDecimal("50000000.00"),
			new BigDecimal("1.25000000"),
			LocalDate.of(2026, 1, 1),
			LocalDate.of(2026, 12, 17),
			"ACTIVE"
		));

		assertNull(productMapper.findActiveProductRule(
			product.getProductId(),
			LocalDate.of(2026, 12, 18)
		));
	}

	@Test
	void doesNotReturnAnActiveRuleForAnInactiveProduct() {
		String productCode = "TEST-" + UUID.randomUUID().toString().substring(0, 8);
		productMapper.insertProduct(new ProductInsertRow(productCode, "Inactive Product", "INACTIVE"));
		ProductRow product = productMapper.findProductByCode(productCode);
		productMapper.insertProductRule(new ProductRuleInsertRow(
			product.getProductId(),
			18,
			65,
			new BigDecimal("1000000.00"),
			new BigDecimal("50000000.00"),
			new BigDecimal("1.25000000"),
			LocalDate.of(2026, 1, 1),
			null,
			"ACTIVE"
		));

		assertNull(productMapper.findActiveProductRule(
			product.getProductId(),
			LocalDate.of(2026, 12, 18)
		));
	}
}
