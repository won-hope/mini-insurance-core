# Local API requests

VS Code REST Client 확장으로 로컬 API를 호출합니다. `.http` 요청 파일은 이 폴더에 기능별로 추가하고 Git으로 관리합니다.

VS Code 상태 표시줄에서 REST Client 환경 `local`을 선택합니다. `baseUrl`은 `.vscode/settings.json`에 `http://localhost:8080`으로 설정되어 있습니다.

현재는 API Controller가 없으므로 호출 가능한 업무 API는 아직 없습니다. 각 API를 구현하는 실습에서 요청 파일도 함께 작성합니다. 로컬 API 요청에는 인터넷이나 Postman 계정이 필요하지 않지만, 다른 노트북에서 오프라인으로 사용하려면 REST Client 확장을 미리 설치해야 합니다.
