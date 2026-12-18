package com.study.batch_partice.product.application;

public class DuplicateProductRuleException extends RuntimeException {

	public DuplicateProductRuleException(Long productId, Throwable cause) {
		super("A product rule already exists for the product and effective date: " + productId, cause);
	}

	public DuplicateProductRuleException(Long productId) {
		super("The active product rule period overlaps another rule: " + productId);
	}
}
