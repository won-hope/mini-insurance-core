package com.study.batch_partice.customer.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Customer(
	Long customerId,
	String customerNo,
	String customerName,
	LocalDate birthDate,
	String phoneNo,
	CustomerStatus status,
	LocalDateTime createdAt,
	LocalDateTime updatedAt
) {
}
