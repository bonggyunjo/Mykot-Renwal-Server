# 게시글(Post) API 명세서

## 개요

게시글 관리 API입니다. 게시글의 생성, 조회, 수정, 삭제 기능을 제공하며, 작성자 확인 기능을 포함합니다.
게시글에는 제목, 내용과 함께 이미지 및 동영상 파일을 첨부할 수 있습니다.

**Base URL**: `/api/v1/post`

---

## 공통 응답 형식

모든 API는 다음 형식의 응답을 반환합니다:

```json
{
  "resultCode": "200",
  "msg": "성공 메시지",
  "data": { ... }
}
```

### 응답 필드 설명

| 필드 | 타입 | 설명 |
|------|------|------|
| resultCode | String | HTTP 상태 코드 (예: "200", "201", "400") |
| msg | String | 응답 메시지 |
| data | Object/Array | 응답 데이터 (성공 시) |

---

## 1. 게시글 생성

새로운 게시글을 등록합니다. 제목, 내용과 함께 이미지 및 동영상 파일을 첨부할 수 있습니다.

### 요청

**HTTP Method**: `POST`  
**URL**: `/api/v1/post`  
**Content-Type**: `multipart/form-data`  
**인증**: JWT 토큰 필요

**Request Body** (multipart/form-data):

| 필드명 | 타입 | 필수 | 설명 | 예시 |
|--------|------|------|------|------|
| title | String | ✅ | 게시글 제목 | "게시글 제목" |
| content | String | ✅ | 게시글 내용 | "게시글 내용" |
| images | File[] | ❌ | 이미지 파일 목록 (최대 10MB, jpg, jpeg, png, gif, webp, bmp) | - |
| videos | File[] | ❌ | 동영상 파일 목록 (최대 10MB, mp4, avi, mov, wmv, flv, webm, mkv) | - |

**요청 예시** (multipart/form-data):
- `title`: "게시글 제목"
- `content`: "게시글 내용"
- `images`: [파일1.jpg, 파일2.png]
- `videos`: [파일1.mp4]

### 응답

**성공 응답 (201 Created)**:

```json
{
  "resultCode": "201",
  "msg": "게시글이 생성되었습니다.",
  "data": {
    "id": 1,
    "title": "게시글 제목",
    "content": "게시글 내용",
    "createdAt": "2024-01-01T10:00:00",
    "imageUrls": [
      "http://localhost:8090/api/v1/files/images/2024/01/uuid_filename.jpg"
    ],
    "videoUrls": [
      "http://localhost:8090/api/v1/files/videos/2024/01/uuid_filename.mp4"
    ]
  }
}
```

**응답 필드 설명**:

| 필드 | 타입 | 설명 |
|------|------|------|
| id | Long | 게시글 ID |
| title | String | 게시글 제목 |
| content | String | 게시글 내용 |
| createdAt | LocalDateTime | 생성 일시 |
| imageUrls | List<String> | 이미지 파일 URL 목록 |
| videoUrls | List<String> | 동영상 파일 URL 목록 |

**에러 응답**:

- **400 Bad Request** (파일 관련 오류):
```json
{
  "resultCode": "400",
  "msg": "파일이 비어있습니다."
}
```
또는
```json
{
  "resultCode": "400",
  "msg": "파일 크기가 너무 큽니다. (최대 10MB)"
}
```
또는
```json
{
  "resultCode": "400",
  "msg": "지원하지 않는 파일 확장자입니다."
}
```

- **400 Bad Request** (일반 오류):
```json
{
  "resultCode": "400",
  "msg": "잘못된 요청 데이터"
}
```

---

## 2. 게시글 목록 조회

