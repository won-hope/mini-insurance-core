package com.study.batch_partice.product.application;

public record CreateProductCommand(
		String productCode,
		String productName,
		String productStatus) {
}
