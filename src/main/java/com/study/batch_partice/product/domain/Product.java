package com.study.batch_partice.product.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/** 상품 마스터의 도메인 모델입니다. */
public record Product(
	Long productId,
	String productCode,
	String productName,
	ProductStatus productStatus,
	LocalDateTime createdAt,
	LocalDateTime updatedAt
) {
	public Product {
		if (productCode == null || productCode.isBlank()) {
			throw new IllegalArgumentException("Product code must not be blank.");
		}
		if (productName == null || productName.isBlank()) {
			throw new IllegalArgumentException("Product name must not be blank.");
		}
		Objects.requireNonNull(productStatus, "Product status must not be null.");
	}
}
