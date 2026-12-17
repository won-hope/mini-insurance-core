package com.study.batch_partice.customer.api;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.study.batch_partice.customer.application.CreateCustomerCommand;
import com.study.batch_partice.customer.application.CustomerApplicationService;
import com.study.batch_partice.customer.domain.Customer;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

	private final CustomerApplicationService customerApplicationService;

	public CustomerController(CustomerApplicationService customerApplicationService) {
		this.customerApplicationService = customerApplicationService;
	}

	@PostMapping
	public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CreateCustomerRequest request) {
		CreateCustomerCommand command = new CreateCustomerCommand(
			request.customerNo(),
			request.customerName(),
			request.birthDate(),
			request.phoneNo()
		);
		Customer customer = customerApplicationService.create(command);
		URI location = URI.create("/api/v1/customers/" + customer.customerId());
		return ResponseEntity.created(location).body(CustomerResponse.from(customer));
	}

	@GetMapping("/{customerId}")
	public CustomerResponse getById(@PathVariable Long customerId) {
		return CustomerResponse.from(customerApplicationService.getById(customerId));
	}
}
