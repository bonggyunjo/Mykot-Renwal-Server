package com.mrpd.server.domain.payment.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inicis.std.util.HttpUtil;
import com.inicis.std.util.SignatureUtil;
import com.mrpd.server.domain.payment.dto.PaymentResultDto;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PaymentService {
    @Value("${inicis.mid}")
    private String mid;

    @Value("${inicis.signKey}")
    private String signKey;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, String> getPaymentRequestParams() throws Exception {
        String timestamp = SignatureUtil.getTimestamp();
        String orderNumber = mid + "_" + timestamp;
        String price = "1000";

        String mKey = SignatureUtil.hash(signKey, "SHA-256");

        Map<String, String> signParam = new HashMap<>();
        signParam.put("oid", orderNumber);
        signParam.put("price", price);
        signParam.put("timestamp", timestamp);

        String signature = SignatureUtil.makeSignature(signParam);

        signParam.put("signKey", signKey);
        String verification = SignatureUtil.makeSignature(signParam);

        Map<String, String> params = new HashMap<>();
        params.put("mid", mid);
        params.put("oid", orderNumber);
        params.put("price", price);
        params.put("timestamp", timestamp);
        params.put("mKey", mKey);
        params.put("signature", signature);
        params.put("verification", verification);

        return params;
    }

    public String requestFinalApproval(Map<String, String> authParams) throws Exception {
        String authToken = authParams.get("authToken");
        String authUrl = authParams.get("authUrl");
        String mid = authParams.get("mid");
        String timestamp = SignatureUtil.getTimestamp();

        Map<String, String> signParam = new HashMap<>();
        signParam.put("authToken", authToken);
        signParam.put("timestamp", timestamp);

        String signature = SignatureUtil.makeSignature(signParam);
        signParam.put("signKey", signKey);
        String verification = SignatureUtil.makeSignature(signParam);

        Map<String, String> authMap = new HashMap<>();
        authMap.put("mid", mid);
        authMap.put("authToken", authToken);
        authMap.put("signature", signature);
        authMap.put("verification", verification);
        authMap.put("timestamp", timestamp);
        authMap.put("format", "JSON");

        HttpUtil httpUtil = new HttpUtil();
        String authResult = httpUtil.processHTTP(authMap, authUrl);

        PaymentResultDto resultDto = objectMapper.readValue(authResult, PaymentResultDto.class);

        if ("0000".equals(resultDto.getResultCode())) {
            log.info(
                    "결제 승인 성공 | TID: {} | 금액: {} | 수단: {}",
                    resultDto.getTid(),
                    resultDto.getTotPrice(),
                    resultDto.getPayMethod());
        } else {
            log.error(
                    "결제 승인 실패 | 코드: {} | 메시지: {}",
                    resultDto.getResultCode(),
                    resultDto.getResultMsg());
        }

        return authResult;
    }
}
