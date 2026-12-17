package com.study.batch_partice.product.infrastructure.persistence;

/** 상품 등록 */
public record ProductInsertRow(
        String productCode,
        String productName,
        String productStatus) {

}