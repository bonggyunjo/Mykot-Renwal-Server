package com.mrpd.server.global.rsdata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * REST API 응답을 위한 공통 응답 객체
 *
 * <p>모든 API 응답을 표준화하여 일관된 형식으로 반환합니다.</p>
 *
 * @param <T> 응답 데이터의 타입
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@AllArgsConstructor
@Getter
public class RsData<T> {
    /**
     * 응답 결과 코드 (예: "200-1")
     * - 앞부분 숫자: HTTP 상태 코드
     * - 뒷부분: 서브 코드 (옵션)
     */
    private String resultCode;

    /**
     * 응답 메시지
     */
    private String msg;

    /**
     * 실제 응답 데이터 (제네릭 타입)
     */
    private T data;

    /**
     * 데이터 없이 결과 코드와 메시지만 포함하는 응답 생성
     *
     * @param resultCode 결과 코드
     * @param msg 응답 메시지
     */
    public RsData(String resultCode, String msg) {
        this(resultCode, msg, null);
    }

    /**
     * resultCode에서 HTTP 상태 코드를 추출합니다.
     *
     * <p>resultCode가 "200-1" 형식인 경우 앞의 "200"을 반환합니다.</p>
     *
     * @return HTTP 상태 코드
     */
    @JsonIgnore
    public int getStatusCode() {
        return Integer.parseInt(resultCode.split("-")[0]);
    }
}