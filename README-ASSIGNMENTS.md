# Mini Insurance Core 과제

이 문서는 Mini Insurance Core를 학습자가 직접 완성하기 위한 과제 계획입니다. 단순 개념 복습에서 끝내지 않고, **기본기·기존 스키마 분석 → 1차 마스터 데이터 → 2차 신계약 업무 → 3차 배치·운영 기능** 순서로 실행 가능한 시스템을 만듭니다.

- 개발 환경 설치·실행 방법: [README.md](./README.md)
- 학습 순서·개념·패키지 구조: [LEARNING.md](./LEARNING.md)
- 이 문서: 직접 작성할 SQL·코드·테스트와 제출할 결과

과제는 교육용 가상 규칙으로 진행합니다. 실제 보험사 업무 규칙이나 실제 고객 데이터를 사용하지 않습니다. 기능은 실행 가능한 코드로 한 수직 기능씩 추가합니다. 학습자는 파일 순서대로 직접 따라 작성하고, 실행 결과와 함께 동작 원리를 설명하거나 리뷰를 요청합니다.

## 제출 및 리뷰 방법

각 과제에서 다음을 준비합니다.

1. 설계 이유와 가정
2. 직접 작성한 SQL 또는 코드
3. 실행한 명령과 테스트 결과
4. 정상·오류·경계 조건을 확인한 결과
5. 모르는 점이나 리뷰받고 싶은 부분

과제를 완료하면 체크박스를 표시합니다. 체크박스는 학습자가 검증을 마친 뒤 직접 바꿉니다.

## 전체 개발 목표와 공통 진행 방식

최종적으로 고객·상품 관리, 계약 접수, 심사/승인/반려, 계약 확정, 배치 실행·이력, 실패 재처리, 통계, 변경 이력 및 오류 조회를 REST API와 MyBatis XML로 연결합니다. 각 개발 차수는 아래 순서를 반복합니다.

1. 업무 규칙과 API/데이터 계약을 먼저 문장으로 정의한다.
2. 영향받는 테이블·제약조건·SQL을 확인한다.
3. Mapper SQL을 H2 Console에서 직접 실행해 예상 결과를 정한다.
4. 학습자가 domain → application → persistence → API 순서로 구현한다.
5. 단위/통합 테스트와 `.http` 요청으로 검증한다.
6. 실패·경계·중복·재실행 조건을 점검하고 코드 리뷰를 받는다.

VS Code의 **Testing** 패널 또는 테스트 메서드 위 **Run Test / Debug Test**로 개별 JUnit 테스트를 빠르게 실행합니다. 테스트 클래스 전체를 Gradle로 실행하려면:

```powershell
.\gradlew.bat --offline test --tests "com.study.batch_partice.BatchParticeApplicationTests"
```

`.vscode/tasks.json`의 `Gradle: focused test (offline)` 작업은 테스트 클래스 전체 이름을 물어보고 같은 Gradle 필터를 실행합니다. 전체 테스트 및 Checkstyle 검증은 `.\gradlew.bat --offline check` 또는 `.\gradlew.bat --offline build`로 수행합니다.

API 경로와 업무 규칙은 교육용 제안입니다. 구현 전 요청/응답, 상태코드, 중복 기준을 합의하고 실제 보험사 기준으로 오해되지 않게 문서화합니다.

## 0. 환경·저장소 확인

- [ ] `.\scripts\prepare-offline.ps1`을 실행하고 오프라인 준비 완료 메시지를 확인한다.
- [ ] `.\gradlew.bat --offline build`와 `.\gradlew.bat --offline test`를 실행한다.
- [ ] Git 작업 트리와 브랜치를 확인하고 환경 기준 커밋이 원격에 있는지 확인한다.
- [ ] `.gitignore`가 `/data/`와 빌드 산출물을 제외하고 VS Code 설정은 포함하는지 확인한다.
- [ ] 핫스팟을 끈 상태에서 앱이 실행되고 H2 Console에 접속되는지 확인한다.

**완료 기준:** 오프라인 빌드·테스트 성공. 로컬 H2 파일이나 회사 자료가 Git 변경 목록에 나타나지 않음.

## 1. Java 기본기와 기존 스키마 읽기 — 12/16~17

### 먼저 이해할 개념: DTO

DTO(Data Transfer Object)는 API 요청/응답처럼 **경계를 넘어 데이터를 전달하기 위한 객체**입니다. 오늘은 개념만 구분하고 DTO 구현은 Spring MVC를 다루는 12/20~21 과제에서 직접 합니다.

- `CreateContractRequest`: 외부 요청의 입력값을 받는 요청 DTO
- `ContractResponse`: 외부에 공개할 결과만 담는 응답 DTO
- Domain 객체: 계약 상태와 업무 규칙을 표현
- Persistence Row/Mapper 모델: DB 컬럼 및 조회 결과를 표현