등록된 모든 게시글을 페이지네이션으로 조회합니다. 최신순으로 정렬됩니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/post`

**Query Parameters**:

| 파라미터 | 타입 | 필수 | 기본값 | 설명 |
|----------|------|------|--------|------|
| page | int | ❌ | 1 | 페이지 번호 (1부터 시작) |
| size | int | ❌ | 10 | 페이지당 게시글 수 |

**예시**: `/api/v1/post?page=1&size=10`

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "모든 게시글을 조회했습니다.",
  "data": {
    "posts": [
      {
        "id": 1,
        "title": "게시글 제목",
        "author": "작성자 닉네임",
        "createdAt": "2024-01-01T10:00:00",
        "isBookmarked": true,
        "imageUrls": [
          "http://localhost:8090/api/v1/files/images/2024/01/uuid_filename.jpg"
        ],
        "videoUrls": [],
        "recentComments": [
          {
            "id": 1,
            "comment": "댓글 내용",
            "author": "댓글 작성자",
            "createdAt": "2024-01-01T11:00:00"
          }
        ]
      }
    ],
    "currentPage": 1,
    "totalPages": 5,
    "totalElements": 50,
    "isFirst": true,
    "isLast": false
  }
}
```

**필드 명세**:

| 필드 | 타입 | 설명 |
|------|------|------|
| posts | Array | 게시글 목록 |
| currentPage | int | 현재 페이지 번호 (1부터 시작) |
| totalPages | int | 전체 페이지 수 |
| totalElements | long | 전체 게시글 개수 |
| isFirst | boolean | 첫 페이지 여부 |
| isLast | boolean | 마지막 페이지 여부 |

---

## 3. 게시글 상세 조회

특정 게시글의 상세 내용을 조회합니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/post/{postId}`

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| postId | Long | ✅ | 게시글 ID |

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "게시글을 조회했습니다.",
  "data": {
    "id": 1,
    "title": "게시글 제목",
    "content": "게시글 내용",
    "isBookmarked": false,
    "author": "작성자 닉네임",
    "createdAt": "2024-01-01T10:00:00",
    "imageUrls": [
      "http://localhost:8090/api/v1/files/images/2024/01/uuid_filename.jpg"
    ],
    "videoUrls": [
      "http://localhost:8090/api/v1/files/videos/2024/01/uuid_filename.mp4"
    ]
  }
}
```

**에러 응답 (404 Not Found)**:

```json
{
  "resultCode": "404",
  "msg": "해당 아이디의 게시글을 찾을 수 없습니다."
}
```

---

## 4. 게시글 수정

기존 게시글의 내용을 수정합니다. 작성자만 수정 가능합니다.
이미지 및 동영상 파일도 함께 수정할 수 있으며, 기존 파일은 자동으로 삭제됩니다.

### 요청

**HTTP Method**: `PUT`  
**URL**: `/api/v1/post/{postId}`  
**Content-Type**: `multipart/form-data`  
**인증**: JWT 토큰 필요 (작성자 확인)

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| postId | Long | ✅ | 게시글 ID |

**Request Body** (multipart/form-data):

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| title | String | ✅ | 게시글 제목 |
| content | String | ✅ | 게시글 내용 |
| images | File[] | ❌ | 새 이미지 파일 목록 (기존 이미지는 삭제됨) |
| videos | File[] | ❌ | 새 동영상 파일 목록 (기존 동영상은 삭제됨) |

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "게시글이 수정되었습니다.",
  "data": {
    "id": 1,
    "title": "수정된 제목",
    "content": "수정된 내용",
    "createdAt": "2024-01-01T10:00:00",
    "imageUrls": [
      "http://localhost:8090/api/v1/files/images/2024/01/uuid_filename.jpg"
    ],
    "videoUrls": []
  }
}
```

**에러 응답**:

- **403 Forbidden** (작성자가 아닌 경우):
```json
{
  "resultCode": "403",
  "msg": "작성자가 아닙니다."
}
```

- **404 Not Found**:
```json
{
  "resultCode": "404",
  "msg": "해당 아이디의 게시글을 찾을 수 없습니다."
}
```

- **400 Bad Request**:
```json
{
  "resultCode": "400",
  "msg": "잘못된 요청 데이터"
}
```

---

## 5. 게시글 삭제

특정 게시글을 삭제합니다. 작성자만 삭제 가능합니다.

### 요청

**HTTP Method**: `DELETE`  
**URL**: `/api/v1/post/{postId}`  
**인증**: JWT 토큰 필요 (작성자 확인)

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| postId | Long | ✅ | 게시글 ID |

### 응답

**성공 응답 (204 No Content)**:

응답 본문 없음

**에러 응답**:

- **403 Forbidden** (작성자가 아닌 경우):
```json
{
  "resultCode": "403",
  "msg": "작성자가 아닙니다."
}
```

- **404 Not Found**:
```json
{
  "resultCode": "404",
  "msg": "해당 아이디의 게시글을 찾을 수 없습니다."
}
```

## 6. 게시글 북마크 토글

특정 게시글을 저장하거나 저장 취소합니다. (토글 방식)

### 요청

**HTTP Method**: `POST`  
**URL**: `/api/v1/post/{postId}/bookmark`  
**인증**:JWT 토큰 필요

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| postId | Long | ✅ | 게시글 ID |

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "북마크에 추가되었습니다.",
  "data": null
}
```

