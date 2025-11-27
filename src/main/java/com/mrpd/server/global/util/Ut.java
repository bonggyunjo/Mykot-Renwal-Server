package com.mrpd.server.global.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 유틸리티 클래스
 *
 * <p>다양한 유틸리티 메서드를 제공합니다:
 * <ul>
 *   <li>JSON과 Map 간 변환</li>
 *   <li>HTTP를 통한 파일 다운로드</li>
 *   <li>시스템 명령어 실행</li>
 * </ul>
 * </p>
 */
public class Ut {

    // 키-값 쌍을 가변 인자로 받아 Map을 생성하는 유틸리티 메서드
    // 사용 예: mapOf("name", "홍길동", "age", 20)
    public static <K, V> Map<K, V> mapOf(Object... args) {
        Map<K, V> map = new LinkedHashMap<>();
        int size = args.length / 2;

        // 인자를 2개씩 묶어서 키-값 쌍으로 처리
        for (int i = 0; i < size; i++) {
            int keyIndex = i * 2;
            int valueIndex = keyIndex + 1;
            K key = (K) args[keyIndex];     // 짝수 인덱스는 키로 사용
            V value = (V) args[valueIndex];  // 홀수 인덱스는 값으로 사용
            map.put(key, value);
        }
        return map;
    }

    /**
     * JSON 관련 유틸리티 메서드를 제공하는 내부 클래스
     */
    public static class json {
        /**
         * Map을 JSON 문자열로 변환합니다.
         *
         * @param map 변환할 Map 객체
         * @return JSON 문자열, 변환 실패 시 null
         */
        public static Object toStr(Map<String, Object> map) {
            try {
                return new ObjectMapper().writeValueAsString(map);
            } catch (JsonProcessingException e) {
                return null;
            }
        }
    }
    /**
     * JSON 문자열을 Map으로 변환합니다.
     *
     * @param jsonStr 변환할 JSON 문자열
     * @return Map 객체, 변환 실패 시 null
     */
    public static Map<String, Object> toMap(String jsonStr) {
        try {
            return new ObjectMapper().readValue(jsonStr, LinkedHashMap.class);
        } catch (JsonProcessingException e) {
            return null;
        }
    }
    /**
     * 파일 관련 유틸리티 메서드를 제공하는 내부 클래스
     */
    public static class file {
        /**
         * HTTP를 통해 파일을 다운로드합니다.
         *
         * <p>1. URL에서 파일을 다운로드합니다.<br>
         * 2. Content-Type 헤더를 확인하여 적절한 확장자를 추가합니다.<br>
         * 3. 지정된 디렉토리에 파일을 저장합니다.</p>
         *
         * @param url 다운로드할 파일의 URL
         * @param dirPath 파일을 저장할 디렉토리 경로
         * @throws RuntimeException 다운로드 실패 시 발생
         */
        public static void downloadByHttp(String url, String dirPath) {
            try {
                HttpClient client = HttpClient.newBuilder()
                        .followRedirects(HttpClient.Redirect.NORMAL)
                        .build();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .GET()
                        .build();

                // 먼저 헤더만 가져오기 위한 HEAD 요청
                HttpResponse<Void> headResponse = client.send(
                        HttpRequest.newBuilder(URI.create(url))
                                .method("HEAD", HttpRequest.BodyPublishers.noBody())
                                .build(),
                        HttpResponse.BodyHandlers.discarding()
                );

                // 실제 파일 다운로드
                HttpResponse<Path> response = client.send(request,
                        HttpResponse.BodyHandlers.ofFile(
                                createTargetPath(url, dirPath, headResponse)
                        ));
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException("다운로드 중 오류 발생: " + e.getMessage(), e);
            }
        }

        /**
         * 파일 저장 경로를 생성합니다.
         *
         * <p>디렉토리가 없으면 생성하고, URL과 Content-Type을 기반으로 파일명과 확장자를 결정합니다.</p>
         *
         * @param url 다운로드한 URL
         * @param dirPath 저장할 디렉토리 경로
         * @param response HTTP 응답 객체 (Content-Type 확인용)
         * @return 파일 저장 경로
         */
        private static Path createTargetPath(String url, String dirPath, HttpResponse<?> response) {
            // 디렉토리가 없으면 생성
            Path directory = Path.of(dirPath);
            if (!Files.exists(directory)) {
                try {
                    Files.createDirectories(directory);
                } catch (IOException e) {
                    throw new RuntimeException("디렉토리 생성 실패: " + e.getMessage(), e);
                }
            }

            // 파일명 생성
            String filename = getFilenameFromUrl(url);
            String extension = getExtensionFromResponse(response);

            return directory.resolve(filename + extension);
        }