DTO는 DB 테이블 전체를 그대로 복사하거나 업무 상태 전이를 수행하는 객체가 아닙니다. 예를 들어 계약 접수 요청에는 고객 식별자, 상품 식별자, 가입금액처럼 요청자가 제공할 입력을 검토하고, 계약번호·보험료·상태처럼 서버가 결정할 값은 요청자가 임의로 지정하지 않도록 설계합니다. 실제 필드와 검증 기준은 API 계약을 합의한 뒤 정합니다.

### Java 실습

이번 실습은 완성 기능이 아니라 클래스·생성자·캡슐화·컬렉션 복습용 작은 모델 하나를 만듭니다.

#### 1단계 시범: 가상 보험료 두 항목 더하기

아래는 두 가상 보험료 항목 `0.1`과 `0.2`를 각각 `double`과 `BigDecimal`로 더하는 실행 가능한 Java 예제입니다. 실제 보험료 규칙이 아닌 숫자 표현 차이만 확인합니다.

**예제 파일:** `src/test/java/com/study/batch_partice/learning/BigDecimalVsDoubleDemo.java`

프로젝트 루트에서 소스를 컴파일하고 실행합니다.

```powershell
.\gradlew.bat --offline testClasses
java -cp ".\build\classes\java\test;.\build\classes\java\main" com.study.batch_partice.learning.BigDecimalVsDoubleDemo
```

소스를 수정할 때마다 아래처럼 두 단계를 이어서 실행하면 됩니다. Gradle은 변경된 소스가 있을 때 다시 컴파일합니다.

```powershell
.\gradlew.bat --offline testClasses
if ($LASTEXITCODE -eq 0) {
    java -cp ".\build\classes\java\test;.\build\classes\java\main" com.study.batch_partice.learning.BigDecimalVsDoubleDemo
}
```

코드를 바꾸지 않고 같은 예제를 다시 실행할 때는 두 번째 `java -cp ...` 명령만 실행해도 됩니다. 새 클래스를 만들었거나 파일을 수정했다면 먼저 `testClasses`로 다시 컴파일합니다.

예상 출력:

```text
double sum: 0.30000000000000004
BigDecimal sum: 0.3
```

`double`은 10진 소수를 2진 부동소수점으로 근사 표현하므로 이 예제에서 오차가 보입니다. `BigDecimal`은 문자열 생성자로 10진 값을 전달해 정확히 더합니다. `BigDecimal`은 불변 객체라 `add`는 새 결과를 반환하며, `new BigDecimal(0.1)`처럼 double에서 생성하면 이미 근사된 값을 가져오므로 피합니다.

**따라 할 실습:** 예제 파일에서 숫자 두 개를 다른 소수로 바꾸고 다시 실행합니다. 출력값을 기록하고 왜 차이가 생기는지 자신의 말로 2~3문장 설명합니다. 이어서 금액 필드와 생성자를 가진 작은 교육용 가입금액 모델을 작성합니다. 아직 실제 보험료 산식이나 반올림 정책은 정하지 않습니다.

- [ ] `BigDecimal`과 `double` 예제 소스를 직접 실행하고 숫자를 바꿔 결과를 설명한다.
- [ ] `BigDecimal` 금액 필드와 생성자를 가진 교육용 가입금액 모델 초안을 작성한다.
- [ ] 금액이 null 또는 0 이하일 때 어떻게 처리할지 설계하고 설명한다.
- [ ] 상품 가입금액 최소/최대 경계를 비교하는 메서드의 입력·출력 계약을 적는다.
- [ ] 먼저 경계값 예시를 표로 작성하고, 그중 2~3개를 JUnit 테스트로 검증한다.
- [ ] 고객 목록을 `List`로 다루는 작은 예를 만들고, 중복 허용 여부와 `Set`을 선택할 경우의 차이를 설명한다.

**추천 위치:** `src/main/java/com/study/batch_partice/contract/domain/` 및 대응하는 `src/test/java/com/study/batch_partice/contract/domain/`

클래스 이름은 직접 정합니다. DTO와 도메인 객체를 같은 역할로 섞지 말고, 필드·생성자·불변성 선택 이유를 리뷰 때 설명합니다.

### 기존 스키마 읽기와 SQL 워밍업

- [ ] `INFORMATION_SCHEMA`를 사용해 `TB_` 업무 테이블 10개의 이름을 조회한다.
- [ ] 테이블별 데이터 건수를 조회하고 아래 시드 데이터 기준과 대조한다.
  - 고객 10건, 상품 3건, 상품 규칙 3건
  - 계약 1,000건, 심사 1,000건
  - 이력·업무 배치·배치 상세·오류·일별 통계 테이블은 아직 업무 처리 전이므로 비어 있을 수 있음
