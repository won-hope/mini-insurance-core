package com.study.batch_partice.product.application;

import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.study.batch_partice.product.domain.Product;
import com.study.batch_partice.product.domain.ProductRule;
import com.study.batch_partice.product.domain.ProductRuleStatus;
import com.study.batch_partice.product.infrastructure.persistence.ProductInsertRow;
import com.study.batch_partice.product.infrastructure.persistence.ProductMapper;
import com.study.batch_partice.product.infrastructure.persistence.ProductRow;
import com.study.batch_partice.product.infrastructure.persistence.ProductRuleInsertRow;
import com.study.batch_partice.product.infrastructure.persistence.ProductRuleRow;

@Service
public class ProductApplicationService {

	private final ProductMapper productMapper;

	public ProductApplicationService(ProductMapper productMapper) {
		this.productMapper = productMapper;
	}

	@Transactional
	public Product createProduct(CreateProductCommand command) {
		Product product = new Product(
			null,
			command.productCode(),
			command.productName(),
			command.productStatus(),
			null,
			null
		);
		ProductInsertRow row = new ProductInsertRow(
			product.productCode(),
			product.productName(),
			product.productStatus().name()
		);
		try {
			productMapper.insertProduct(row);
		} catch (DuplicateKeyException exception) {
			throw new DuplicateProductNoException(exception);
		}

		ProductRow savedProduct = productMapper.findProductByCode(product.productCode());
		if (savedProduct == null) {
			throw new IllegalStateException("Created product could not be loaded.");
		}
		return toDomain(savedProduct);
	}

	@Transactional(readOnly = true)
	public Product getProduct(Long productId) {
		ProductRow row = productMapper.findProductById(productId);
		if (row == null) {
			throw new ProductNotFoundException(productId);
		}
		return toDomain(row);
	}

	@Transactional
	public ProductRule createProductRule(CreateProductRuleCommand command) {
		ProductRow product = productMapper.findProductByIdForUpdate(command.productId());
		if (product == null) {
			throw new ProductNotFoundException(command.productId());
		}

		ProductRule rule = new ProductRule(
			null,
			command.productId(),
			command.minAge(),
			command.maxAge(),
			command.minCoverage(),
			command.maxCoverage(),
			command.premiumRate(),
			command.effectiveFrom(),
			command.effectiveTo(),
			command.ruleStatus(),
			null
		);

		if (rule.ruleStatus() == ProductRuleStatus.ACTIVE
			&& productMapper.hasActiveProductRuleOverlap(
				rule.productId(),
				rule.effectiveFrom(),
				rule.effectiveTo()
			)) {
			throw new DuplicateProductRuleException(rule.productId());
		}

		ProductRuleInsertRow row = new ProductRuleInsertRow(
			rule.productId(),
			rule.minAge(),
			rule.maxAge(),
			rule.minCoverage(),
			rule.maxCoverage(),
			rule.premiumRate(),
			rule.effectiveFrom(),
			rule.effectiveTo(),
			rule.ruleStatus().name()
		);
		try {
			productMapper.insertProductRule(row);
		} catch (DuplicateKeyException exception) {
			throw new DuplicateProductRuleException(rule.productId(), exception);
		}

		ProductRuleRow savedRule = productMapper.findProductRuleByProductIdAndEffectiveFrom(
			rule.productId(),
			rule.effectiveFrom()
		);
		if (savedRule == null) {
			throw new IllegalStateException("Created product rule could not be loaded.");
		}
		return toDomain(savedRule);
	}

	@Transactional(readOnly = true)
	public List<ProductRule> getProductRules(Long productId) {
		if (productMapper.findProductById(productId) == null) {
			throw new ProductNotFoundException(productId);
		}
		return productMapper.findProductRulesByProductId(productId)
			.stream()
			.map(this::toDomain)
			.toList();
	}

	@Transactional(readOnly = true)
	public ProductRule getProductRule(Long productId, Long productRuleId) {
		if (productMapper.findProductById(productId) == null) {
			throw new ProductNotFoundException(productId);
		}
		ProductRuleRow row = productMapper.findProductRuleByIdAndProductId(productRuleId, productId);
		if (row == null) {
			throw new ProductRuleNotFoundException(productId, productRuleId);
		}
		return toDomain(row);
	}

	private Product toDomain(ProductRow row) {
		return new Product(
			row.getProductId(),
			row.getProductCode(),
			row.getProductName(),
			com.study.batch_partice.product.domain.ProductStatus.valueOf(row.getProductStatus()),
			row.getCreatedAt(),
			row.getUpdatedAt()
		);
	}

	private ProductRule toDomain(ProductRuleRow row) {
		return new ProductRule(
			row.getProductRuleId(),
			row.getProductId(),
			row.getMinAge(),
			row.getMaxAge(),
			row.getMinCoverage(),
			row.getMaxCoverage(),
			row.getPremiumRate(),
			row.getEffectiveFrom(),
			row.getEffectiveTo(),
			ProductRuleStatus.valueOf(row.getRuleStatus()),
			row.getCreatedAt()
		);
	}
}
