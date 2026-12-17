package com.study.batch_partice.customer.application;

import java.time.LocalDate;

public record CreateCustomerCommand(
		String customerNo,
		String customerName,
		LocalDate birthDate,
		String phoneNo) {
}
