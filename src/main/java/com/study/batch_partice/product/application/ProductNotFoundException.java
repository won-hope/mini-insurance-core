package com.study.batch_partice.product.application;

public class ProductNotFoundException extends RuntimeException {

	public ProductNotFoundException(Long productId) {
		super("Product not found: " + productId);
	}
}