- [ ] `INFORMATION_SCHEMA`에서 각 업무 테이블의 컬럼명, 자료형, NULL 허용 여부를 조사한다.
- [ ] PK, FK, UNIQUE, CHECK 제약을 조사하고 각 제약이 막는 데이터 오류를 한 문장씩 적는다.
- [ ] 고객→계약, 상품→가입규칙, 계약→심사/이력, 배치→상세 관계를 직접 확인한다.
- [ ] 고객·상품·상품규칙·계약·심사를 JOIN해 계약번호, 고객번호, 상품명, 가입금액, 계약상태, 심사상태를 조회한다.
- [ ] 상품 및 계약 상태별 건수와 가입금액 합계를 집계한다. 그룹별 결과 합이 전체 계약 1,000건과 맞는지 확인한다.
- [ ] 현재 시드 계약은 접수 상태이고 일부는 상품 연령/금액 규칙에서 벗어나도록 생성된 교육용 데이터임을 확인한다. 위반 후보를 찾되 오늘은 상태를 UPDATE하지 않는다.
- [ ] 고객 1명이 여러 계약을 가진 경우와 심사 데이터가 없는 계약을 가정해 JOIN 종류에 따른 결과 차이를 설명한다.
- [ ] 조회 결과 중 계약 한 건을 골라 고객→계약→상품/규칙→심사 관계를 역으로 추적한다.

**SQL 실습 위치:** 저장소 루트 `sql/h2/day-01-schema-review.sql`을 직접 만들고 조회 쿼리와 각 쿼리의 목적을 주석으로 적습니다. Flyway 마이그레이션 파일은 수정하지 않습니다.

### 진행 순서와 결과물

1. 앱이 꺼져 있는지 확인하고 `.\gradlew.bat --offline bootRun`으로 실행한다.
2. H2 Console에 연결해 위 조회 SQL을 하나씩 작성·실행한다.
3. 결과 건수를 실행 전에 예측하고, 실제 결과와 다른 경우 JOIN 조건이나 seed 데이터를 조사한다.
4. Java 모델과 테스트를 작성하고 `.\gradlew.bat --offline test`로 확인한다.
5. H2 Console 연결을 끊고 앱을 `Ctrl+C`로 종료한다.
6. `sql/h2/day-01-schema-review.sql`, Java 클래스/테스트, 관계 요약을 리뷰받는다.

**완료 기준:** 10개 업무 테이블의 키·관계를 말로 설명하고, 직접 작성한 JOIN/집계 결과를 검증하며, 금액 타입과 경계 테스트 선택 이유를 설명할 수 있습니다. 오늘은 DML/DELETE, DTO 구현, API 구현은 하지 않습니다.

## 2. Java 심화·JVM — 12/18~19

- [ ] `BigDecimal`에서 `equals`와 `compareTo`가 scale이 다른 값(`1.0`, `1.00`)을 어떻게 비교하는지 작은 예제로 확인한다.
- [ ] 고객번호를 key로 하는 `HashMap`/`HashSet` 사용 예를 작성하고 `equals`/`hashCode`가 일관되지 않을 때 생기는 조회 문제를 재현한다.
- [ ] 계약번호/가입금액을 담는 간단한 Generic 결과 타입을 설계하고 성공/실패 값을 호출자가 타입 안전하게 처리하도록 한다.
- [ ] 잘못된 입력 같은 업무 오류와 DB 연결 실패 같은 시스템 오류를 구분하고, 각각 어디서 처리할지 설명한다.
- [ ] 같은 계약 목록을 반복문과 Stream으로 필터링·그룹화해 비교하고, 가독성 및 디버깅 관점에서 선택 이유를 적는다.
- [ ] 값이 없을 수 있는 조회에 `Optional`을 적용하되, 필드/DTO/Mapper 반환값에 무조건 전파하지 않고 경계에서 사용하는 기준을 설명한다.
- [ ] 불변 객체와 참조 공유의 차이를 설명하고, 여러 스레드가 같은 mutable 객체를 갱신할 때 생기는 위험을 예로 든다.
- [ ] 로컬 앱을 실행한 상태에서 JDK의 `jcmd -l`로 Java PID를 확인하고, 그 PID를 넣어 `jcmd <PID> GC.heap_info`, `jcmd <PID> Thread.print`를 실행해 JVM 프로세스·Heap·스레드 정보를 관찰한다.
- [ ] 관찰한 Heap이 객체의 전체 수명이나 메모리 누수를 자동으로 증명하지는 않는다는 점을 설명한다.
- [ ] 동일한 계약 접수 요청이 동시에 들어오는 상황을 설계하고, Java 검증만으로 막을 때와 DB UNIQUE/트랜잭션으로 보호할 때의 차이를 정리한다.

