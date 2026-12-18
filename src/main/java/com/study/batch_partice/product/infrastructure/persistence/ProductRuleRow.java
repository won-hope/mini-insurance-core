package com.study.batch_partice.product.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
@Getter
public class ProductRuleRow {

	private Long productRuleId;
	private Long productId;
	private int minAge;
	private int maxAge;
	private BigDecimal minCoverage;
	private BigDecimal maxCoverage;
	private BigDecimal premiumRate;
	private LocalDate effectiveFrom;
	private LocalDate effectiveTo;
	private String ruleStatus;
	private LocalDateTime createdAt;
}
