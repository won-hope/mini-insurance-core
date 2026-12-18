package com.study.batch_partice.product.application;

import com.study.batch_partice.product.domain.ProductStatus;

public record CreateProductCommand(
	String productCode,
	String productName,
	ProductStatus productStatus
) {
}