**추천 위치:** 언어/JVM 실험은 `src/test/java/com/study/batch_partice/learning/`, 업무 규칙은 기능별 `domain/` 및 대응 테스트 패키지

**완료 기준:** 예제 코드와 실행 결과를 제출하고 각 주제가 업무 코드에서 어떤 결정을 바꾸는지 설명합니다. HashMap/GC/JVM의 내부 동작을 암기하는 대신 관찰 가능한 결과와 한계를 설명합니다.

## 3. Spring MVC·MyBatis·API — 12/20~21

### 고객 조회/등록 수직 기능

- [ ] 고객 API 요청·응답과 검증 조건을 먼저 설계한다.
- [ ] `customer/api/`에 Controller와 HTTP DTO를 작성한다.
- [ ] `customer/application/`에 유스케이스와 트랜잭션 경계를 작성한다.
- [ ] `customer/infrastructure/persistence/`에 Mapper 인터페이스를 작성한다.
- [ ] `src/main/resources/mapper/customer/`에 XML과 SQL을 작성한다.
- [ ] Mapper SQL을 H2 Console에서 먼저 실행하고 결과를 검증한다.
- [ ] 단위/통합 테스트를 실행한다.
- [ ] `http/customer.http` 요청을 작성해 REST Client로 호출한다.

### Spring 요청 흐름

- [ ] HTTP 요청이 DispatcherServlet → Controller → application → Mapper → DB로 흐르는 과정을 추적한다.
- [ ] Bean DI와 생명주기, 예외 변환, 트랜잭션 경계를 설명한다.
- [ ] 실패 시 응답 코드와 DB 롤백 결과를 검증한다.

**완료 기준:** 성공 요청과 검증 실패 요청을 REST Client에서 호출하고, 응답과 DB 결과가 일치한다. Controller에 SQL을 두지 않는다.

## 4. 데이터 모델·Oracle SQL — 12/22~24

- [ ] 10개 업무 테이블 ERD를 작성하고 FK 방향 및 선택/필수 관계를 설명한다.
- [ ] 중복 청약 판정 기준과 DB 제약조건을 제안한다.
- [ ] `JOIN`: 고객·상품·규칙·계약·심사 상세 조회를 작성하고 INNER/LEFT JOIN 결과 차이를 비교한다.
- [ ] `GROUP BY/HAVING`: 상품·상태별 계약 건수/가입금액을 집계하고 조건에 맞는 그룹만 필터링한다.
- [ ] 서브쿼리/`WITH`: 상품 규칙별 평균 또는 기준값을 계산하고 계약과 비교한다.
- [ ] `EXISTS`: 심사 대기 계약 및 오류가 연결된 계약을 조회한다.
- [ ] `UNION ALL`: 서로 다른 상태/출처의 조회 결과를 합치고 중복 제거 여부를 판단한다.
- [ ] `CASE`: 교육용 검증 결과를 설명 가능한 분류로 조회한다.
- [ ] `ROW_NUMBER`/`RANK`: 고객별 최신 계약 또는 상품별 순위를 산출하고 동률 결과 차이를 설명한다.
- [ ] 동적 SQL에서 선택 조건 0개/1개/여러 개, 빈 `foreach` 목록을 각각 실행해 본다.
- [ ] 같은 검색 조건의 SQL을 H2 Console과 MyBatis Mapper XML에서 실행해 결과가 같은지 비교한다.
- [ ] H2 문법과 Oracle 전용 문법을 `sql/h2/`, `sql/oracle/`에 나눠 기록한다.
- [ ] Oracle 접속 환경이 없으면 Oracle SQL은 “작성/검토”와 “실제 Oracle 실행 검증”을 구분해 표시한다.

**완료 기준:** 예상 결과와 실제 결과를 대조하고 NULL·중복·JOIN 누락 케이스를 확인한다. 실행 계획은 DB별 차이를 구분해 설명한다.

**SQL 저장 규칙:** 직접 작성한 탐색 쿼리는 `sql/h2/`에 보관합니다. 적용될 DDL/참조 데이터 변경만 `src/main/resources/db/migration/h2/V<N>__설명.sql`에 작성합니다. 이미 적용한 Flyway 버전 파일은 수정하지 않습니다.

### SQL 실습 난이도 순서

각 쿼리는 Mapper로 옮기기 전에 H2 Console에서 먼저 실행하고, 목적·예상 행 수·실제 행 수를 파일 주석이나 별도 학습 기록에 남깁니다.