---

## 7. 실시간 인기 게시글 조회

좋아요와 조회수를 가중치로 계산하여 산정된 실시간 인기 게시글 상위 5개를 조회합니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/post/popular`  
**인증**: 선택 사항

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "실시간 인기글 조회 성공",
  "data": [
    {
      "id": 15,
      "title": "지금 가장 핫한 맛집 정보",
      "author": "미식가",
      "createdAt": "2024-01-20T15:30:00",
      "likeCount": 120,
      "viewCount": 450,
      "isLiked": false,
      "isBookmarked": true,
      "imageUrls": [
        "http://localhost:8090/api/v1/files/images/2024/01/uuid_food.jpg"
      ]
    },
    {
      "id": 12,
      "title": "비자 연장 꿀팁 공유합니다",
      "author": "글로벌인",
      "createdAt": "2024-01-21T09:00:00",
      "likeCount": 85,
      "viewCount": 320,
      "isLiked": true,
      "isBookmarked": false,
      "imageUrls": []
    }
  ]
}
```

---

## 에러 코드

| 에러 코드 | HTTP 상태 | 설명 |
|-----------|-----------|------|
| 200 | OK | 요청 성공 |
| 201 | Created | 리소스 생성 성공 |
| 204 | No Content | 삭제 성공 (응답 본문 없음) |
| 400 | Bad Request | 잘못된 요청 데이터 |
| 401 | Unauthorized | 인증 실패 |
| 403 | Forbidden | 권한 없음 (작성자가 아님) |
| 404 | Not Found | 리소스를 찾을 수 없음 |

---

## 참고사항

1. **인증**: 게시글 생성, 수정, 삭제는 JWT 토큰이 필요합니다.
2. **권한**: 게시글 수정 및 삭제는 작성자만 가능합니다.
3. **페이지네이션**: 목록 조회 시 페이지네이션을 사용하며, 기본값은 page=1, size=10입니다.
4. **정렬**: 게시글 목록은 최신순(createdAt DESC)으로 정렬됩니다.
5. **댓글 기능**: 게시글 목록 조회 시 각 게시글의 최신 댓글 3개가 함께 반환됩니다.
6. **욕설 필터링**: 게시글 제목과 내용에 부적절한 단어가 포함되어 있으면 등록이 거부됩니다.
7. **파일 업로드**:
   - 이미지: jpg, jpeg, png, gif, webp, bmp 형식 지원
   - 동영상: mp4, avi, mov, wmv, flv, webm, mkv 형식 지원
   - 최대 파일 크기: 10MB
   - 여러 파일 업로드 가능
   - 파일은 날짜별 디렉토리(YYYY/MM)에 저장되며, UUID를 포함한 고유한 파일명으로 저장됩니다.
8. **파일 접근**: 게시글 조회 시 반환되는 `imageUrls`, `videoUrls`를 통해 파일에 접근할 수 있습니다.
   - 파일 URL 형식: `http://localhost:8090/api/v1/files/{images|videos}/{year}/{month}/{filename}`
   - 예시: `http://localhost:8090/api/v1/files/images/2024/01/uuid_filename.jpg`
9. **파일 삭제**: 게시글 삭제 시 첨부된 모든 이미지 및 동영상 파일이 자동으로 삭제됩니다.

