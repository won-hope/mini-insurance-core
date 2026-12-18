package com.study.batch_partice.product.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.study.batch_partice.product.domain.ProductRule;
import com.study.batch_partice.product.domain.ProductRuleStatus;

public record ProductRuleResponse(
	Long productRuleId,
	Long productId,
	int minAge,
	int maxAge,
	BigDecimal minCoverage,
	BigDecimal maxCoverage,
	BigDecimal premiumRate,
	LocalDate effectiveFrom,
	LocalDate effectiveTo,
	ProductRuleStatus ruleStatus,
	LocalDateTime createdAt
) {
	public static ProductRuleResponse from(ProductRule rule) {
		return new ProductRuleResponse(
			rule.productRuleId(),
			rule.productId(),
			rule.minAge(),
			rule.maxAge(),
			rule.minCoverage(),
			rule.maxCoverage(),
			rule.premiumRate(),
			rule.effectiveFrom(),
			rule.effectiveTo(),
			rule.ruleStatus(),
			rule.createdAt()
		);
	}
}