1. **스키마 조회:** 업무 테이블, 컬럼, 키와 제약조건을 `INFORMATION_SCHEMA`에서 확인합니다.
2. **기본 SELECT:** 계약번호/고객번호/상품코드/상태로 조건 조회하고 정렬·행 제한을 적용합니다.
3. **JOIN:** 계약 상세를 고객·상품·규칙·심사와 연결합니다. INNER와 LEFT JOIN 결과 행 수를 비교합니다.
4. **집계:** 상품 및 계약 상태별 건수, 가입금액 합계를 구하고 원본 1,000건과 합계가 일치하는지 확인합니다.
5. **업무 검증 후보:** 가입일 기준 나이와 가입금액을 상품 규칙과 비교합니다. 적용일과 규칙 유효기간이 맞는지 먼저 확인하고, 위반 결과를 UPDATE하지 않습니다.
6. **중복 조회:** 같은 고객의 미확정 계약 후보를 찾아 중복 기준에 따라 결과가 어떻게 달라지는지 설명합니다.
7. **최신 행/순위:** 고객별 최신 계약을 `ROW_NUMBER()`로 고르고, `RANK()`와 동률 처리 차이를 비교합니다.
8. **EXISTS/서브쿼리:** 심사 대기, 오류 연결 계약, 조건에 맞는 상품을 각각 조회합니다.
9. **동적 검색:** 고객/상품/상태 조건이 없거나 하나 또는 여러 개일 때 실행 SQL과 결과를 비교합니다.
10. **성능 관찰:** 선택도 높은/낮은 조건을 골라 `EXPLAIN` 결과를 기록하고 인덱스가 항상 빠른 것은 아닌 이유를 설명합니다.

H2에서 실행한 Oracle 호환 SQL은 `sql/h2/`에 둡니다. Oracle 전용 문법은 `sql/oracle/`에 별도로 기록하고 실제 Oracle에서 실행하지 않았다면 미검증으로 표시합니다. MyBatis 값 바인딩에는 기본적으로 `#{...}`를 사용하고, `${...}`가 SQL 문자열을 직접 구성해 생기는 위험을 설명합니다.

## 5. 트랜잭션·동시성·SQL 튜닝 — 12/25~26

- [ ] 계약 접수 중 검증, 계약 저장, 심사 초기화, 이력 저장의 원자성 범위를 설계한다.
- [ ] 일부 쓰기 실패 시 전체가 롤백되는 테스트를 작성한다.
- [ ] 중복 요청과 고객별 중복 청약에 각각 어떤 키/제약이 필요한지 설명한다.
- [ ] 낙관적 잠금과 비관적 잠금의 사용 조건을 비교한다.
- [ ] 고의적인 동시 요청에서 정합성 위반을 확인하고 DB 제약으로 방어한다.
- [ ] 조건 컬럼 인덱스 추가 전후의 실행 계획과 비용/행 수 변화를 기록한다.
- [ ] 잠금 대기, 데드락 가능성, COMMIT/ROLLBACK 영향을 설명한다.

**추천 위치:** `contract/application/`, `contract/infrastructure/persistence/`, 새 Flyway 마이그레이션 및 대응 통합 테스트

**완료 기준:** 동시성 문제를 Java 검사만으로 막지 않고 DB 제약·트랜잭션·잠금의 역할을 구분한다.

## 6. Spring Batch — 12/27~28

### 신계약 검증 Job

- [ ] `batch/job/validation/`에 Job/Step 구성을 작성한다.
- [ ] Reader가 대상 계약을 안정적인 정렬/페이징 기준으로 읽도록 설계한다.
- [ ] Processor에서 교육용 연령·가입금액 규칙을 검증한다.
- [ ] Writer가 상태·검증 결과·계약 이력을 원자적으로 저장하도록 설계한다.
- [ ] 정상·업무 오류·시스템 오류 결과를 분리하고 Skip 정책을 근거와 함께 정한다.

### 승인 계약 확정 Job

- [ ] `batch/job/confirmation/`에 승인 상태의 대상만 처리하는 Job/Step을 작성한다.
- [ ] 이미 확정된 계약을 다시 읽어도 결과가 중복되지 않는지 테스트한다.
- [ ] 청크 크기 변경에 따른 처리 건수·커밋 횟수를 관찰한다.

### 실패 계약 재처리 Job

- [ ] `batch/job/retry/`에서 재처리 가능한 오류만 선별한다.
- [ ] 재시도 횟수, 마지막 오류, 최종 상태를 기록한다.
- [ ] 재처리 불가 오류는 자동 재시도하지 않도록 한다.
- [ ] 실패 후 재시작과 동일 JobParameters 재실행 동작을 검증한다.

### Job 공통 검증

- [ ] `BATCH_JOB_*`, `BATCH_STEP_*` 메타데이터와 업무용 배치 이력을 구분한다.
- [ ] Listener에서 시작/종료/실패 결과를 기록한다.
- [ ] 1,000건 처리 결과와 읽기/쓰기/skip/실패 집계를 대조한다.
- [ ] 중간 실패를 주입해 커밋된 청크와 롤백된 청크를 확인한다.

