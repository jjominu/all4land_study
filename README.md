# eGovFrame 게시판과 웹 GIS 실습

전자정부 표준프레임워크 실행환경과 Spring MVC로 만든 게시판입니다. 브라우저에서 글을 등록하고 검색하는 과정이 Java 코드와 SQL로 어떻게 이어지는지 실습했습니다. 지도 실습에서는 OpenLayers로 지도 레이어를 표시하고 공간 정보를 조회하는 방식을 다뤘습니다.

**eGovFrame 4.3.0** · **Spring Framework 5.3.37** · Java 8 호환 · MyBatis · PostgreSQL · JSP/JSTL · Maven WAR

[실행 화면](#게시판-실행-화면) · [게시판 코드](src/main/java/board) · [SQL 매퍼](src/main/resources/mappers/Mapper.xml) · [실행 환경 예시](.env.example) · [지도 심화 실습](https://github.com/jjominu/all4land_study/tree/1%2C2)

## 게시판 실행 화면

Tomcat 9과 PostgreSQL에서 예시 글 14개로 실행한 화면입니다. 본문에 **지도**가 들어간 글 5개를 찾고, 그중 **공원 산책로 표시 실습**을 열어 첨부한 이미지를 확인했습니다.

| 본문 검색 | 게시글 상세 |
| :---: | :---: |
| [![본문에 지도가 들어간 게시글 5개](docs/images/board-search.png)](docs/images/board-search.png) | [![공원 산책로 안내 글과 첨부 이미지, 이전 글과 다음 글](docs/images/board-detail.png)](docs/images/board-detail.png) |

<details>
<summary>목록과 페이지 이동, 글 작성·수정 화면 보기</summary>

### 게시글 목록

한 페이지에 10개씩 표시합니다. 아래 목록에서 2페이지를 선택하면 나머지 4개를 볼 수 있습니다.

![게시글 10개와 하단의 페이지 번호](docs/images/board-list.png)

### 글 작성과 수정

| 이미지 첨부 | 기존 첨부파일 관리 |
| :---: | :---: |
| [![제목과 본문을 입력하고 산책로 이미지를 선택한 작성 화면](docs/images/board-write.png)](docs/images/board-write.png) | [![기존 파일을 삭제하거나 파일을 추가할 수 있는 수정 화면](docs/images/board-edit.png)](docs/images/board-edit.png) |

</details>

## 게시판에서 구현한 기능

| 기능 | 구현 내용 |
| --- | --- |
| 글 관리 | 작성, 상세 조회, 수정, 삭제, 조회 수와 이전·다음 글 표시 |
| 검색과 페이징 | 제목 또는 본문 검색, 한 페이지에 10개씩 조회, 이전·다음 페이지 묶음 이동 |
| 첨부파일 | 여러 파일 업로드, 이미지 미리보기, 게시글 수정 시 첨부 항목 삭제 |
| 요청 처리 | Servlet 필터와 요청 래퍼로 입력 문자열을 변환하는 실습 |

## 검색 요청이 화면에 표시되기까지

```mermaid
flowchart LR
    A["JSP 검색 폼"] --> B["BoardController"]
    B --> C["BoardService"]
    C --> D["BoardDAO"]
    D --> E["MyBatis Mapper"]
    E --> F[("PostgreSQL")]
    B --> G["목록 JSP"]
```

예를 들어 `board/search.do?searchType=content&keyword=지도&page=2`를 요청하면 다음 순서로 처리합니다.

1. [컨트롤러](src/main/java/board/web/BoardController.java)가 검색 대상, 검색어, 페이지 번호를 하나의 요청 객체로 묶습니다.
2. [서비스](src/main/java/board/impl/BoardServiceImpl.java)와 [DAO](src/main/java/board/impl/BoardDAOImpl.java)를 거쳐 검색 결과 수와 현재 페이지 목록을 각각 조회합니다.
3. [매퍼](src/main/resources/mappers/Mapper.xml)의 두 쿼리가 같은 검색 조건을 사용합니다. 본문에만 검색어가 있는 글도 페이지 수에 포함됩니다.
4. [PageUtil](src/main/java/common/PageUtil.java)이 페이지 범위를 계산하고 [목록 화면](src/main/webapp/WEB-INF/views/board/list.jsp)이 다음 페이지 링크에 검색 조건을 유지합니다.

### 파일과 DB에 나눠 저장하는 이유

첨부파일 원본은 지정한 디렉터리에 저장하고, DB에는 글 번호와 원본 이름, 저장용 UUID, 크기, 형식을 기록합니다. 같은 이름의 파일도 구분할 수 있습니다. [파일 저장 코드](src/main/java/common/FileUtils.java)에서 저장과 이미지 미리보기 과정을 확인할 수 있습니다. 첨부 항목 삭제는 DB에서 처리하며 디스크의 원본 파일은 별도로 관리합니다.

## 로컬에서 실행하기

JDK 17, Maven 3.9, Tomcat 9, PostgreSQL 18에서 확인했습니다. 컴파일 대상은 Java 8이고 `javax.servlet` 기반 WAR 프로젝트입니다.

### 1. 빌드

```sh
mvn clean verify
```

결과물은 `target/test-1.0.0.war`입니다. DB 설정이 없으면 페이징 테스트만 실행하고 연결 테스트는 건너뜁니다.

### 2. PostgreSQL과 환경변수

빈 개발용 DB와 해당 DB에서 테이블을 만들 수 있는 계정을 준비합니다. [예시 설정](.env.example)을 복사해 실제 값을 로컬에서만 입력하세요.

```sh
cp .env.example .env
# .env에 접속 정보 입력 후 같은 터미널에서 실행
set -a
. ./.env
set +a
psql -h localhost -U "$BOARD_DB_USER" -d board_study -v ON_ERROR_STOP=1 -f db/schema.sql
mvn test
```

- `BOARD_DB_URL`, `BOARD_DB_USER`, `BOARD_DB_PASSWORD`를 Tomcat 프로세스에도 전달합니다. IDE를 사용하면 실행 구성에서 지정합니다.
- 위 `psql` 명령은 예시의 호스트와 DB 이름을 사용합니다. [스키마](db/schema.sql)는 새 DB에서 한 번만 적용합니다.
- `BOARD_UPLOAD_DIR`을 비워 두면 사용자 홈 아래 `.board-study/uploads`에 첨부파일을 저장합니다.

### 3. Tomcat에서 실행

```sh
cp target/test-1.0.0.war "$CATALINA_HOME/webapps/board.war"
"$CATALINA_HOME/bin/catalina.sh" run
```

기본 포트를 사용하면 [게시판 목록](http://localhost:8080/board/board/list.do)에서 시작합니다. 본문에 같은 검색어가 있는 글을 11개 작성하고 본문 검색을 하면 두 번째 페이지까지 확인할 수 있습니다.

## 지도 실습

게시판만 사용할 때는 지도 키가 필요하지 않습니다. 지도 설정은 실행 시 환경변수에서 읽으며 브라우저에 전달되는 키는 제공처의 도메인 제한을 확인하세요.

| 실습 화면 | 내용과 설정 |
| --- | --- |
| [oceanmap.do](src/main/webapp/WEB-INF/views/map/map.jsp) | VWorld 배경지도와 SafeMap WMS 레이어. `VWORLD_KEY`와 필요 시 `SAFEMAP_KEY` 사용 |
| [Test.html](src/main/webapp/Test.html) | 개방海 배경지도와 WFS 지형지물 조회. `KHOA_BASEMAP_KEY`, `KHOA_WFS_KEY` 사용 |
| [Test1.html](src/main/webapp/Test1.html) · [WFSTest.html](src/main/webapp/WFSTest.html) | 개방海 설정에 GeoServer WMS 레이어를 추가합니다. `GEOSERVER_WMS_URL`과 레이어 설정이 필요합니다. |

HTML 실습도 Tomcat에서 열어야 설정이 적용됩니다. 외부 지도 데이터는 각 서비스의 키와 레이어 제공 상태에 따라 달라집니다.

[별도 브랜치 `1,2`](https://github.com/jjominu/all4land_study/tree/1%2C2)에는 반려견 놀이터 지도, 이름 검색, 북마크, 리뷰를 실습한 코드가 있습니다. 위 실행 안내는 `main` 기준입니다.
