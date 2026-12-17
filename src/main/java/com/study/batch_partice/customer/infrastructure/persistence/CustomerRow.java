package com.study.batch_partice.customer.infrastructure.persistence;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
@Getter
public class CustomerRow {

	private Long customerId;
	private String customerNo;
	private String customerName;
	private LocalDate birthDate;
	private String phoneNo;
	private String customerStatus;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;

}
