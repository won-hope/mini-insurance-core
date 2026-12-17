package com.study.batch_partice.product.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 상품 */
public record ProductRule(
		Long produtRuleId,
		Long productId,
		int minAge,
		int maxAge,
		BigDecimal minCoverage,
		BigDecimal maxCoverage,
		BigDecimal premiumRate,
		LocalDateTime effectiveFrom,
		LocalDateTime effectiveto,
		ProductStatus ruleStatus,
		LocalDateTime createdAt,
		LocalDateTime updatedAt) {
}