        /**
         * URL에서 파일명을 추출합니다.
         *
         * @param url 파일 URL
         * @return 파일명 (확장자 제외), 추출 실패 시 타임스탬프 사용
         */
        private static String getFilenameFromUrl(String url) {
            try {
                String path = new URI(url).getPath();
                String filename = Path.of(path).getFileName().toString();
                // 확장자 제거
                return filename.contains(".")
                        ? filename.substring(0, filename.lastIndexOf('.'))
                        : filename;
            } catch (URISyntaxException e) {
                // URL에서 파일명을 추출할 수 없는 경우 타임스탬프 사용
                return "download_" + System.currentTimeMillis();
            }
        }

        /**
         * HTTP 응답의 Content-Type을 기반으로 파일 확장자를 결정합니다.
         *
         * @param response HTTP 응답 객체
         * @return 파일 확장자 (예: .json, .jpg, .pdf 등)
         */
        private static String getExtensionFromResponse(HttpResponse<?> response) {
            return response.headers()
                    .firstValue("Content-Type")
                    .map(contentType -> {
                        // MIME 타입에 따른 확장자 매핑
                        return switch (contentType.split(";")[0].trim().toLowerCase()) {
                            case "application/json" -> ".json";
                            case "text/plain" -> ".txt";
                            case "text/html" -> ".html";
                            case "image/jpeg" -> ".jpg";
                            case "image/png" -> ".png";
                            case "application/pdf" -> ".pdf";
                            case "application/xml" -> ".xml";
                            case "application/zip" -> ".zip";
                            default -> "";
                        };
                    })
                    .orElse("");
        }

    }

    /**
     * HTTP 요청 관련 유틸리티 메서드를 제공하는 내부 클래스
     */
    public static class http {
        /**
         * 클라이언트의 실제 IP 주소를 추출합니다.
         *
         * <p>프록시나 로드밸런서를 거치는 경우를 고려하여 다음 순서로 IP를 추출합니다:</p>
         * <ol>
         *   <li>X-Forwarded-For 헤더 확인 (첫 번째 IP)</li>
         *   <li>X-Real-IP 헤더 확인</li>
         *   <li>RemoteAddr 사용</li>
         * </ol>
         *
         * @param request HTTP 요청 객체
         * @return 클라이언트 IP 주소, 추출 실패 시 "unknown" 반환
         */
        public static String getClientIp(HttpServletRequest request) {
            String ip = request.getHeader("X-Forwarded-For");
            
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("X-Real-IP");
            }
            
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("Proxy-Client-IP");
            }
            
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("WL-Proxy-Client-IP");
            }
            
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("HTTP_CLIENT_IP");
            }
            
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("HTTP_X_FORWARDED_FOR");
            }
            
            // X-Forwarded-For는 여러 IP가 콤마로 구분되어 있을 수 있음 (프록시 체인)
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                // 첫 번째 IP를 사용
                int index = ip.indexOf(',');
                if (index != -1) {
                    ip = ip.substring(0, index);
                }
                return ip.trim();
            }
            
            // 모든 헤더에서 찾지 못한 경우 RemoteAddr 사용
            ip = request.getRemoteAddr();
            
            // localhost인 경우 처리
            if (ip == null || ip.isEmpty() || "0:0:0:0:0:0:0:1".equals(ip)) {
                return "127.0.0.1";
            }
            
            return ip;
        }
    }

    /**
     * 시스템 명령어 실행 관련 유틸리티 클래스
     */
    public static class cmd {
        /**
         * 명령어를 비동기로 실행합니다.
         *
         * @param cmd 실행할 PowerShell 명령어
         */
        public static void runAsync(String cmd) {
            new Thread(() -> {
                run(cmd);
            }).start();
        }

        /**
         * 명령어를 동기로 실행합니다.
         *
         * <p>PowerShell을 통해 명령어를 실행하며, 최대 1분간 대기합니다.</p>
         *
         * @param cmd 실행할 PowerShell 명령어
         */
        public static void run(String cmd) {
            try {
                ProcessBuilder processBuilder = new ProcessBuilder("powershell", "-Command", cmd);
                Process process = processBuilder.start();
                process.waitFor(1, TimeUnit.MINUTES);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}