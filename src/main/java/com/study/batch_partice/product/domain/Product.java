package com.study.batch_partice.product.domain;

import java.time.LocalDateTime;

/** 상품 */
public record Product(
		Long productId,
		String productCode,
		String productName,
		ProductStatus productStatus,
		LocalDateTime createdAt,
		LocalDateTime updatedAt) {
}
