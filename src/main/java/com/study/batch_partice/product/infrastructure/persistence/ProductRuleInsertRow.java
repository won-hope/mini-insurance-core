package com.study.batch_partice.product.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.LocalDate;

/** TB_PRODUCT_RULE INSERT에 사용하는 DB 입력 모델입니다. */
public record ProductRuleInsertRow(
		Long productId,
		int minAge,
		int maxAge,
		BigDecimal minCoverage,
		BigDecimal maxCoverage,
		BigDecimal premiumRate,
		LocalDate effectiveFrom,
		LocalDate effectiveTo,
		String ruleStatus) {
}
