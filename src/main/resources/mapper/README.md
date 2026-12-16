# MyBatis Mapper XML

기능별 XML은 `customer/`, `product/`, `contract/`, `underwriting/`, `batch/`, `reporting/` 아래에 둡니다.

예를 들어 고객 Mapper XML은 `customer/CustomerMapper.xml`에 두고, XML `namespace`는 `com.study.batch_partice.customer.infrastructure.persistence.CustomerMapper`와 같이 Java Mapper 인터페이스의 전체 이름으로 설정합니다.

SQL은 XML Mapper에 작성합니다. Java `@Select` 등의 어노테이션 SQL은 사용하지 않습니다.
