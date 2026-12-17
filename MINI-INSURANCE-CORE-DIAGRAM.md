# Mini Insurance Core 설계도

이 문서는 저장소의 현재 스키마와 학습 목표를 그림으로 정리합니다. 다이어그램은 **구현된 기반**과 **앞으로 구현할 목표 설계**를 구분합니다.

> 교육용 프로젝트입니다. 고객·상품·보험료 데이터와 업무 규칙은 모두 가상입니다. 실제 보험 상품이나 운영 업무의 기준으로 사용하지 않습니다.

## 1. 시스템 구성도

```mermaid
flowchart LR
    Dev["개발자"]
    Client["VS Code REST Client / 브라우저"]
    Console["H2 Console"]

    subgraph Local["개발 PC · localhost"]
        subgraph App["Spring Boot 단일 애플리케이션 · 모듈러 모놀리스"]
            Common["common<br/>공통 설정 · 예외 · 웹"]
            Customer["customer<br/>고객"]
            Product["product<br/>상품 · 가입 규칙"]
            Contract["contract<br/>계약 접수 · 상태"]
            UW["underwriting<br/>심사"]
            Batch["batch<br/>Job · Step · 재처리"]
            Reporting["reporting<br/>통계 조회"]
            Layers["각 기능의 계층<br/>api → application → domain<br/>→ infrastructure.persistence"]
            Mapper["MyBatis Mapper 인터페이스<br/>+ mapper/<기능>/*.xml"]
            Common --> Layers
            Customer --> Layers
            Product --> Layers
            Contract --> Layers
            UW --> Layers
            Batch --> Layers
            Reporting --> Layers
            Layers --> Mapper
        end

        Flyway["Flyway 마이그레이션<br/>V1 Batch 메타데이터<br/>V2 업무 스키마<br/>V3 교육용 Seed"]
        DB[("H2 Oracle 호환 모드<br/>로컬 파일: ./data/localdb")]
        BatchMeta[("Spring Batch 메타데이터")]
        Business[("업무 테이블 10개")]

        Mapper --> Business
        Batch --> BatchMeta
        Flyway --> DB
        DB --- BatchMeta
        DB --- Business
    end

    Dev --> Client
    Client -->|"HTTP · 고객 API 구현 / 나머지 계획"| App
    Console -->|"SQL 실습"| DB
    Batch -. "같은 DB 트랜잭션 자원 사용" .-> Business

    classDef implemented fill:#e7f5e8,stroke:#39804a,color:#163d20;
    classDef partial fill:#e8f0fe,stroke:#5579b8,color:#1f3154,stroke-dasharray:4 3;
    classDef planned fill:#fff3d6,stroke:#b78518,color:#4d390a,stroke-dasharray:5 5;
    classDef storage fill:#e8f0fe,stroke:#5579b8,color:#1f3154;
    class Flyway,DB,BatchMeta,Business implemented;
    class Customer,Layers,Mapper partial;
    class Common,Product,Contract,UW,Batch,Reporting planned;
    class Client,Console storage;
```

### 현재 상태

- **준비됨:** Spring Boot 실행 기반, JDK 21/Gradle, Flyway 마이그레이션, 로컬 H2 파일 DB, 업무 테이블 10개, 교육용 seed 데이터, 기능별 Java 패키지 골격.
- **부분 구현:** 고객 등록·단건 조회 API, DTO, 유스케이스, MyBatis Mapper/XML.
- **아직 구현할 부분:** 상품·계약·심사 API, 나머지 도메인 유스케이스, Spring Batch Job/Step, 통계 기능.
- 초록색은 DB/마이그레이션 기반, 노란색 점선은 학습 목표 아키텍처입니다. 패키지 폴더가 있다고 해당 기능 코드까지 구현된 것은 아닙니다.
- MyBatis XML은 `src/main/resources/mapper/<기능>/`에 두고, Mapper 인터페이스의 전체 이름을 `namespace`로 사용합니다.

## 2. 현재 준비된 데이터의 업무 흐름

