package com.study.batch_partice.product.api;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.study.batch_partice.product.domain.ProductRuleStatus;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** 상품 가입 규칙 등록 요청 DTO입니다. 상품 ID는 URL 경로에서 받습니다. */
public record ProductRuleRequest(
	@NotNull
	@Min(0)
	@Max(999)
	Integer minAge,

	@NotNull
	@Min(0)
	@Max(999)
	Integer maxAge,

	@NotNull
	@DecimalMin("0.01")
	@Digits(integer = 17, fraction = 2)
	BigDecimal minCoverage,

	@NotNull
	@DecimalMin("0.01")
	@Digits(integer = 17, fraction = 2)
	BigDecimal maxCoverage,

	@NotNull
	@DecimalMin("0.0")
	@Digits(integer = 4, fraction = 8)
	BigDecimal premiumRate,

	@NotNull
	LocalDate effectiveFrom,

	LocalDate effectiveTo,

	ProductRuleStatus ruleStatus
) {
	public ProductRuleRequest {
		if (ruleStatus == null) {
			ruleStatus = ProductRuleStatus.ACTIVE;
		}
	}

	@AssertTrue(message = "Minimum age must not exceed maximum age.")
	public boolean isAgeRangeValid() {
		return minAge == null || maxAge == null || minAge <= maxAge;
	}

	@AssertTrue(message = "Minimum coverage must not exceed maximum coverage.")
	public boolean isCoverageRangeValid() {
		return minCoverage == null || maxCoverage == null || minCoverage.compareTo(maxCoverage) <= 0;
	}

	@AssertTrue(message = "Effective end date must not be before start date.")
	public boolean isEffectiveDateRangeValid() {
		return effectiveFrom == null || effectiveTo == null || !effectiveTo.isBefore(effectiveFrom);
	}
}
