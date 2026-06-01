# mykot-renewal-server


## Customize configuration

`src/main/resources` 경로의 설정 파일을 참조하세요.
- 데이터베이스 설정은 설정 파일을 참고하세요.
- `application.yml` (또는 `application.properties`)
- 환경별 설정: `application-dev.yml`, `application-prod.yml`

## Project Setup

필요한 의존성을 로드하고 프로젝트를 빌드합니다.

```sh
# macOS/Linux
./gradlew build -x test

# Windows
gradlew.bat build -x test
```

---

# Run for Development
로컬 개발 환경에서 서버를 실행합니다.

```sh
# macOS/Linux
./gradlew bootRun

# Windows
gradlew.bat bootRun
```

# Compile and Build for Production
배포를 위해 최적화된 JAR 파일을 생성합니다.

```sh
# macOS/Linux
./gradlew clean bootJar

# Windows
gradlew.bat clean bootJar



```