현재 프로젝트에는 가입설계/가입설계 상세 테이블이 없습니다. V3 시드가 접수된 것처럼 `TB_CONTRACT`에 1,000건을 미리 넣어 두므로, 학습용 검증 배치는 새 계약을 만드는 흐름이 아니라 기존 `RECEIVED` 계약을 읽어 검증하는 것부터 시작하는 게 자연스럽습니다.

```mermaid
flowchart LR
    Customer["TB_CUSTOMER<br/>고객 기준정보"]
    Product["TB_PRODUCT<br/>상품 기준정보"]
    Rule["TB_PRODUCT_RULE<br/>연령·가입금액·요율 기준"]
    Contract["TB_CONTRACT<br/>접수된 청약성 계약 1,000건<br/>초기 상태 RECEIVED"]
    Validation["검증 Job (구현 예정)<br/>고객·상품·규칙·금액 확인"]
    Underwriting["TB_UNDERWRITING<br/>계약별 심사 상태"]
    History["TB_CONTRACT_HIST<br/>상태 변경 이력"]
    Job["TB_BATCH_JOB<br/>Job 실행 요약"]
    Detail["TB_BATCH_DETAIL<br/>계약별 처리 결과"]
    Error["TB_ERROR_LOG<br/>기술/처리 오류와 조치"]
    Stat["TB_DAILY_STAT<br/>상품·상태별 집계 결과"]

    Customer --> Contract
    Product --> Rule
    Product --> Contract
    Rule --> Contract
    Contract --> Validation
    Validation --> Contract
    Validation --> Underwriting
    Validation --> History
    Validation --> Job
    Job --> Detail
    Contract --> Detail
    Validation -. "기술적 실패 시 기록" .-> Error
    Contract --> Stat
    Product --> Stat
```

### 현재 시드 데이터의 의미

- 고객 10건, 상품 3건, 상품 가입 규칙 3건이 준비됩니다.
- 계약은 1,000건이며 초기 `CONTRACT_STATUS`는 모두 `RECEIVED`; 심사 행도 계약마다 만들어져 `PENDING`으로 시작합니다.
- 계약은 고객 10명과 상품 3개에 분배된 검증용 자료입니다. 일부 가입금액/나이는 상품 규칙을 벗어나도록 의도되어 있어 배치 검증 연습에 사용할 수 있습니다.
- 계약 이력, 업무 Batch 실행/상세, 오류 로그, 일별 통계는 초기 Seed 단계에서는 비어 있을 수 있습니다. 실제 검증 Job 구현 전까지 배치가 자동으로 돌지는 않습니다.
- `TB_DAILY_STAT`은 입력 테이블이 아니라 계약 처리 후 집계해서 채우는 결과 테이블입니다.

## 3. 신계약 업무 흐름도

아래는 이후 API와 배치를 구현할 때 사용할 **제안 흐름**입니다. 상태 전이와 실패 응답은 실제 구현 전에 과제별로 확정해야 합니다.

```mermaid
flowchart TD
    Start([고객/상품 준비])
    Request["계약 접수 API<br/>고객 · 상품 · 적용 규칙 · 가입금액"]
    Idempotency{"idempotency key<br/>중복 여부"}
    Check["입력 및 업무 규칙 확인<br/>고객/상품 상태 · 규칙 유효기간<br/>가입 연령 · 가입금액 범위"]
    Invalid["요청 오류 또는 업무 판정 결과 반환<br/>오류·사유 기록 정책은 설계"]
    Save["트랜잭션으로 저장<br/>TB_CONTRACT<br/>TB_UNDERWRITING (PENDING)<br/>TB_CONTRACT_HIST"]
    Received["RECEIVED"]
    ValidateJob["신계약 검증 Job<br/>대상 조회 → 판정 → 결과 기록"]
    Validated["VALIDATED"]
    UnderReview["UNDER_REVIEW"]
    Decision{"심사 결과"}
    Approved["APPROVED"]
    Rejected["REJECTED"]
    ConfirmJob["승인 계약 확정 Job<br/>멱등 처리"]
    Confirmed["CONFIRMED"]
    Failed["기술 오류<br/>ERROR_LOG + BATCH_DETAIL"]
    Retry["재처리 Job<br/>재시도 가능 여부 · 횟수 확인"]
    Report["일별 통계 계산/조회<br/>상품 · 상태 · 업무일"]
    Done([처리 결과 확인])

    Start --> Request --> Idempotency
    Idempotency -->|"새 요청"| Check
    Idempotency -->|"중복 키"| Invalid
    Check -->|"유효"| Save --> Received --> ValidateJob --> Validated --> UnderReview
    Check -->|"검증 실패"| Invalid
    ValidateJob -. "기술적 실패" .-> Failed
    UnderReview --> Decision
    Decision -->|"승인"| Approved --> ConfirmJob --> Confirmed
    Decision -->|"반려"| Rejected
    ConfirmJob -. "기술적 실패" .-> Failed
    Failed --> Retry
    Retry -->|"재처리 가능"| ValidateJob
    Retry -->|"재처리 불가/횟수 초과"| Done
    Confirmed --> Report --> Done
    Rejected --> Report

    classDef proposed fill:#fff3d6,stroke:#b78518,color:#4d390a,stroke-dasharray:5 5;
    class Start,Request,Idempotency,Check,Invalid,Save,Received,ValidateJob,Validated,UnderReview,Decision,Approved,Rejected,ConfirmJob,Confirmed,Failed,Retry,Report,Done proposed;
```

