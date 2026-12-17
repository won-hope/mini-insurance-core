package com.study.batch_partice.product.infrastructure.persistence;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class ProductRow {

    private Long productId;
    private String productCode;
    private String productName;
    private String productStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
