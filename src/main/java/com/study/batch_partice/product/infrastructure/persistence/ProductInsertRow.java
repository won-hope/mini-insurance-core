package com.study.batch_partice.product.infrastructure.persistence;

/** TB_PRODUCT INSERT에 사용하는 DB 입력 모델입니다. */
public record ProductInsertRow(
	String productCode,
	String productName,
	String productStatus
) {
}