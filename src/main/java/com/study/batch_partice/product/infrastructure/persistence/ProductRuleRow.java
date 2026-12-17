package com.study.batch_partice.product.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.study.batch_partice.product.domain.ProductStatus;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class ProductRuleRow {

    private Long productRuleId;
    private Long productId;
    private int minAge;
    private int maxAge;
    private BigDecimal minCoverage;
    private BigDecimal maxCoverage;
    private BigDecimal premiumRate;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
    private ProductStatus ruleStatus;
    private LocalDateTime createdAt;
}
