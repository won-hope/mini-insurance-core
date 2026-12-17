package com.study.batch_partice.product.application;

public class DuplicateProductNoException extends RuntimeException {

	public DuplicateProductNoException(Throwable cause) {
		super("Product number already exists.", cause);
	}
}