### 업무 흐름과 상태

제안하는 정상 흐름은 다음과 같습니다.

```text
RECEIVED → VALIDATED → UNDER_REVIEW → APPROVED → CONFIRMED
                                      └→ REJECTED
기술적 처리 오류 → ERROR → 오류 확인 및 정책에 따른 재처리
```

- 중복 요청은 `TB_CONTRACT.IDEMPOTENCY_KEY`의 UNIQUE 제약으로 보호할 수 있습니다. 중복 키에 기존 결과를 돌려줄지 충돌 응답을 줄지는 API 계약으로 정합니다.
- 계약 접수, 심사 대기 생성, 최초 상태 이력은 한 트랜잭션으로 저장하는 설계를 권장합니다.
- 상품 규칙 위반 같은 **업무 판정**과 DB/네트워크 같은 **기술 오류**를 같은 재시도 대상으로 취급하지 않습니다.
- `APPROVED`와 `CONFIRMED`는 다릅니다. 승인 후 확정 단계에서 중복 처리되지 않도록 설계합니다.
- 계약 접수부터 배치까지의 흐름은 계획입니다. 현재 실행 가능한 업무 API는 고객 등록·단건 조회이며, 업무 Job은 아직 없습니다.

## 4. 업무 데이터 ERD

ERD는 `V2__business_schema.sql`의 실제 테이블과 키 관계를 요약합니다. 필드는 핵심 업무 필드만 표시했습니다.

