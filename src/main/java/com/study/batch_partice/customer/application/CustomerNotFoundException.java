package com.study.batch_partice.customer.application;

public class CustomerNotFoundException extends RuntimeException {

	public CustomerNotFoundException(Long customerId) {
		super("Customer not found: " + customerId);
	}
}
