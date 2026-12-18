package com.study.batch_partice.product.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/** 상품별 가입 가능 조건과 적용 기간을 표현합니다. */
public record ProductRule(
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
	public ProductRule {
		if (productId == null) {
			throw new IllegalArgumentException("Product ID must not be null.");
		}
		if (minAge < 0 || minAge > maxAge) {
			throw new IllegalArgumentException("Age range must be non-negative and minimum must not exceed maximum.");
		}
		Objects.requireNonNull(minCoverage, "Minimum coverage must not be null.");
		Objects.requireNonNull(maxCoverage, "Maximum coverage must not be null.");
		if (minCoverage.signum() <= 0 || minCoverage.compareTo(maxCoverage) > 0) {
			throw new IllegalArgumentException("Coverage range must be positive and minimum must not exceed maximum.");
		}
		Objects.requireNonNull(premiumRate, "Premium rate must not be null.");
		if (premiumRate.signum() < 0) {
			throw new IllegalArgumentException("Premium rate must not be negative.");
		}
		Objects.requireNonNull(effectiveFrom, "Effective start date must not be null.");
		if (effectiveTo != null && effectiveTo.isBefore(effectiveFrom)) {
			throw new IllegalArgumentException("Effective end date must not be before start date.");
		}
		Objects.requireNonNull(ruleStatus, "Rule status must not be null.");
	}
}