```mermaid
erDiagram
    TB_CUSTOMER {
        NUMBER customer_id PK
        VARCHAR customer_no UK
        VARCHAR customer_name
        DATE birth_date
        VARCHAR customer_status
    }

    TB_PRODUCT {
        NUMBER product_id PK
        VARCHAR product_code UK
        VARCHAR product_name
        VARCHAR product_status
    }

    TB_PRODUCT_RULE {
        NUMBER product_rule_id PK
        NUMBER product_id FK
        NUMBER min_age
        NUMBER max_age
        NUMBER min_coverage
        NUMBER max_coverage
        NUMBER premium_rate
        DATE effective_from
        DATE effective_to
    }

    TB_CONTRACT {
        NUMBER contract_id PK
        VARCHAR contract_no UK
        NUMBER customer_id FK
        NUMBER product_id FK
        NUMBER product_rule_id FK
        VARCHAR idempotency_key UK
        NUMBER coverage_amount
        NUMBER monthly_premium
        VARCHAR contract_status
        NUMBER version_no
    }

    TB_UNDERWRITING {
        NUMBER underwriting_id PK
        NUMBER contract_id FK,UK
        VARCHAR decision_status
        VARCHAR decision_reason
        VARCHAR reviewed_by
        TIMESTAMP reviewed_at
    }

    TB_CONTRACT_HIST {
        NUMBER contract_hist_id PK
        NUMBER contract_id FK
        VARCHAR from_status
        VARCHAR to_status
        VARCHAR changed_by
        TIMESTAMP changed_at
    }

    TB_BATCH_JOB {
        NUMBER batch_job_id PK
        NUMBER spring_job_execution_id
        VARCHAR job_code
        DATE business_date
        VARCHAR run_status
        NUMBER read_count
        NUMBER write_count
        NUMBER fail_count
    }

    TB_BATCH_DETAIL {
        NUMBER batch_detail_id PK
        NUMBER batch_job_id FK
        NUMBER contract_id FK
        VARCHAR item_status
        NUMBER attempt_count
        VARCHAR error_code
    }

    TB_ERROR_LOG {
        NUMBER error_log_id PK
        NUMBER contract_id FK
        NUMBER batch_job_id FK
        VARCHAR error_type
        VARCHAR error_code
        CHAR retryable
        VARCHAR resolution_status
    }

    TB_DAILY_STAT {
        NUMBER daily_stat_id PK
        DATE business_date
        NUMBER product_id FK
        VARCHAR contract_status
        NUMBER contract_count
        NUMBER total_coverage
        NUMBER total_monthly_premium
    }

    TB_CUSTOMER ||--o{ TB_CONTRACT : applies
    TB_PRODUCT ||--o{ TB_PRODUCT_RULE : defines
    TB_PRODUCT ||--o{ TB_CONTRACT : selected_for
    TB_PRODUCT_RULE ||--o{ TB_CONTRACT : priced_by
    TB_CONTRACT ||--o| TB_UNDERWRITING : has_decision
    TB_CONTRACT ||--o{ TB_CONTRACT_HIST : records_changes
    TB_BATCH_JOB ||--o{ TB_BATCH_DETAIL : contains
    TB_CONTRACT ||--o{ TB_BATCH_DETAIL : processed_as
    TB_CONTRACT o|--o{ TB_ERROR_LOG : may_have
    TB_BATCH_JOB o|--o{ TB_ERROR_LOG : may_create
    TB_PRODUCT ||--o{ TB_DAILY_STAT : summarized_by
```

### 관계 읽는 법

- 한 고객은 여러 계약을 가질 수 있습니다. 각 계약은 고객 한 명, 상품 한 개, 적용 규칙 한 개를 참조합니다.
- 상품 규칙은 상품별 적용 기간을 가집니다. 계약에는 접수 당시 적용한 `PRODUCT_RULE_ID`를 저장합니다.
- 계약당 심사 행은 UNIQUE 제약으로 최대 한 건입니다. 최초 상태는 `PENDING`입니다.
- 계약 상태 변경 이력은 계약 한 건에 여러 건이 연결됩니다.
- 배치 Job의 한 실행은 여러 계약 상세를 처리할 수 있고, 같은 Job 안에서 계약은 UNIQUE 제약으로 한 번만 나타납니다.
- 오류 로그의 계약/Job 참조는 nullable입니다. 업무 어디서 오류가 났는지에 따라 하나 또는 둘 다 없을 수 있습니다.
- 일별 통계는 원본 계약을 보관하는 테이블이 아니라 업무일·상품·계약상태 단위 집계입니다. 이 세 컬럼 조합은 UNIQUE입니다.

### 테이블별 업무 의미와 처리 기준

