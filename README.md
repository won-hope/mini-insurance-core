# Mini Insurance Core

교육용 신계약 백엔드 프로젝트입니다. 업무 테이블과 테스트 데이터는 로컬 실습을 위해 준비되어 있습니다. API와 배치 Job은 학습 단계에서 직접 설계하고 구현합니다.

## 개발 환경

- JDK 21
- Gradle Wrapper 9.9.4
- Spring Boot 4.0.10 / Spring Framework 7.0.11
- Spring Batch 6.0.6
- MyBatis Spring Boot Starter 4.0.1
- H2 Database

VS Code에서 권장 확장을 설치한 뒤 프로젝트 루트 폴더를 엽니다. 프로젝트 설정은 `.vscode/`에 있습니다.

## 아키텍처와 패키지 구조

서비스는 기능별 경계를 둔 모듈러 모놀리스로 구성합니다. 하나의 Spring Boot 애플리케이션과 트랜잭션 경계는 유지하고, 각 업무 기능의 API·응용 로직·도메인·인프라를 분리합니다. 현재는 패키지만 준비되어 있으며 구현 클래스는 실습하며 추가합니다.

```text
com.study.batch_partice
├── common
│   ├── config
│   ├── exception
│   └── web
├── customer
│   ├── api
│   ├── application
│   ├── domain
│   └── infrastructure.persistence
├── product
│   ├── api
│   ├── application
│   ├── domain
│   └── infrastructure.persistence
├── contract
│   ├── api
│   ├── application
│   ├── domain
│   └── infrastructure.persistence
├── underwriting
│   ├── api
│   ├── application
│   ├── domain
│   └── infrastructure.persistence
├── batch
│   ├── api
│   ├── application
│   ├── domain
│   ├── infrastructure.persistence
│   └── job
│       ├── validation
│       ├── confirmation
│       ├── retry
│       └── listener
└── reporting
    ├── api
    ├── application
    └── infrastructure.persistence
```

Controller는 HTTP 입출력만 담당하고, application은 유스케이스와 트랜잭션 경계를 담당합니다. 업무 규칙은 domain에 두며, MyBatis Mapper 인터페이스와 DB 전용 Row 모델은 각 기능의 `infrastructure.persistence`에 둡니다. 공통 패키지는 여러 기능에서 실제 공유하는 설정·예외·웹 처리에만 사용합니다.

MyBatis XML은 `src/main/resources/mapper/<기능>/`에 둡니다. XML의 `namespace`는 Mapper 인터페이스의 전체 패키지명과 일치시키고, SQL은 XML에 작성합니다. `application.yaml`의 `classpath:mapper/**/*.xml` 설정이 이 파일들을 읽습니다. 별도 `SqlSessionFactory` 설정은 필요해질 때 추가합니다.

## 실행

PowerShell에서 프로젝트 루트로 이동한 뒤:

```powershell
.\gradlew.bat build
.\gradlew.bat test
.\gradlew.bat bootRun
```

For fully offline operation:

```powershell
.\gradlew.bat --offline build
.\gradlew.bat --offline test
.\gradlew.bat --offline bootRun
```

Batch Job을 자동 실행하려면:

```powershell
.\gradlew.bat bootRun --args="--spring.batch.job.enabled=true"
```

기본 실행에서는 Batch Job을 자동으로 시작하지 않습니다. VS Code의 Run and Debug에서 `Spring Boot (local)` 또는 `Spring Boot (run batch job)` 구성을 선택할 수 있습니다.

다른 노트북에서 오프라인으로 작업할 예정이면, 그 노트북에서 인터넷이 연결되어 있을 때 `.\scripts\prepare-offline.ps1`을 실행합니다. Gradle 의존성과 VS Code 확장을 미리 준비하고 오프라인 빌드를 검증합니다. 의존성 캐시는 프로젝트 폴더가 아니라 사용자 Gradle 홈(`%USERPROFILE%\.gradle`)에 저장됩니다.

새 의존성은 인터넷이 연결되어 있을 때 먼저 Gradle 캐시에 내려받아야 오프라인에서 사용할 수 있습니다.

## H2 SQL 연습

앱 실행 후 `http://localhost:8080/h2-console`에 접속합니다.

- JDBC URL: `jdbc:h2:file:./data/localdb;MODE=Oracle;DB_CLOSE_ON_EXIT=FALSE`
- User Name: `sa`
- Password: 비워 둠

파일형 DB, 업무 테이블 및 실습 데이터는 앱을 재시작해도 유지됩니다. Spring Batch 메타데이터, 업무 테이블, 실습 데이터는 `src/main/resources/db/migration/h2/`의 Flyway 버전 마이그레이션으로 관리합니다. 적용된 마이그레이션 파일은 수정하지 말고 다음 버전의 마이그레이션을 추가합니다. `/data/`는 로컬 DB 파일이므로 Git에 포함하지 않습니다.

업무 테이블 10개와 계약 1,000건은 교육용 가정으로 구성되어 있습니다. 최초 실행 시 테스트 데이터가 없는 경우에만 삽입되며, 배치 Job 구현은 포함되어 있지 않습니다. 보험사의 실제 업무 규칙이나 상품을 반영하지 않습니다.

실습 데이터의 보험료 예시는 `가입금액 × 상품 요율 ÷ 1,000`으로 계산한 교육용 값입니다. 운영 또는 실제 보험료 산정에 사용하면 안 됩니다.

업무 테이블은 `TB_CUSTOMER`, `TB_PRODUCT`, `TB_PRODUCT_RULE`, `TB_CONTRACT`, `TB_UNDERWRITING`, `TB_CONTRACT_HIST`, `TB_BATCH_JOB`, `TB_BATCH_DETAIL`, `TB_ERROR_LOG`, `TB_DAILY_STAT`입니다. Spring Batch 자체 메타데이터 테이블은 별도로 관리합니다. 시드 데이터에는 검증 연습용으로 가입 연령 또는 가입 금액이 상품 규칙에 맞지 않는 계약도 포함되어 있습니다.

H2의 Oracle 호환 모드는 일부 문법 차이만 줄여 줍니다. Oracle 전용 SQL과 실행 계획은 실제 Oracle과 동일하다고 간주하지 말고 별도로 검증합니다.

개발 서버는 `127.0.0.1`에만 바인딩되어 같은 PC에서만 접근할 수 있습니다. H2 Console과 로컬 API를 회사 네트워크에 노출하지 않습니다.

## VS Code HotSwap

Run and Debug에서 Java 구성을 실행하고 Java 소스 변경 후 저장합니다. 디버거의 Hot Code Replace는 메서드 본문 변경을 자동 반영하도록 설정되어 있습니다. 클래스 구조 변경은 재시작이 필요할 수 있으며, Spring Boot DevTools가 개발 중 자동 재시작을 지원합니다.

## API 호출: VS Code REST Client

REST Client 확장은 `.http` 파일의 요청을 VS Code에서 직접 실행합니다. 요청은 `localhost`로 전송되므로 API 호출 자체에는 인터넷이나 Postman 계정이 필요하지 않습니다. 인터넷이 연결되어 있을 때 확장을 설치해 두어야 하며, 다른 노트북에서 오프라인 사용할 경우 그 노트북에도 사전에 설치해야 합니다.

`http/` 폴더에 기능별 `.http` 파일을 만들고, VS Code 상태 표시줄에서 `local` 환경을 선택한 뒤 요청 위의 **Send Request**를 누릅니다. 현재 API Controller는 아직 없으므로 실제 요청은 해당 API를 구현하는 실습 단계에서 추가합니다.