**추천 위치:** `batch/job/{validation,confirmation,retry,listener}/`, `batch/application/`, `batch/infrastructure/persistence/`

**완료 기준:** Job 재시작, 멱등성, 재처리 대상 선별, 업무 데이터와 메타데이터 정합성을 테스트로 증명한다.

## 7. Mini Insurance Core 개발 1차~3차

이 절은 주제 목록이 아니라 **실제 시스템을 세 번에 나눠 성장시키는 구현 계획**입니다. 각 차수는 빌드 가능한 상태로 끝내고 다음 차수에서 앞의 기능을 재사용합니다.

### 개발 1차: 고객·상품 마스터와 조회 기반 — 12/20~24

**목표:** 고객과 상품/가입규칙을 등록·조회할 수 있고, 이후 계약 접수가 참조할 데이터를 준비합니다.

1. 고객 등록/조회
   - 요청 데이터의 필수값, 이름/생년월일 형식, 교육용 중복 기준을 정의합니다.
   - 예시 API: `POST /api/v1/customers`, `GET /api/v1/customers/{customerId}`
2. 상품 및 가입규칙 조회
   - 활성 상품 목록과 상품별 유효 규칙을 조회합니다.
   - 예시 API: `GET /api/v1/products`, `GET /api/v1/products/{productId}/rules`
3. 고객별 계약 목록 조회의 SQL 초안을 작성하되 계약 API 구현 전이라면 SQL 검증만 합니다.
4. Controller는 HTTP 변환만 담당하고, application에서 유스케이스, Mapper/XML에서 SQL을 담당하도록 분리합니다.
5. 입력 오류·없는 ID·중복 고객 번호의 결과를 합의하고 테스트합니다.

**구현 위치**

- `customer/api/`: `CustomerController`, 요청/응답 DTO
- `customer/application/`: 등록·단건/목록 조회 유스케이스
- `customer/domain/`: 고객 상태 및 식별 규칙
- `customer/infrastructure/persistence/`: `CustomerMapper`, 조회 Row
- `src/main/resources/mapper/customer/CustomerMapper.xml`
- `product/`의 동일한 계층 및 `mapper/product/`
- 테스트: `src/test/java/com/study/batch_partice/customer/`와 `product/`
- HTTP 예제: `http/customer.http`, `http/product.http`

#### 첫 수직 기능 따라쓰기: 고객 등록·단건 조회

현재 고객 등록과 조회 코드가 준비되어 있습니다. 아래 순서대로 파일을 열고 직접 따라 작성한 다음, 전체 파일을 비교하고 테스트를 실행합니다. 구현 코드를 무작정 복사하는 대신 각 파일의 입력·출력과 다음 계층으로 전달되는 값을 설명합니다.

1. `customer/domain/CustomerStatus.java`, `Customer.java`: 상태와 고객 도메인 모델
2. `customer/api/CreateCustomerRequest.java`, `CustomerResponse.java`: HTTP 요청 검증과 응답 DTO
3. `customer/application/CreateCustomerCommand.java`: API DTO와 유스케이스 입력 분리
4. `customer/infrastructure/persistence/CustomerInsertRow.java`, `CustomerRow.java`, `CustomerMapper.java`, `mapper/customer/CustomerMapper.xml`: DB 쓰기/조회 모델과 SQL
5. `customer/application/CustomerApplicationService.java` 및 예외 클래스: 트랜잭션, 중복 키, 없는 고객 처리
6. `customer/api/CustomerController.java`, `CustomerApiExceptionHandler.java`: HTTP 상태 코드와 오류 응답
7. `CustomerApiIntegrationTest.java`, `http/customer.http`: 정상·중복·입력 오류·없는 고객 검증

```powershell
.\gradlew.bat --offline test --tests "com.study.batch_partice.customer.CustomerApiIntegrationTest"
```

요청 DTO의 `@NotBlank`, `@Size`, `@PastOrPresent`가 어디서 검증되는지, 중복 고객번호는 왜 DB UNIQUE 제약도 필요한지, DB Row를 API 응답으로 직접 반환하지 않는 이유를 설명합니다. 테스트 설정은 인메모리 H2를 사용하므로 로컬 파일형 학습 DB를 변경하지 않습니다.

**SQL 과제**

- 고객 번호로 단건 조회하고 없는 번호의 결과를 확인합니다.
- 활성 상품과 유효 가입규칙을 함께 조회합니다.
- 상품별 규칙이 없는 경우 LEFT JOIN으로도 상품이 보이는지 비교합니다.
- 검색 조건이 없을 때와 있을 때의 동적 검색 SQL을 설계합니다.

**완료 기준:** 오프라인 테스트 통과, H2 Console에서 SQL 검증, 성공/검증 실패 API 호출, 테이블 데이터 확인. API 요청/응답 샘플을 `.http`에 남깁니다.