| 테이블 | 업무상 역할 | 주요 데이터·제약 | 업무 처리 시 확인할 점 |
|---|---|---|---|
| `TB_CUSTOMER` | 계약 신청의 고객 기준정보 | 고객번호 UNIQUE, 생년월일 필수, 상태 `ACTIVE/INACTIVE` | 신청 당시 고객 상태와 생년월일로 기준 나이를 계산합니다. 연락처는 선택값입니다. |
| `TB_PRODUCT` | 판매 가능한 상품의 마스터 | 상품 코드 UNIQUE, 상태 `ACTIVE/INACTIVE` | 상품이 활성 상태인지 확인합니다. 상품 이름과 상태는 상품별 가입 규칙 자체를 대체하지 않습니다. |
| `TB_PRODUCT_RULE` | 상품 가입 가능 조건과 교육용 요율 | 상품 FK, 나이 최소/최대, 가입금액 최소/최대, 적용 시작/종료일, 활성 상태, 상품+시작일 UNIQUE | 신청일에 유효한 규칙을 선택해야 합니다. `MIN_AGE <= MAX_AGE`, 금액 범위, 비음수 요율을 DB가 검사합니다. |
| `TB_CONTRACT` | 현재 모델에서는 접수된 청약/계약의 업무 원장 | 계약번호·멱등 키 UNIQUE, 고객/상품/규칙 FK, 신청일, 가입금액, 보험료, 상태, 버전 | 검증 Job의 대상입니다. 상태 변경 시 허용 전이, 중복 요청, 버전 조건을 검사하고 이력과 원자적으로 저장합니다. |
| `TB_UNDERWRITING` | 계약의 심사 판정 | 계약 FK UNIQUE, `PENDING/APPROVED/REJECTED`, 사유·심사자·시각 | 현재 스키마는 계약당 심사 레코드를 최대 한 건 허용합니다. 여러 차례 심사 이력이 필요해지면 별도 심사 이력 구조를 검토합니다. |
| `TB_CONTRACT_HIST` | 계약 상태가 바뀐 감사성 이력 | 계약 FK, 이전/이후 상태, 변경자, 이유, 변경 시각 | 상태 UPDATE와 이력 INSERT를 같은 트랜잭션으로 처리합니다. |
| `TB_BATCH_JOB` | 업무 관점의 Job 실행 요약 | Job 코드, 업무일, 실행 상태, read/write/skip/fail 건수, 시각 | 실행 한 건의 운영 결과를 봅니다. Spring Batch 메타 테이블과 중복 역할이 아닙니다. |
| `TB_BATCH_DETAIL` | Job 한 번이 다룬 계약별 결과 | Job/계약 FK, 항목 상태, 시도 횟수, 오류 요약, Job+계약 UNIQUE | 어떤 계약이 성공/실패/재시도 상태인지 추적합니다. UNIQUE는 같은 Job 안에서 중복 상세 생성 방지에 도움을 줍니다. |
| `TB_ERROR_LOG` | 운영 조치가 필요한 오류와 해결 상태 | 선택적 계약/Job FK, 오류 유형/코드/메시지, 재시도 가능 여부, 조치 상태 | 업무 규칙 미충족과 시스템 장애를 분류합니다. 잘못된 입력을 시스템 오류처럼 무조건 재시도하지 않습니다. |
| `TB_DAILY_STAT` | 일자·상품·계약상태별 집계 스냅샷 | 업무일, 상품 FK, 상태, 계약 건수/가입금액/보험료 합계, 그룹 UNIQUE | 원본 계약에서 재계산 가능한 파생 데이터입니다. 재실행 시 중복 합산되지 않도록 그룹 단위 덮어쓰기/Upsert 등 정책이 필요합니다. |

### 상태값을 업무 처리에 연결하기

| 대상 | 허용 상태 | 업무에서 읽는 의미 |
|---|---|---|
| 고객·상품·상품 규칙 | `ACTIVE`, `INACTIVE` | 신규 접수에 사용할 수 있는지 판단하는 마스터 상태 |
| 계약 | `RECEIVED` | 접수됨. 검증 Job 대상 후보 |
| 계약 | `VALIDATED` | 기본 가입 규칙 검증 통과 |
| 계약 | `UNDER_REVIEW` | 심사 대기/진행 중 |
| 계약 | `APPROVED`, `REJECTED` | 심사 결과 |
| 계약 | `CONFIRMED` | 승인 후 확정 처리 완료 |
| 계약 | `ERROR` | 기술적 처리 실패 등 별도 조사가 필요한 상태. 업무 규칙 위반과 구분 |
| 심사 | `PENDING`, `APPROVED`, `REJECTED` | 계약의 심사 판정. 계약 상태와 같은 트랜잭션으로 일관되게 변경 |
| 업무 Job | `STARTED`, `COMPLETED`, `FAILED`, `STOPPED` | Job 한 번의 실행 결과 |
| 업무 상세 | `PENDING`, `SUCCESS`, `FAILED`, `RETRY` | 해당 Job 실행에서 계약 한 건을 처리한 결과 |
| 오류 해결 | `OPEN`, `RETRYING`, `RESOLVED`, `IGNORED` | 오류 건의 운영 조치 진행 상태 |

