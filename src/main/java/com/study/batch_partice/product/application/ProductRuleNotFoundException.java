package com.study.batch_partice.product.application;

public class ProductRuleNotFoundException extends RuntimeException {

	public ProductRuleNotFoundException(Long productId, Long productRuleId) {
		super("Product rule not found: productId=" + productId + ", productRuleId=" + productRuleId);
	}
}
