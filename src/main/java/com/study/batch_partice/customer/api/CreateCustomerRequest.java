package com.study.batch_partice.customer.api;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(
		@NotBlank @Size(max = 30) String customerNo,

		@NotBlank @Size(max = 100) String customerName,

		@NotNull @PastOrPresent LocalDate birthDate,

		@Size(max = 30) String phoneNo) {
}