상태 목록은 CHECK 제약으로 제한하지만, **어떤 상태에서 어떤 상태로 이동할 수 있는지**는 DB가 자동으로 보장하지 않습니다. 예를 들어 `RECEIVED → VALIDATED`만 허용할지, `REJECTED → RECEIVED` 재접수를 허용할지 등을 유스케이스에서 명시적으로 검사하고 테스트해야 합니다.

### 현재 모델에서 특히 주의할 설계 포인트

1. **가입설계 단계는 아직 없음:** `TB_PROPOSAL` 또는 설계 상세 테이블이 없습니다. 지금의 1,000건은 가입설계를 배치가 계약으로 변환한 결과가 아니라, 이미 `TB_CONTRACT`에 저장된 테스트 청약 데이터입니다.
2. **계약 원장의 의미:** `TB_CONTRACT`는 `RECEIVED`부터 `CONFIRMED`까지 여러 상태를 가져 청약 접수와 체결 상태를 한 테이블에서 다룹니다. 교육 범위를 단순하게 하려는 모델입니다. 실제에 가까운 흐름으로 확장할 때는 청약 원장과 체결된 증권/계약 원장의 경계를 분명히 합니다.
3. **한 계약의 담보 구조:** 현재는 `TB_CONTRACT`에 가입금액과 월 보험료가 각각 한 쌍만 있습니다. 주계약+여러 특약을 표현하려면 `TB_CONTRACT_COVERAGE` 같은 계약 상세 테이블이 필요합니다.
4. **계약자와 피보험자:** 현재는 `CUSTOMER_ID` 하나만 있어 계약자와 피보험자가 다른 경우나 한 계약의 복수 피보험자를 모델링하지 않습니다.
5. **적용 규칙의 일관성:** FK는 `PRODUCT_RULE_ID`가 존재하는지만 보장합니다. 계약의 `PRODUCT_ID`와 해당 규칙 행의 `PRODUCT_ID`가 같은지, 신청일이 규칙 유효기간 안인지 애플리케이션/SQL에서 추가 검증해야 합니다.
6. **규칙 변경 이력:** 과거 계약이 참조하는 상품 규칙을 덮어쓰면 재현성이 깨질 수 있습니다. 적용된 규칙은 불변으로 취급하고 변경은 새 유효기간 행으로 관리하는 방식이 적절합니다.
7. **낙관적 잠금:** `VERSION_NO` 컬럼만으로 동시성 제어가 자동으로 되는 것은 아닙니다. UPDATE 조건에 현재 버전을 포함하고 버전을 증가시키며, 영향 행이 0이면 충돌로 처리해야 합니다.
8. **업무일 정의:** `BUSINESS_DATE`가 접수일 기준인지 배치 실행일 기준인지 Job별로 정해야 합니다. 통계의 날짜 기준과 재실행 정책도 함께 고정합니다.

### 업무 흐름을 SQL로 확인하는 예

H2 Console에서 먼저 조회 결과를 확인한 뒤, 검증된 SQL을 MyBatis XML로 옮깁니다.

**계약 한 건의 고객·상품·규칙·심사 연결 확인**

```sql
SELECT
    C.CONTRACT_NO,
    CU.CUSTOMER_NO,
    CU.CUSTOMER_NAME,
    P.PRODUCT_CODE,
    R.MIN_AGE,
    R.MAX_AGE,
    R.MIN_COVERAGE,
    R.MAX_COVERAGE,
    C.COVERAGE_AMOUNT,
    C.MONTHLY_PREMIUM,
    C.CONTRACT_STATUS,
    U.DECISION_STATUS
FROM TB_CONTRACT C
JOIN TB_CUSTOMER CU ON CU.CUSTOMER_ID = C.CUSTOMER_ID
JOIN TB_PRODUCT P ON P.PRODUCT_ID = C.PRODUCT_ID
JOIN TB_PRODUCT_RULE R ON R.PRODUCT_RULE_ID = C.PRODUCT_RULE_ID
LEFT JOIN TB_UNDERWRITING U ON U.CONTRACT_ID = C.CONTRACT_ID
WHERE C.CONTRACT_NO = 'APP-1';
```

