package com.study.batch_partice.product.api;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.study.batch_partice.product.application.CreateProductCommand;
import com.study.batch_partice.product.application.CreateProductRuleCommand;
import com.study.batch_partice.product.application.ProductApplicationService;
import com.study.batch_partice.product.domain.Product;
import com.study.batch_partice.product.domain.ProductRule;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

	private final ProductApplicationService productApplicationService;

	public ProductController(ProductApplicationService productApplicationService) {
		this.productApplicationService = productApplicationService;
	}

	@PostMapping
	public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
		Product product = productApplicationService.createProduct(new CreateProductCommand(
			request.productCode(),
			request.productName(),
			request.productStatus()
		));
		URI location = URI.create("/api/v1/products/" + product.productId());
		return ResponseEntity.created(location).body(ProductResponse.from(product));
	}

	@GetMapping("/{productId}")
	public ProductResponse getProduct(@PathVariable Long productId) {
		return ProductResponse.from(productApplicationService.getProduct(productId));
	}

	@PostMapping("/{productId}/rules")
	public ResponseEntity<ProductRuleResponse> createProductRule(
		@PathVariable Long productId,
		@Valid @RequestBody ProductRuleRequest request
	) {
		ProductRule rule = productApplicationService.createProductRule(new CreateProductRuleCommand(
			productId,
			request.minAge(),
			request.maxAge(),
			request.minCoverage(),
			request.maxCoverage(),
			request.premiumRate(),
			request.effectiveFrom(),
			request.effectiveTo(),
			request.ruleStatus()
		));
		URI location = URI.create(
			"/api/v1/products/" + productId + "/rules/" + rule.productRuleId()
		);
		return ResponseEntity.created(location).body(ProductRuleResponse.from(rule));
	}

	@GetMapping("/{productId}/rules")
	public List<ProductRuleResponse> getProductRules(@PathVariable Long productId) {
		return productApplicationService.getProductRules(productId)
			.stream()
			.map(ProductRuleResponse::from)
			.toList();
	}

	@GetMapping("/{productId}/rules/{productRuleId}")
	public ProductRuleResponse getProductRule(
		@PathVariable Long productId,
		@PathVariable Long productRuleId
	) {
		return ProductRuleResponse.from(
			productApplicationService.getProductRule(productId, productRuleId)
		);
	}
}
