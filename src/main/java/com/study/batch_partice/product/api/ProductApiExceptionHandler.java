package com.study.batch_partice.product.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.study.batch_partice.product.application.DuplicateProductNoException;
import com.study.batch_partice.product.application.DuplicateProductRuleException;
import com.study.batch_partice.product.application.ProductNotFoundException;
import com.study.batch_partice.product.application.ProductRuleNotFoundException;

@RestControllerAdvice(assignableTypes = ProductController.class)
public class ProductApiExceptionHandler {

	@ExceptionHandler(ProductNotFoundException.class)
	public ProblemDetail handleProductNotFound(ProductNotFoundException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler(ProductRuleNotFoundException.class)
	public ProblemDetail handleProductRuleNotFound(ProductRuleNotFoundException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler(DuplicateProductNoException.class)
	public ProblemDetail handleDuplicateProduct() {
		return ProblemDetail.forStatusAndDetail(
			HttpStatus.CONFLICT,
			"A product with this product code already exists."
		);
	}

	@ExceptionHandler(DuplicateProductRuleException.class)
	public ProblemDetail handleDuplicateProductRule(DuplicateProductRuleException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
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

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ProblemDetail handleUnreadableRequest() {
		return ProblemDetail.forStatusAndDetail(
			HttpStatus.BAD_REQUEST,
			"Request body contains invalid JSON or an unsupported value."
		);
	}
}