심사 행이 아직 없는 계약도 포함해야 하므로 심사 연결은 `LEFT JOIN`으로 둡니다. 규칙 유효기간/상태와 계약 상품이 일치하는지, 금액 범위 안에 있는지는 조회 컬럼을 추가해 판정 후보를 찾습니다.

**상품·계약 상태별 접수 건수와 금액 합계**

```sql
SELECT
    P.PRODUCT_CODE,
    C.CONTRACT_STATUS,
    COUNT(*) AS CONTRACT_COUNT,
    SUM(C.COVERAGE_AMOUNT) AS TOTAL_COVERAGE,
    SUM(C.MONTHLY_PREMIUM) AS TOTAL_MONTHLY_PREMIUM
FROM TB_CONTRACT C
JOIN TB_PRODUCT P ON P.PRODUCT_ID = C.PRODUCT_ID
GROUP BY P.PRODUCT_CODE, C.CONTRACT_STATUS
ORDER BY P.PRODUCT_CODE, C.CONTRACT_STATUS;
```

이 결과는 원본 계약을 집계한 값입니다. 이를 `TB_DAILY_STAT`에 저장하는 집계 Job을 만들 경우, 업무일의 정의와 재실행 시 같은 그룹을 어떻게 갱신할지 먼저 정합니다.

**실패 상세와 운영 오류 확인**

```sql
SELECT
    J.BATCH_JOB_ID,
    J.JOB_CODE,
    J.BUSINESS_DATE,
    J.RUN_STATUS,
    D.CONTRACT_ID,
    D.ITEM_STATUS,
    D.ATTEMPT_COUNT,
    D.ERROR_CODE AS DETAIL_ERROR_CODE,
    E.ERROR_TYPE,
    E.ERROR_CODE,
    E.RETRYABLE,
    E.RESOLUTION_STATUS
FROM TB_BATCH_JOB J
JOIN TB_BATCH_DETAIL D ON D.BATCH_JOB_ID = J.BATCH_JOB_ID
LEFT JOIN TB_ERROR_LOG E
    ON E.BATCH_JOB_ID = J.BATCH_JOB_ID
   AND E.CONTRACT_ID = D.CONTRACT_ID
WHERE D.ITEM_STATUS IN ('FAILED', 'RETRY')
ORDER BY J.BATCH_JOB_ID, D.CONTRACT_ID;
```

이 조회는 실행 상세와 오류 로그를 연결해 재처리 후보를 살펴보는 예입니다. 실제 운영에서는 동일 계약/Job에 오류 로그가 여러 건 생길 수 있으므로 결과 행 수가 늘어날 수 있고, 오류 식별 키와 최신 오류 선택 기준을 정해야 합니다.

## 5. Spring Batch 실행 이력

Spring Batch의 프레임워크 메타데이터와 업무 배치 이력은 목적이 다릅니다.

```mermaid
flowchart LR
    Instance["BATCH_JOB_INSTANCE<br/>Job 이름 + 식별 파라미터"]
    Execution["BATCH_JOB_EXECUTION<br/>실행 상태 · 시작/종료"]
    Params["BATCH_JOB_EXECUTION_PARAMS"]
    JobContext["BATCH_JOB_EXECUTION_CONTEXT"]
    Step["BATCH_STEP_EXECUTION<br/>읽기/쓰기/커밋/Skip 수"]
    StepContext["BATCH_STEP_EXECUTION_CONTEXT"]
    BusinessJob["TB_BATCH_JOB<br/>업무일 · 업무 실행 결과"]
    Detail["TB_BATCH_DETAIL<br/>계약별 처리 결과 · 재시도 횟수"]
    Error["TB_ERROR_LOG<br/>업무 오류 · 재처리 상태"]
    Contract["TB_CONTRACT<br/>업무 계약 상태"]

    Instance --> Execution
    Execution --> Params
    Execution --> JobContext
    Execution --> Step
    Step --> StepContext
    Execution -. "SPRING_JOB_EXECUTION_ID 값으로 연결<br/>업무 테이블의 FK 제약은 없음" .-> BusinessJob
    BusinessJob --> Detail
    Detail --> Contract
    BusinessJob --> Error
    Detail -. "오류 상세는 필요 시 참조" .-> Error
```

