# Mini Insurance Core 학습 가이드

이 문서는 2026년 12월 16~31일 동안 Mini Insurance Core를 이용해 신계약 백엔드 개발을 연습하기 위한 작업 순서와 파일 위치를 정리합니다.

학습자는 약 6년 6개월의 개발 경험이 있는 개발자입니다. 문법을 나열하는 대신 설계 근거, 기존 시스템에서의 트레이드오프, 데이터 정합성, 장애 상황을 중심으로 진행합니다. 코드와 SQL은 학습자가 먼저 작성하고, 리뷰 후 보완합니다.

구체적인 수행 항목과 완료 체크리스트는 [README-ASSIGNMENTS.md](./README-ASSIGNMENTS.md)에 분리되어 있습니다. 이 문서는 학습 로드맵과 구조 설명에 집중합니다.

> 보험 규칙과 고객 정보는 모두 교육용 가정 및 가상 데이터입니다. 실제 회사 규칙·고객 데이터·비밀 정보를 사용하지 않습니다.

## 1. 현재 프로젝트 기준선

- JDK 21, Gradle Wrapper 9.9.4, Spring Boot 4.0.10, Spring Framework 7.0.11
- Spring Batch 6.0.6, MyBatis Spring Boot Starter 4.0.1, H2 Oracle 호환 모드
- 개발 서버는 `127.0.0.1`에 바인딩되며, H2는 `data/localdb` 파일형 데이터베이스입니다.
- Flyway 마이그레이션은 `src/main/resources/db/migration/h2/`에 있습니다. 새 변경은 다음 버전 파일로 추가하고 이미 적용된 파일은 수정하지 않습니다. 현재 마지막 버전은 `V3`이므로 다음 스키마 변경은 `V4__설명.sql`부터 시작합니다.
- 업무 테이블 10개와 가상 계약 1,000건이 준비되어 있습니다.
- Controller, 업무 로직, MyBatis Mapper, 배치 Job은 아직 실습자가 구현할 영역입니다.
- H2의 `MODE=Oracle`은 실제 Oracle을 대체하지 않습니다. Oracle 고유 문법·실행 계획·잠금은 별도로 표시하고 검증합니다.

## 2. 오프라인 매일 작업 루틴

### 핫스팟이 켜져 있을 때

노트북마다 최초 1회, 또는 Gradle 의존성·플러그인·확장을 바꾼 뒤 프로젝트 루트에서 실행합니다.

```powershell
.\scripts\prepare-offline.ps1
```

`Offline preparation succeeded`까지 확인한 다음 핫스팟을 끕니다. 새 의존성이 추가되면 오프라인 빌드는 실패할 수 있으므로, 인터넷이 될 때 준비 스크립트를 다시 실행합니다.

GitHub에서 clone/pull/push하려면 인터넷이 필요합니다. Gradle 캐시와 VS Code 확장은 각 노트북마다 별도로 준비해야 합니다.

### 오프라인 학습 중

프로젝트 루트에서 실행합니다.

```powershell
.\gradlew.bat --offline build
.\gradlew.bat --offline test
.\gradlew.bat --offline bootRun
```

앱이 실행되는 터미널은 열린 채로 두고, 브라우저에서 H2 Console을 엽니다.

