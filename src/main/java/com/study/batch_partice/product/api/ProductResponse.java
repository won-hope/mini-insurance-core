package com.study.batch_partice.product.api;

import java.time.LocalDateTime;

import com.study.batch_partice.product.domain.Product;
import com.study.batch_partice.product.domain.ProductStatus;

public record ProductResponse(
	Long productId,
	String productCode,
	String productName,
	ProductStatus productStatus,
	LocalDateTime createdAt,
	LocalDateTime updatedAt
) {
	public static ProductResponse from(Product product) {
		return new ProductResponse(
			product.productId(),
			product.productCode(),
			product.productName(),
			product.productStatus(),
			product.createdAt(),
			product.updatedAt()
		);
	}
}
