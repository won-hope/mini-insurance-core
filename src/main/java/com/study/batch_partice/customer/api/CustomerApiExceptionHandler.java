package com.study.batch_partice.customer.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.study.batch_partice.customer.application.CustomerNotFoundException;
import com.study.batch_partice.customer.application.DuplicateCustomerNoException;

@RestControllerAdvice(assignableTypes = CustomerController.class)
public class CustomerApiExceptionHandler {

	@ExceptionHandler(CustomerNotFoundException.class)
	public ProblemDetail handleNotFound(CustomerNotFoundException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler(DuplicateCustomerNoException.class)
	public ProblemDetail handleDuplicateCustomerNo() {
		return ProblemDetail.forStatusAndDetail(
			HttpStatus.CONFLICT,
			"A customer with this customer number already exists."
		);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
			HttpStatus.BAD_REQUEST,
			"One or more request fields are invalid."
		);
		List<String> errors = exception.getBindingResult()
			.getFieldErrors()
			.stream()
			.map(error -> error.getField() + ": " + error.getDefaultMessage())
			.toList();
		problem.setProperty("errors", errors);
		return problem;
	}
}
