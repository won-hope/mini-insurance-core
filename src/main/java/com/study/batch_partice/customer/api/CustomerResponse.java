package com.study.batch_partice.customer.api;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.study.batch_partice.customer.domain.Customer;
import com.study.batch_partice.customer.domain.CustomerStatus;

public record CustomerResponse(
	Long customerId,
	String customerNo,
	String customerName,
	LocalDate birthDate,
	String phoneNo,
	CustomerStatus status,
	LocalDateTime createdAt,
	LocalDateTime updatedAt
) {
	public static CustomerResponse from(Customer customer) {
		return new CustomerResponse(
			customer.customerId(),
			customer.customerNo(),
			customer.customerName(),
			customer.birthDate(),
			customer.phoneNo(),
			customer.status(),
			customer.createdAt(),
			customer.updatedAt()
		);
	}
}
