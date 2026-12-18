package com.study.batch_partice.product.application;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.study.batch_partice.product.domain.ProductRuleStatus;

public record CreateProductRuleCommand(
	Long productId,
	Integer minAge,
	Integer maxAge,
	BigDecimal minCoverage,
	BigDecimal maxCoverage,
	BigDecimal premiumRate,
	LocalDate effectiveFrom,
	LocalDate effectiveTo,
	ProductRuleStatus ruleStatus
) {
}
