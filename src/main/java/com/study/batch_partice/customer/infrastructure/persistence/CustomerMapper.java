package com.study.batch_partice.customer.infrastructure.persistence;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CustomerMapper {

	int insert(@Param("row") CustomerInsertRow row);

	CustomerRow findById(@Param("customerId") Long customerId);

	CustomerRow findByCustomerNo(@Param("customerNo") String customerNo);
}
