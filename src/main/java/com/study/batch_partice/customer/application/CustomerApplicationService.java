package com.study.batch_partice.customer.application;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.study.batch_partice.customer.domain.Customer;
import com.study.batch_partice.customer.domain.CustomerStatus;
import com.study.batch_partice.customer.infrastructure.persistence.CustomerInsertRow;
import com.study.batch_partice.customer.infrastructure.persistence.CustomerMapper;
import com.study.batch_partice.customer.infrastructure.persistence.CustomerRow;

@Service
public class CustomerApplicationService {

	private final CustomerMapper customerMapper;

	public CustomerApplicationService(CustomerMapper customerMapper) {
		this.customerMapper = customerMapper;
	}

	@Transactional
	public Customer create(CreateCustomerCommand command) {
		CustomerInsertRow row = new CustomerInsertRow(
				command.customerNo(),
				command.customerName(),
				command.birthDate(),
				command.phoneNo(),
				CustomerStatus.ACTIVE.name());
		try {
			customerMapper.insert(row);
		} catch (DuplicateKeyException exception) {
			throw new DuplicateCustomerNoException(exception);
		}

		CustomerRow savedCustomer = customerMapper.findByCustomerNo(command.customerNo());
		if (savedCustomer == null) {
			throw new IllegalStateException("Created customer could not be loaded.");
		}
		return toDomain(savedCustomer);
	}

	@Transactional(readOnly = true)
	public Customer getById(Long customerId) {
		CustomerRow row = customerMapper.findById(customerId);
		if (row == null) {
			throw new CustomerNotFoundException(customerId);
		}
		return toDomain(row);
	}

	private Customer toDomain(CustomerRow row) {
		return new Customer(
				row.getCustomerId(),
				row.getCustomerNo(),
				row.getCustomerName(),
				row.getBirthDate(),
				row.getPhoneNo(),
				CustomerStatus.valueOf(row.getCustomerStatus()),
				row.getCreatedAt(),
				row.getUpdatedAt());
	}
}