- 주소: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./data/localdb;MODE=Oracle;DB_CLOSE_ON_EXIT=FALSE`
- 사용자: `sa`
- 비밀번호: 빈 칸

SQL 연습을 마치면 H2 Console을 Disconnect한 뒤 앱 터미널에서 `Ctrl+C`를 누릅니다. 같은 H2 파일을 사용하는 앱을 동시에 두 개 실행하지 않습니다. API 요청도 실행 중인 로컬 앱에 보내므로 요청 자체에는 인터넷이 필요하지 않습니다.

VS Code에서 `Ctrl+Shift+B`는 기본 빌드 작업입니다. `Terminal → Run Task`에서 `Gradle: offline test` 또는 `Spring Boot: run local offline`을 고를 수 있습니다. Java 디버깅은 Run and Debug의 `Spring Boot (local)` 구성을 사용합니다.

## 3. 코드와 실습 산출물의 위치

### 업무 기능별 Java 패키지

기본 루트 패키지는 `src/main/java/com/study/batch_partice/`입니다.

| 기능 | 패키지 | 실습 산출물 예시 |
|---|---|---|
| 고객 | `customer/api`, `customer/application`, `customer/domain`, `customer/infrastructure/persistence` | Controller/요청 DTO, 고객 유스케이스, 고객 상태·검증, Mapper 인터페이스 |
| 상품·가입 규칙 | `product/api`, `product/application`, `product/domain`, `product/infrastructure/persistence` | 상품 조회 API, 상품·가입 규칙 모델, Mapper |
| 계약 접수·상태 | `contract/api`, `contract/application`, `contract/domain`, `contract/infrastructure/persistence` | 접수·조회 API, 중복 방지 유스케이스, 상태 전이, Mapper |
| 심사 | `underwriting/api`, `underwriting/application`, `underwriting/domain`, `underwriting/infrastructure/persistence` | 심사 결과 API, 승인·반려 유스케이스, 결정 모델, Mapper |
| 배치 | `batch/api`, `batch/application`, `batch/domain`, `batch/infrastructure/persistence`, `batch/job/...` | 배치 실행·이력 API, 유스케이스, 처리 결과 모델, Mapper, Job/Step 설정 |
| 통계 | `reporting/api`, `reporting/application`, `reporting/infrastructure/persistence` | 통계 API, 조회 유스케이스, 집계 Mapper |
| 공통 | `common/config`, `common/exception`, `common/web` | 실제로 공유할 설정, 예외 변환, 웹 공통 응답 처리 |

기능 내부의 권장 의존 방향은 `api → application → domain`과 `application → infrastructure.persistence`입니다. Controller에 SQL이나 업무 트랜잭션을 넣지 말고, 처음부터 모든 코드를 공통 패키지로 몰지 않습니다. 도메인이 단순한 CRUD이면 불필요하게 계층을 늘리지 말고, 규칙과 변경 이유가 생길 때 분리합니다.

### MyBatis Mapper XML

- Mapper 인터페이스: 기능의 `infrastructure/persistence/` 패키지
- SQL XML: `src/main/resources/mapper/<기능>/`
- 테스트: `src/test/java/com/study/batch_partice/` 아래 같은 기능 구조
- XML의 `namespace`는 Mapper 인터페이스의 전체 패키지명과 정확히 일치시킵니다.
- 예: `contract/infrastructure/persistence/ContractMapper.java`와 `mapper/contract/ContractMapper.xml`
- SQL은 XML에 작성하고 Java `@Select` 등의 어노테이션 SQL은 사용하지 않습니다.

### SQL 연습 스크립트와 API 요청

- H2에서 실행할 연습 SQL: 저장소 루트의 `sql/h2/`
- Oracle 전용 문법 메모·스크립트: `sql/oracle/` (Oracle 접속 환경이 있을 때만 실행)
- 로컬 REST 요청: `http/customer.http`, `http/contract.http`, `http/underwriting.http`, `http/batch.http`
- 고객 등록·단건 조회 API는 구현되어 있으며 `http/customer.http`로 연습합니다. 다른 기능은 Controller를 구현한 뒤 각 `.http` 요청을 추가합니다.

`sql/h2/`와 `sql/oracle/`는 학습을 시작하며 생성할 실습용 폴더입니다. Flyway 마이그레이션 디렉터리에 임의의 연습 쿼리를 넣지 않습니다.

## 4. 날짜별 학습 진행표

일정은 주제별 목표입니다. 하루 분량을 끝내지 못하면 다음 날짜로 넘어가기보다 작은 단위로 나눠 완료합니다.

| 날짜 | 주제 | 작업 및 완료 기준 |
|---|---|---|
| 12/16~17 | Java 기본기, 로컬 SQL 워밍업 | 타입·클래스·생성자·캡슐화·컬렉션 복습. 기존 테이블의 PK/FK와 상태 컬럼을 SQL로 조회하고 결과를 설명합니다. |
| 12/18~19 | Java 심화·JVM | Generic, 예외, Stream/Optional, BigDecimal, equals/hashCode, Heap/Stack/GC 및 동시성 선택지를 설명하고 작은 단위 테스트로 확인합니다. |
| 12/20~21 | Spring·MyBatis·REST | 요청 흐름(DispatcherServlet→Controller→Service→Mapper)을 추적합니다. 고객 조회/등록 중 하나를 XML Mapper와 함께 구현하고 REST Client 요청으로 확인합니다. |
| 12/22~24 | Oracle SQL·데이터 모델 | ERD, 제약조건, JOIN·집계·서브쿼리·WITH·분석 함수·동적 SQL을 연습합니다. 먼저 H2에서 실행하고 Oracle 차이를 기록합니다. |
| 12/25~26 | 트랜잭션·동시성·성능 | 계약 접수의 원자성, 중복 요청, 유니크 제약, 낙관/비관 잠금, 롤백을 테스트합니다. 인덱스 전후 실행 계획의 차이를 관찰합니다. |
| 12/27~28 | Spring Batch | 계약 검증, 승인 계약 확정, 실패 계약 재처리 Job을 차례로 설계·구현합니다. chunk 처리, 재시작, 멱등성, 재처리 기준과 실행 이력을 검증합니다. |
| 12/29 | 네트워크·서버 | REST 요청의 localhost→포트→웹 서버 흐름, HTTP 상태코드, timeout, 프로세스와 로그를 PowerShell/curl로 확인합니다. |
| 12/30 | 통합 | 고객·상품·계약·심사·Batch API와 MyBatis SQL을 연결하고 정상/오류 시나리오를 end-to-end로 실행합니다. |
| 12/31 | 최종 검토 | 오프라인 clean build/test, 데이터 정합성, SQL·인덱스, 예외·로그, README를 점검하고 미완료 사항을 정리합니다. |

## 5. 업무 구현 순서와 직접 할 일

### 1단계: 스키마 이해와 SELECT

다음 테이블을 H2 Console에서 직접 조회하고 관계를 ERD 초안으로 그립니다.

`TB_CUSTOMER`, `TB_PRODUCT`, `TB_PRODUCT_RULE`, `TB_CONTRACT`, `TB_UNDERWRITING`, `TB_CONTRACT_HIST`, `TB_BATCH_JOB`, `TB_BATCH_DETAIL`, `TB_ERROR_LOG`, `TB_DAILY_STAT`

직접 작성할 SQL:

1. 테이블별 건수와 PK/FK 조회
2. 계약번호로 고객·상품·심사 상태 JOIN
3. 상품/상태별 계약 건수·가입금액 합계와 미처리 건수 집계
4. 가입 연령·가입금액 규칙 위반 후보 조회
5. 중복 계약 후보 조회 및 `ROW_NUMBER()`로 대표 건 선택
6. EXPLAIN으로 인덱스 적용 전후 비교

각 쿼리는 예상 결과를 먼저 적고 실행한 후, 실제 결과와 차이가 있으면 원인을 설명합니다. 연습 DML은 개발 DB에서만 실행하고, 삭제·초기화 쿼리는 실행 전에 대상과 영향 범위를 확인합니다.

### 2단계: 업무 기준과 ERD

코드 작성 전에 아래 기준을 교육용 규칙으로 합의합니다. 실제 보험사 기준이라고 표현하지 않습니다.

- 계약 상태와 허용 전이: `RECEIVED → VALIDATED → UNDER_REVIEW → APPROVED/REJECTED → CONFIRMED`
- 상품별 가입 연령과 금액 범위, 요율 및 교육용 보험료 산식
- 같은 고객의 중복 청약 판정 기준과 idempotency key 동작
- 심사 사유, 재처리 가능한 오류와 영구 오류 구분
- 각 API의 정상·검증 오류·중복 요청 응답

ERD를 리뷰한 후 스키마 변경이 필요하면 새 Flyway 마이그레이션을 추가합니다. 기존에 적용된 V1~V3은 편집하지 않습니다.

### 3단계: API와 MyBatis

기능별로 작은 수직 흐름 하나씩 구현합니다.

1. 고객 조회·등록: API 요청/응답 DTO → application 유스케이스 → MyBatis Mapper/XML → DB
2. 상품 및 가입 규칙 조회
3. 계약 접수: 고객·상품 확인, 중복 방지, 규칙 검증, 계약 및 이력 저장
4. 심사 결과 등록: 승인/반려, 유효한 상태 전이, 이력 저장
5. 승인 계약 확정과 계약 상태 조회
6. Batch 실행/이력, 실패 건 재처리, 일별 통계

각 수직 흐름은 순서대로 확인합니다.

1. Mapper SQL을 H2 Console에서 직접 실행해 결과를 확인합니다.
2. Mapper 인터페이스와 XML을 연결합니다.
3. application 유스케이스와 API를 구현합니다.
4. 단위/통합 테스트를 실행합니다.
5. `.http` 요청으로 로컬 API를 호출해 응답과 DB 변화를 확인합니다.

### 4단계: Spring Batch

준비된 테스트 계약 1,000건을 이용해 다음 순서로 구현합니다.

1. **신계약 검증:** 계약 입력 조회 → 검증/결과 계산 → 상태·오류·이력 기록
2. **승인 계약 확정:** 승인 대상만 읽고 멱등하게 확정 처리
3. **실패 계약 재처리:** 재시도 허용 오류만 선택하고 시도 횟수·최종 결과 기록

각 Job에서 Job/Step 실행 이력, JobParameters, chunk commit 단위, 재실행·재시작, 중복 실행, 실패 후 롤백을 검증합니다. 금융성 계약을 근거 없이 Skip하지 말고, 오류별 재처리 정책을 명시합니다. 업무용 배치 이력 테이블과 Spring Batch 메타 테이블은 각각의 역할을 구분합니다.

## 6. 테스트·검증 루틴

- Domain 규칙: 경계값 중심 단위 테스트 (나이·금액 상한/하한, 상태 전이)
- Application: 정상·예외·트랜잭션 롤백 및 중복 요청 테스트
- Mapper/XML: 실제 H2 통합 테스트, 동적 SQL의 빈 목록/NULL/경계 조건 확인
- API: 요청 검증, HTTP 상태코드, 오류 응답과 DB 상태를 통합 테스트
- Batch: 성공·실패·재시작·중복 실행·1,000건 처리 결과와 메타데이터 확인
- SQL: 결과 건수, NULL, 중복, JOIN 누락을 검증하고 실행 계획을 기록

테스트 설정은 `src/test/resources/application.yaml`의 메모리 H2를 사용합니다. 로컬 파일형 DB 데이터와 테스트 DB를 혼동하지 않습니다.

검증 명령:

```powershell
.\gradlew.bat --offline test
.\gradlew.bat --offline build
```

## 7. 매일 멘토링/리뷰 방식

각 학습 주제는 다음 순서로 진행합니다.

1. 개념과 실무에서의 선택 기준을 짧게 확인
2. 설계와 수용 조건을 합의
3. 학습자가 SQL/코드/테스트를 직접 작성
4. 컴파일·테스트·쿼리 결과를 공유
5. 설계, 예외, 트랜잭션, 데이터 정합성, 성능 관점으로 리뷰
6. 수정 후 회귀 검증 및 다음 단계 진입 여부 확인

리뷰 요청 시 변경 파일, 실행한 명령, 결과, 의도한 업무 규칙, 막힌 지점을 함께 제공합니다. 코드가 실패하면 오류 메시지와 재현 절차를 우선 확인하고, 해결책을 바로 대신 구현하기 전에 원인과 선택지를 설명합니다.

## 8. 범위와 주의사항

- 현재 고객 API만 실행할 수 있습니다. 상품·계약·심사 API와 Batch Job은 아직 없으므로 해당 단계를 구현한 뒤 호출·실행합니다.
- H2 Oracle 호환 모드는 Oracle 검증을 대신하지 않습니다.
- `/data/`의 로컬 DB는 GitHub와 동기화되지 않습니다. 공개 저장소에 실제 개인정보나 회사 자료를 넣지 않습니다.
- API와 H2 Console은 localhost에서만 사용합니다.
- 개발 변경은 오프라인 로컬 커밋이 가능하지만 GitHub 동기화에는 핫스팟/인터넷이 필요합니다.
