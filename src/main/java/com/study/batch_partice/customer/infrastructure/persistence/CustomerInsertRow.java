package com.study.batch_partice.customer.infrastructure.persistence;

import java.time.LocalDate;

public record CustomerInsertRow(
	String customerNo,
	String customerName,
	LocalDate birthDate,
	String phoneNo,
	String customerStatus
) {
}