**이 차수의 Java/JVM 연결:** 요청 DTO와 DB Row를 분리하고 필요한 필드만 변환합니다. 금액은 `BigDecimal`로 표현하고, 고객 검색 목록에는 List/Set/Map 중 어떤 자료구조가 맞는지 데이터 특성에 근거해 선택합니다.

### 개발 2차: 계약 접수·검증·심사 상태 변경 — 12/25~26

**목표:** 계약의 접수부터 승인/반려까지 일관된 트랜잭션과 상태 전이를 구현합니다.

1. 요청자가 보낼 값과 서버가 생성할 값을 구분합니다.
   - 요청 DTO 후보: `customerId`, `productId`, `coverageAmount`
   - idempotency key 전달 방식, 계약번호 생성 규칙, 보험료 산식은 구현 전에 합의합니다.
   - 요청자가 계약 상태, 계약번호, 계산된 보험료를 직접 지정하지 않도록 검토합니다.
2. 계약 접수 시 고객/상품/규칙 유효성, 나이·가입금액 경계, 중복 요청 기준을 확인합니다.
3. 계약 저장, 심사 대기 행 생성, 상태 이력 기록이 하나의 트랜잭션으로 처리되도록 합니다.
4. 심사 결과를 기록하고 허용된 상태 전이만 승인/반려하도록 합니다.
5. 낙관적 잠금/버전 컬럼과 UNIQUE 제약을 이용해 중복·동시 요청의 정합성을 검증합니다.
6. 계약 상세에서 고객, 상품, 심사 결과, 상태 이력을 조회합니다.

**예시 API**

- `POST /api/v1/contracts`
- `GET /api/v1/contracts/{contractId}`
- `POST /api/v1/contracts/{contractId}/underwriting`
- `POST /api/v1/contracts/{contractId}/approval`
- `POST /api/v1/contracts/{contractId}/rejection`

경로는 교육용 초안입니다. 승인/반려를 별도 API로 둘지 심사 결과 API 하나의 명령으로 표현할지 설계 근거를 기록합니다.

**구현 위치**

- `contract/api/`, `contract/application/`, `contract/domain/`, `contract/infrastructure/persistence/`
- `underwriting/api/`, `underwriting/application/`, `underwriting/domain/`, `underwriting/infrastructure/persistence/`
- `src/main/resources/mapper/contract/`, `mapper/underwriting/`
- DB 구조 변경이 필요할 때 새 `V4__...sql` 마이그레이션과 함께 검토
- 테스트는 동일한 기능 패키지 구조, API 호출은 `http/contract.http`, `http/underwriting.http`

**SQL 과제**

- 계약 접수에 필요한 고객/상품/규칙을 한 번의 조회 또는 명확한 여러 조회로 가져오는 방법을 비교합니다.
- 계약 상태 변경 시 이전 상태를 조건으로 둔 UPDATE와 영향 행 수를 확인합니다.
- 트랜잭션 중 이력 INSERT를 실패시켜 계약 UPDATE도 롤백되는지 검증합니다.
- 같은 idempotency key를 반복 전달했을 때 중복 계약이 생기지 않는 제약/응답 방식을 검증합니다.
- 고객별 중복 청약 규칙은 교육용으로 정의하고, 단순 사전 SELECT만으로는 동시 요청 경합을 막지 못하는 이유를 설명합니다.

**완료 기준:** 정상 접수/가입 규칙 위반/없는 고객·상품/중복 요청/심사 승인·반려/잘못된 상태 전이 테스트가 모두 있고, 실패 요청에서 계약·심사·이력이 서로 불일치하지 않습니다.

**이 차수의 Java/JVM 연결:** equals/hashCode가 고객·계약을 Map/Set에서 식별하는 데 미치는 영향을 확인합니다. 여러 요청 스레드가 동시에 접수할 때 공유 객체의 가변 상태를 피하고, DB 유니크 제약과 트랜잭션이 최종 정합성을 보장하는 경계를 설명합니다.

### 개발 3차: 계약 확정·배치·오류 재처리·통계 — 12/27~30

**목표:** 대량 계약을 처리하고 재시작·재실행에도 정합성을 유지하며 결과를 추적합니다.

1. 검증 대상 계약을 chunk 기반 Job으로 읽고 판정·상태·이력을 씁니다.
2. 승인 계약만 확정하고 이미 확정된 계약을 반복 처리해도 부작용이 없는지 보장합니다.
3. 재처리 가능한 오류와 불가능한 오류를 구분해 실패 계약 재처리 Job을 만듭니다.
4. Job/Step 실행 결과와 업무별 처리 건수·오류 원인을 조회합니다.
5. 일자/상품/상태별 계약 건수와 가입금액/보험료 집계를 제공합니다.
6. 1,000건에서 중간 실패를 주입하고 재시작, 재실행, 재처리 후 집계가 일치하는지 확인합니다.

