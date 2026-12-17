package com.study.batch_partice.customer.application;

public class DuplicateCustomerNoException extends RuntimeException {

	public DuplicateCustomerNoException(Throwable cause) {
		super("Customer number already exists.", cause);
	}
}
