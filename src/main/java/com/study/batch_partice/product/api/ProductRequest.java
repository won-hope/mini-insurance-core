package com.study.batch_partice.product.api;

import com.study.batch_partice.product.domain.ProductStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 상품 등록 요청 DTO입니다. 상태를 생략하면 활성 상품으로 등록합니다. */
public record ProductRequest(
	@NotBlank
	@Size(max = 30)
	String productCode,

	@NotBlank
	@Size(max = 100)
	String productName,

	ProductStatus productStatus
) {
	public ProductRequest {
		if (productStatus == null) {
			productStatus = ProductStatus.ACTIVE;
		}
	}
}
