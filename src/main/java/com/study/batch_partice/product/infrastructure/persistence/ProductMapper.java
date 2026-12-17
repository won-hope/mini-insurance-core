package com.study.batch_partice.product.infrastructure.persistence;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ProductMapper {

	/** 상품등록 */
	int productInsert(@Param("row") ProductInsertRow row);

	/** 상품가입조건 테이블 */
	int productRuleInsert(@Param("row") ProductRuleInsertRow row);

	/** 상품조회 */
	ProductRow findProductById(@Param("productId") Long productId);

	/** 상품가입조건 조회 */
	ProductRuleRow findProductRuleById(@Param("productRuleId") Long productRuleId, @Param("producttId") Long productId);
}