- `BATCH_*` 메타 테이블은 Spring Batch가 Job/Step 재시작과 실행 상태를 관리합니다.
- `TB_BATCH_*` 테이블은 업무일 기준 실행 및 계약별 처리 결과를 추적하기 위한 업무 모델입니다.
- `TB_BATCH_JOB.SPRING_JOB_EXECUTION_ID`는 현재 물리 FK가 아닙니다. 실행 ID를 저장하는 업무상 연결입니다.
- 상세의 `ATTEMPT_COUNT`, 오류의 `RETRYABLE`/`RESOLUTION_STATUS`는 재처리 정책을 구현할 때 사용합니다.

## 6. 패키지 책임과 요청 방향

```mermaid
flowchart LR
    Http["HTTP Request/Response"]
    Api["<기능>.api<br/>Controller · Request/Response DTO"]
    App["<기능>.application<br/>유스케이스 · 트랜잭션 경계"]
    Domain["<기능>.domain<br/>상태 · 업무 규칙"]
    Port["<기능>.infrastructure.persistence<br/>Mapper 인터페이스 · DB Row"]
    Xml["resources/mapper/<기능>/*.xml<br/>SQL"]
    DB[("H2 DB")]

    Http --> Api --> App
    App --> Domain
    App --> Port --> Xml --> DB
    Common["common<br/>공통 설정 · 예외 · 웹 처리"]
    Common -. "필요한 기능에서 사용" .-> Api
    Common -.-> App

    classDef implemented fill:#e7f5e8,stroke:#39804a,color:#163d20;
    classDef partial fill:#e8f0fe,stroke:#5579b8,color:#1f3154,stroke-dasharray:4 3;
    classDef planned fill:#fff3d6,stroke:#b78518,color:#4d390a,stroke-dasharray:5 5;
    class Http,Api,App,Domain,Port,Xml partial;
    class DB implemented;
    class Common planned;
```

- `api`는 HTTP 계약과 상태 코드 변환을 맡습니다.
- `application`은 유스케이스 순서와 트랜잭션 경계를 정합니다.
- `domain`은 상태 전이와 가입/심사 같은 업무 규칙을 표현합니다.
- `infrastructure.persistence`와 XML Mapper는 저장·조회 방식에 집중합니다.
- DTO, Domain, DB Row를 같은 모델로 무조건 공유하지 않습니다. 각 경계에서 필요한 데이터를 명시적으로 변환합니다.

## 7. 개발 순서 한눈에 보기

| 차수 | 기능 | 주요 데이터 | 완료 방향 |
|---|---|---|---|
| 기반 | Flyway, H2, 시드 데이터, SQL 워밍업 | Batch 메타데이터, 업무 테이블 10개 | 스키마 관계와 조회 결과 설명 |
| 1차 | 고객·상품·가입규칙 | `TB_CUSTOMER`, `TB_PRODUCT`, `TB_PRODUCT_RULE` | 조회/등록 API 및 XML Mapper |
| 2차 | 계약 접수·검증·심사 | `TB_CONTRACT`, `TB_UNDERWRITING`, `TB_CONTRACT_HIST` | 트랜잭션, 중복 요청, 상태 전이 |
| 3차 | 확정·배치·재처리·통계 | `TB_BATCH_*`, `TB_ERROR_LOG`, `TB_DAILY_STAT` | 멱등 처리, 재시작, 집계 정합성 |

기능을 구현한 뒤 각 단계의 API 호출, SQL 결과, 테스트, Batch 실행 이력을 함께 검증합니다. 현재 구현 여부와 앞으로 할 과제는 [README-ASSIGNMENTS.md](./README-ASSIGNMENTS.md)를 참고하세요.