**예시 API**

- `POST /api/v1/batch/jobs/contract-validation`
- `POST /api/v1/batch/jobs/contract-confirmation`
- `POST /api/v1/batch/jobs/contract-retry`
- `GET /api/v1/batch/jobs/{batchJobId}`
- `GET /api/v1/errors?status=OPEN`
- `POST /api/v1/contracts/{contractId}/retry` (수동 재처리가 필요한 경우만)
- `GET /api/v1/statistics/daily?date=...`

웹 요청에서 장시간 Job을 동기 처리할지, JobExecutionId를 즉시 반환하고 별도 조회하게 할지 설계합니다. 로컬 실습에서는 단순한 방식을 택하되 운영 고려사항을 기록합니다.

**구현 위치**

- 검증 Job: `batch/job/validation/`
- 확정 Job: `batch/job/confirmation/`
- 재처리 Job: `batch/job/retry/`
- Listener: `batch/job/listener/`
- Job 실행·이력 응용: `batch/application/`, `batch/api/`
- 오류/집계 조회: `reporting/`와 관련 기능 persistence
- SQL: `mapper/batch/`, `mapper/reporting/`
- REST 요청: `http/batch.http`, `http/reporting.http`

**SQL 및 Batch 과제**

- 페이징/정렬이 일관되도록 Reader 조회 키와 정렬 기준을 정합니다.
- 각 청크에서 읽기·쓰기·오류 수를 Spring Batch 메타 테이블과 업무 이력에 대조합니다.
- 오류 코드별 retryable 여부에 따라 재처리 대상을 조회합니다.
- 일별 집계 SQL을 원본 계약 데이터와 대조해 중복 집계 여부를 확인합니다.
- chunk size를 바꾸어 처리 건수, commit 수, 시간 차이를 측정합니다.
- 재시작과 새로운 JobParameters 실행의 JobInstance/JobExecution 차이를 설명합니다.

**완료 기준:** Job 성공만 확인하지 않고 원본 계약·상태·이력·오류·집계·Batch 메타데이터의 건수가 서로 설명 가능하며, 재실행에도 중복 확정/이력/집계가 발생하지 않습니다.

**이 차수의 Java/JVM 연결:** Reader/Processor/Writer가 큰 객체 그래프를 오래 보유하지 않게 설계합니다. chunk 크기를 바꾸며 처리량·커밋 수·Heap 사용량을 관찰하고, `jcmd` 결과만으로 메모리 누수나 성능 원인을 단정하지 않습니다.

## 8. 네트워크·서버 — 12/29

- [ ] `curl.exe`로 API 요청과 응답 상태코드/헤더를 관찰한다.
- [ ] localhost, IP, 포트, DNS, HTTP/HTTPS, TCP 연결 흐름을 설명한다.
- [ ] 앱 포트 사용 상태와 프로세스를 PowerShell에서 확인한다.
- [ ] 요청 timeout, 서버 로그, 예외 로그를 재현하고 원인을 좁힌다.
- [ ] Web Server/WAS, Tomcat 스레드 풀, JDBC 커넥션 풀의 역할을 비교한다.

**완료 기준:** 요청 한 건이 클라이언트부터 Controller, DB, 응답까지 지나가는 경로를 설명한다.

## 9. 통합 및 최종 리뷰 — 12/30~31

- [ ] 고객·상품·계약·심사 API를 REST Client로 연결해 시나리오를 수행한다.
- [ ] 계약 검증 → 승인 → 확정 배치를 순차 실행한다.
- [ ] 실패 계약 재처리와 통계 결과를 확인한다.
- [ ] 정상·경계·권한/입력 오류·중복·DB 실패 테스트를 실행한다.
- [ ] `.\gradlew.bat --offline clean test`와 `.\gradlew.bat --offline build`를 실행한다.
- [ ] SQL/XML, 트랜잭션, 데이터 제약, 로그에 민감정보가 없는지 리뷰한다.
- [ ] 미완료 사항과 H2/Oracle 차이를 문서화한다.

**최종 완료 기준:** 재현 가능한 오프라인 빌드, 테스트 결과, API 요청 파일, SQL 스크립트, ERD, Batch 실행 증거와 남은 위험을 설명할 수 있다. 기능이 존재하는 것만으로 완료 처리하지 않는다.

## 작업 기록 템플릿

매일 과제 결과를 리뷰 요청할 때 아래 내용을 함께 공유합니다.

```text
날짜 / 과제:
설계 가정:
수정한 파일:
직접 작성한 SQL 또는 코드:
실행한 명령:
결과:
실패/경계 조건:
질문 또는 리뷰 요청:
```
