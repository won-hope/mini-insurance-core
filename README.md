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

날짜별 학습 계획과 패키지 구조는 [학습 가이드](./LEARNING.md), 직접 수행할 체크리스트와 완료 기준은 [과제 목록](./README-ASSIGNMENTS.md)을 참고하세요.

## 아키텍처와 패키지 구조

서비스는 기능별 경계를 둔 모듈러 모놀리스로 구성합니다. 하나의 Spring Boot 애플리케이션과 트랜잭션 경계는 유지하고, 각 업무 기능의 API·응용 로직·도메인·인프라를 분리합니다. 고객 등록·단건 조회의 첫 수직 기능은 구현되어 있으며, 나머지 기능은 같은 구조로 단계별 확장합니다.

전체 시스템 구성, 계약 처리 흐름, ERD 및 Spring Batch 이력 관계는 [Mini Insurance Core 설계도](./MINI-INSURANCE-CORE-DIAGRAM.md)를 참고하세요.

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

## 개발 루틴 (핫스팟 연결 후 오프라인 학습)

PowerShell 명령은 프로젝트 루트에서 실행합니다. VS Code에서 **Terminal → New Terminal**을 열고, 다른 폴더에 있다면 먼저 프로젝트 경로로 이동합니다.

```powershell
cd C:\dev\batch-partice
```

### A. 핫스팟을 켰을 때: 오프라인 준비

오프라인으로 사용할 **각 노트북에서**, 인터넷이 되는 동안 한 번 실행합니다.

```powershell
.\scripts\prepare-offline.ps1
```

이 스크립트는 JDK 21과 VS Code CLI를 확인하고, 권장 확장을 설치한 다음 온라인 `build`와 오프라인 `build`를 실행합니다. 마지막에 `Offline preparation succeeded`가 보여야 합니다. VS Code 확장이 설치된 뒤에는 창을 Reload/재시작해 확장을 활성화합니다.

개발 중 새 라이브러리를 추가하거나 Gradle 플러그인/버전을 바꾸면 핫스팟을 켜고 다시 이 스크립트를 실행합니다. 오프라인 빌드 단계가 실패하면 캐시 준비가 완료되지 않은 것이므로, 네트워크가 연결된 상태에서 오류를 해결하고 성공 여부를 다시 확인합니다.

Gradle Wrapper 배포본, 의존성, VS Code 확장은 각 노트북의 사용자 프로필에 따로 저장됩니다. Git으로 프로젝트를 clone/pull하는 것만으로 이 캐시가 옮겨지지는 않습니다. 노트북에 프로젝트가 없다면 핫스팟 연결 중 GitHub에서 먼저 clone/pull하고 위 준비 스크립트를 실행하세요.

### B. 오프라인으로 개발·SQL·API 실습

오프라인 빌드/테스트:

```powershell
.\gradlew.bat --offline build
.\gradlew.bat --offline test
```

앱 실행:

```powershell
.\gradlew.bat --offline bootRun
```

서버를 실행한 터미널은 켜 둡니다. 종료하려면 그 터미널에서 `Ctrl+C`를 누릅니다. 같은 파일형 H2 DB를 사용하는 앱을 두 개 동시에 실행하지 마세요.

기본 실행 후 브라우저에서 `http://localhost:8080/h2-console`을 열어 SQL을 연습합니다.

- JDBC URL: `jdbc:h2:file:./data/localdb;MODE=Oracle;DB_CLOSE_ON_EXIT=FALSE`
- User Name: `sa`
- Password: 비워 둠

SQL 연습을 마치면 H2 Console에서 Disconnect하고, 앱 터미널에서 `Ctrl+C`로 앱을 종료합니다. H2 Console도 현재 PC의 loopback에서만 접근 가능합니다.

VS Code에서 `Ctrl+Shift+B`를 누르면 기본 빌드 작업이 실행됩니다. `Terminal → Run Task`에서 `Gradle: offline test` 또는 `Spring Boot: run local offline`을 선택할 수도 있습니다. Java 디버깅은 Run and Debug에서 `Spring Boot (local)` 구성을 사용합니다.

구현된 고객 등록·단건 조회는 `http/customer.http` 요청을 VS Code REST Client의 **Send Request**로 호출합니다. 앱과 확장이 준비되어 있으면 로컬 API 호출에는 인터넷이 필요 없습니다. 상품·계약·심사 API와 Batch Job은 아직 구현하지 않았습니다.

다른 기능의 API를 구현하기 전 앱의 HTTP 연결만 점검하려면 다음처럼 실행 중인 서버에 요청할 수 있습니다.

```powershell
curl.exe -i http://localhost:8080/h2-console/
```

### C. Batch Job 실행

Job을 구현한 뒤 일반적인 로컬 실행:

```powershell
.\gradlew.bat --offline bootRun --args="--spring.batch.job.enabled=true"
```

현재는 Batch 메타 테이블과 입력 데이터만 준비되어 있으며 실제 Job 구현은 없습니다. 따라서 Job을 구현하기 전에는 위 옵션만으로 배치 처리가 수행되지 않습니다. Job 개발 후에는 JobParameters, 실행 이력, 처리 건수를 검증합니다.

### D. 학습 결과 저장과 동기화

오프라인 중에도 로컬 Git commit은 가능합니다.

```powershell
git status
git add .
git commit -m "Describe the study change"
```

GitHub push/pull에는 인터넷이 필요합니다. 핫스팟을 다시 켠 뒤 동기화합니다.

```powershell
git pull --rebase
git push
```

같은 변경을 두 노트북에서 동시에 수정하지 말고, 한쪽에서 push한 뒤 다른 쪽에서 pull하세요. 로컬 H2 데이터 파일(`/data/`)은 Git에 포함되지 않으므로 각 노트북의 데이터는 서로 자동 동기화되지 않습니다.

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

기능별 `.http` 파일은 `http/`에 둡니다. 고객 API 요청은 이미 준비되어 있고, 나머지 요청은 해당 API를 구현하는 단계에서 추가합니다. VS Code 상태 표시줄에서 `local` 환경을 선택한 뒤 요청 위의 **Send Request**를 누릅니다.
