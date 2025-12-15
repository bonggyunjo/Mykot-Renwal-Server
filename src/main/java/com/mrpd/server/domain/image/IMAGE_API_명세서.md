# 파일(Image/Video) API 명세서

## 개요

파일 제공 API입니다. 게시글에 첨부된 이미지 및 동영상 파일, 전문가 증빙 이미지, 사용자 프로필 이미지를 HTTP로 제공합니다.

**Base URL**: `/api/v1/files`

---

## 공통 응답 형식

파일 제공 API는 파일 리소스를 직접 반환합니다. Content-Type은 파일 형식에 따라 자동으로 결정됩니다.

---

## 1. 게시글 이미지 조회

게시글에 첨부된 이미지 파일을 조회합니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/files/images/{year}/{month}/{filename}`  
**인증**: 불필요

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| year | String | ✅ | 년도 (예: 2024) |
| month | String | ✅ | 월 (예: 01) |
| filename | String | ✅ | 파일명 (예: uuid_filename.jpg) |

**요청 예시**: `GET /api/v1/files/images/2024/01/uuid_filename.jpg`

### 응답

**성공 응답 (200 OK)**:

- **Content-Type**: `image/jpeg`, `image/png`, `image/gif`, `image/webp`, `image/bmp` 등
- **Content-Disposition**: `inline; filename="filename.jpg"`
- **Body**: 이미지 파일 바이너리 데이터

**에러 응답**:

- **404 Not Found** (파일을 찾을 수 없음):
```json
{
  "resultCode": "404",
  "msg": "파일을 찾을 수 없습니다."
}
```

- **400 Bad Request** (잘못된 파일 경로 또는 파일명):
```json
{
  "resultCode": "400",
  "msg": "잘못된 파일명입니다."
}
```

---

## 2. 게시글 동영상 조회

게시글에 첨부된 동영상 파일을 조회합니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/files/videos/{year}/{month}/{filename}`  
**인증**: 불필요

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| year | String | ✅ | 년도 (예: 2024) |
| month | String | ✅ | 월 (예: 01) |
| filename | String | ✅ | 파일명 (예: uuid_filename.mp4) |

**요청 예시**: `GET /api/v1/files/videos/2024/01/uuid_filename.mp4`

### 응답

**성공 응답 (200 OK)**:

- **Content-Type**: `video/mp4`, `video/x-msvideo`, `video/quicktime`, `video/webm` 등
- **Content-Disposition**: `inline; filename="filename.mp4"`
- **Body**: 동영상 파일 바이너리 데이터

**에러 응답**:

- **404 Not Found** (파일을 찾을 수 없음):
```json
{
  "resultCode": "404",
  "msg": "파일을 찾을 수 없습니다."
}
```

- **400 Bad Request** (잘못된 파일 경로 또는 파일명):
```json
{
  "resultCode": "400",
  "msg": "잘못된 파일명입니다."
}
```

---

## 3. 전문가 증빙 이미지 조회

전문가 등록 시 업로드한 증빙 이미지를 제공합니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/files/expert-documents/{year}/{month}/{filename}`  
**인증**: 불필요

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| year | String | ✅ | 년도 (예: 2024) |
| month | String | ✅ | 월 (예: 01) |
| filename | String | ✅ | 파일명 (예: uuid_filename.jpg) |

**요청 예시**: `GET /api/v1/files/expert-documents/2024/01/uuid_filename.jpg`

### 응답

**성공 응답 (200 OK)**:

- **Content-Type**: `image/jpeg`, `image/png`, `image/gif`, `image/webp`, `image/bmp` 등
- **Content-Disposition**: `inline; filename="filename.jpg"`
- **Body**: 이미지 파일 바이너리 데이터

**에러 응답**:

- **404 Not Found** (파일을 찾을 수 없음):
```json
{
  "resultCode": "404",
  "msg": "파일을 찾을 수 없습니다."
}
```

- **400 Bad Request** (잘못된 파일 경로 또는 파일명):
```json
{
  "resultCode": "400",
  "msg": "잘못된 파일명입니다."
}
```

---

## 4. 프로필 이미지 조회

사용자 프로필 이미지를 조회합니다. account_id를 파일명으로 사용합니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/files/user/profile/{filename}`  
**인증**: 불필요

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| filename | String | ✅ | 파일명 (account_id.확장자 형식, 예: user@example.com.jpg) |

**요청 예시**: `GET /api/v1/files/user/profile/user@example.com.jpg`

### 응답

**성공 응답 (200 OK)**:

- **Content-Type**: `image/jpeg`, `image/png`, `image/gif`, `image/webp`, `image/bmp` 등
- **Content-Disposition**: `inline; filename="filename.jpg"`
- **Body**: 이미지 파일 바이너리 데이터

**에러 응답**:

- **404 Not Found** (파일을 찾을 수 없음):
```json
{
  "resultCode": "404",
  "msg": "파일을 찾을 수 없습니다."
}
```

- **400 Bad Request** (잘못된 파일 경로 또는 파일명):
```json
{
  "resultCode": "400",
  "msg": "잘못된 파일명입니다."
}
```

---

## 에러 코드

| 에러 코드 | HTTP 상태 | 설명 |
|-----------|-----------|------|
| 200 | OK | 요청 성공 |
| 400 | Bad Request | 잘못된 파일 경로 또는 파일명 |
| 404 | Not Found | 파일을 찾을 수 없음 |

---

## 참고사항

1. **파일 경로 구조**: 
   - 게시글 이미지/동영상: `{basePath}/{year}/{month}/{filename}`
   - 전문가 증빙 이미지: `{basePath}/{year}/{month}/{filename}`
   - 프로필 이미지: `{basePath}/{filename}` (year/month 구조 없음)

2. **Content-Type**: 파일 확장자에 따라 자동으로 결정됩니다:
   - 이미지: `image/jpeg`, `image/png`, `image/gif`, `image/webp`, `image/bmp`
   - 동영상: `video/mp4`, `video/x-msvideo`, `video/quicktime`, `video/webm`

3. **보안**: 경로 조작 방지를 위해 파일명에 `..`, `/`, `\` 문자가 포함되어 있으면 차단됩니다.

4. **파일 접근**: 게시글 조회 API에서 받은 `imageUrls`, `videoUrls`를 통해 파일에 접근할 수 있습니다.

5. **프로필 이미지**: 프로필 이미지는 `account_id.확장자` 형식으로 저장되며, 회원가입 또는 프로필 수정 시 업로드됩니다.

6. **파일 저장**: 파일은 날짜별 디렉토리(YYYY/MM)에 저장되며, UUID를 포함한 고유한 파일명으로 저장됩니다.

7. **파일 삭제**: 게시글 삭제 시 첨부된 모든 이미지 및 동영상 파일이 자동으로 삭제됩니다.

