package com.study.batch_partice.product.infrastructure.persistence;

import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ProductMapper {

	int insertProduct(@Param("row") ProductInsertRow row);

	int insertProductRule(@Param("row") ProductRuleInsertRow row);

	ProductRow findProductById(@Param("productId") Long productId);

	ProductRow findProductByIdForUpdate(@Param("productId") Long productId);

	ProductRow findProductByCode(@Param("productCode") String productCode);

	ProductRuleRow findProductRuleByProductIdAndEffectiveFrom(
		@Param("productId") Long productId,
		@Param("effectiveFrom") LocalDate effectiveFrom
	);

	ProductRuleRow findProductRuleByIdAndProductId(
		@Param("productRuleId") Long productRuleId,
		@Param("productId") Long productId
	);

	List<ProductRuleRow> findProductRulesByProductId(@Param("productId") Long productId);

	boolean hasActiveProductRuleOverlap(
		@Param("productId") Long productId,
		@Param("effectiveFrom") LocalDate effectiveFrom,
		@Param("effectiveTo") LocalDate effectiveTo
	);

	ProductRuleRow findActiveProductRule(
		@Param("productId") Long productId,
		@Param("effectiveDate") LocalDate effectiveDate
	);
}
