package com.study.batch_partice.product.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductRuleTest {

	@Test
	void rejectsInvalidAgeRange() {
		assertThrows(IllegalArgumentException.class, () -> new ProductRule(
			null,
			1L,
			66,
			65,
			new BigDecimal("1000000"),
			new BigDecimal("50000000"),
			new BigDecimal("1.25"),
			LocalDate.of(2026, 1, 1),
			null,
			ProductRuleStatus.ACTIVE,
			null
		));
	}

	@Test
	void rejectsEndDateBeforeStartDate() {
		assertThrows(IllegalArgumentException.class, () -> new ProductRule(
			null,
			1L,
			18,
			65,
			new BigDecimal("1000000"),
			new BigDecimal("50000000"),
			new BigDecimal("1.25"),
			LocalDate.of(2026, 1, 2),
			LocalDate.of(2026, 1, 1),
			ProductRuleStatus.ACTIVE,
			null
		));
	}
}
