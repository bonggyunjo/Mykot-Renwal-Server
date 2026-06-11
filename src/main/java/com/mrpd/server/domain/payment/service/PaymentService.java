package com.mrpd.server.domain.payment.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inicis.std.util.HttpUtil;
import com.inicis.std.util.SignatureUtil;
import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.payment.dto.PaymentHistoryDto;
import com.mrpd.server.domain.payment.dto.PaymentResultDto;
import com.mrpd.server.domain.payment.dto.SettlementListDto;
import com.mrpd.server.domain.payment.entity.Payment;
import com.mrpd.server.domain.payment.entity.Reservation;
import com.mrpd.server.domain.payment.repository.PaymentRepository;
import com.mrpd.server.domain.payment.repository.ReservationRepository;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.domain.supporter.repository.SupporterRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {
    @Value("${inicis.mid}")
    private String mid;

    @Value("${inicis.signKey}")
    private String signKey;

    @Getter
    @Value("${custom.dev.backUrl}")
    private String backUrl;

    public String getReturnUrl() {
        return backUrl + "/api/v1/payment/return";
    }

    public String getCloseUrl() {
        return backUrl + "/api/v1/payment/close";
    }

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final SupporterRepository supporterRepository;
    private final FileStorageService fileStorageService;
    private final ReservationRepository reservationRepository;

    public Map<String, String> parseJsonToMap(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, String>>() {});
        } catch (Exception e) {
            log.error("JSON 파싱 중 오류 발생: {}", e.getMessage());
            throw new RuntimeException("결제 결과 데이터를 읽는 데 실패했습니다.");
        }
    }

    public Map<String, String> getPaymentRequestParams(String orderId, String price)
            throws Exception {
        String timestamp = SignatureUtil.getTimestamp();
        String orderNumber =
                (orderId != null && !orderId.isEmpty()) ? orderId : mid + "_" + timestamp;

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

    @Transactional
    public void processPaymentSuccess(
            Map<String, String> resultMap,
            Long buyerId,
            Long mateId,
            Integer hours,
            Integer peopleCount) {
        String resultCode = resultMap.get("resultCode");
        if (!"0000".equals(resultCode)) {
            throw new RuntimeException("결제 승인 실패: " + resultMap.get("resultMsg"));
        }

        User buyer =
                userRepository
                        .findById(buyerId)
                        .orElseThrow(() -> new RuntimeException("구매자 정보를 찾을 수 없습니다."));

        Supporter supporter =
                supporterRepository
                        .findById(mateId)
                        .orElseThrow(() -> new RuntimeException("메이트 정보를 찾을 수 없습니다."));

        Payment payment =
                Payment.builder()
                        .tid(resultMap.get("tid"))
                        .amount(Long.parseLong(resultMap.get("TotPrice")))
                        .payMethod(resultMap.get("payMethod"))
                        .status(Payment.PaymentStatus.PAID)
                        .settlementStatus(Payment.SettlementStatus.NOT_STARTED)
                        .buyer(buyer)
                        .mate(supporter)
                        .hours(hours)
                        .peopleCount(peopleCount)
                        .build();

        paymentRepository.save(payment);

        Reservation reservation =
                Reservation.builder()
                        .payment(payment)
                        .supporter(supporter)
                        .user(buyer)
                        .status(Reservation.ReservationStatus.PENDING)
                        .build();
        reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
    public List<PaymentHistoryDto> getMyPaymentHistory(Long buyerId) {
        List<Payment> payments = paymentRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId);
        List<Long> mateUserIds =
                payments.stream().map(p -> p.getMate().getId()).distinct().toList();
        Map<Long, Supporter> supporterMap =
                supporterRepository.findAllByUserIdIn(mateUserIds).stream()
                        .collect(Collectors.toMap(s -> s.getUser().getId(), s -> s));

        return payments.stream()
                .map(
                        payment -> {
                            Supporter supporter = payment.getMate();
                            String profileUrl = "";
                            if (supporter != null && supporter.getProfileImageUrl() != null) {
                                profileUrl =
                                        fileStorageService.getProfileImageUrl(
                                                supporter.getProfileImageUrl());
                            }
                            Reservation reservation =
                                    reservationRepository
                                            .findByPaymentId(payment.getId())
                                            .orElse(null);

                            return PaymentHistoryDto.builder()
                                    .id(payment.getId())
                                    .mateId(supporter != null ? supporter.getId() : null)
                                    .mateName(
                                            supporter != null ? supporter.getName() : "알 수 없는 메이트")
                                    .mateProfile(profileUrl)
                                    .amount(payment.getAmount())
                                    .hours(payment.getHours())
                                    .createdAt(payment.getCreatedAt())
                                    .rateType(supporter != null ? supporter.getRateType() : "hours")
                                    .reservationId(reservation != null ? reservation.getId() : null)
                                    .reservationStatus(
                                            reservation != null
                                                    ? reservation.getStatus().name()
                                                    : null)
                                    .build();
                        })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SettlementListDto> getMateSettlementList(Long mateId) {
        List<Payment> payments = paymentRepository.findByMateIdWithBuyer(mateId);
        if (payments.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> paymentIds = payments.stream().map(Payment::getId).toList();
        List<Reservation> reservations = reservationRepository.findAllByPaymentIdIn(paymentIds);

        Map<Long, Reservation> reservationMap =
                reservations.stream()
                        .collect(Collectors.toMap(r -> r.getPayment().getId(), r -> r));
        Supporter supporter = supporterRepository.findById(mateId).orElse(null);

        double feeRate = 0.15;
        if (supporter != null && supporter.getCustomFeeRate() != null) {
            feeRate = supporter.getCustomFeeRate();
        }
        final double finalFeeRate = feeRate;

        return payments.stream()
                .map(
                        p -> {
                            long total = p.getAmount();
                            long fee = (long) (total * finalFeeRate);
                            Reservation reservation = reservationMap.get(p.getId());

                            return SettlementListDto.builder()
                                    .id(p.getId())
                                    .buyerNickname(p.getBuyer().getNickname())
                                    .mateId(mateId)
                                    .mateName(
                                            supporter != null ? supporter.getName() : "알 수 없는 메이트")
                                    .totalAmount(total)
                                    .fee(fee)
                                    .settlementAmount(total - fee)
                                    .feeRate(finalFeeRate)
                                    .hours(p.getHours())
                                    .status(p.getSettlementStatus().name())
                                    .serviceDate(p.getCreatedAt())
                                    .rateType(supporter != null ? supporter.getRateType() : "hour")
                                    .reservationId(reservation != null ? reservation.getId() : null)
                                    .reservationStatus(
                                            reservation != null
                                                    ? reservation.getStatus().name()
                                                    : null)
                                    .build();
                        })
                .collect(Collectors.toList());
    }

    @Transactional
    public void completeSettlement(Long mateId) {
        List<Payment> waitingPayments =
                paymentRepository.findByMateIdAndSettlementStatus(
                        mateId, Payment.SettlementStatus.WAITING);
        if (waitingPayments.isEmpty()) {
            throw new IllegalArgumentException("정산 대기 중인 결제 내역이 없습니다. 메이트 ID: " + mateId);
        }
        waitingPayments.forEach(
                payment -> payment.setSettlementStatus(Payment.SettlementStatus.COMPLETED));
    }

    @Transactional
    public void updateSupporterFeeRate(Long mateId, Double newRate) {
        Supporter supporter =
                supporterRepository
                        .findById(mateId)
                        .orElseThrow(() -> new IllegalArgumentException("해당 메이트를 찾을 수 없습니다."));
        supporter.setCustomFeeRate(newRate);
    }

    public String getBankCode(String bankName) {
        if (bankName == null || bankName.isBlank()) return "000";
        String cleanName = bankName.replaceAll("\\s", "");

        if (cleanName.contains("국민")) return "004";
        if (cleanName.contains("경남")) return "039";
        if (cleanName.contains("우리")) return "020";
        if (cleanName.contains("신한")) return "088";
        if (cleanName.contains("하나") || cleanName.contains("KEB")) return "081";
        if (cleanName.contains("농협")) return "011";
        if (cleanName.contains("기업")) return "003";
        if (cleanName.contains("외환")) return "005";
        if (cleanName.contains("수협")) return "007";
        if (cleanName.contains("부산")) return "032";
        if (cleanName.contains("대구")) return "031";
        if (cleanName.contains("광주")) return "034";
        if (cleanName.contains("전북")) return "037";
        if (cleanName.contains("제주")) return "035";
        if (cleanName.contains("산업")) return "002";
        if (cleanName.contains("제일") || cleanName.contains("SC")) return "023";
        if (cleanName.contains("씨티")) return "027";
        if (cleanName.contains("우체국")) return "071";
        if (cleanName.contains("신협")) return "048";
        if (cleanName.contains("새마을")) return "045";
        if (cleanName.contains("저축")) return "050";
        if (cleanName.contains("카카오")) return "090";
        if (cleanName.contains("토스")) return "092";
        if (cleanName.contains("케이")) return "089";

        return "000";
    }

    @Transactional(readOnly = true)
    public List<SettlementListDto> getAllSettlementList() {
        List<Payment> payments = paymentRepository.findAllWithDetails();
        List<Long> mateIds = payments.stream().map(p -> p.getMate().getId()).distinct().toList();

        Map<Long, Supporter> supporterMap =
                supporterRepository.findAllById(mateIds).stream()
                        .collect(Collectors.toMap(Supporter::getId, s -> s));

        Map<String, List<Payment>> groupedBySupporter =
                payments.stream()
                        .filter(p -> p.getStatus() == Payment.PaymentStatus.PAID)
                        .collect(
                                Collectors.groupingBy(
                                        p ->
                                                p.getMate().getId()
                                                        + ":"
                                                        + p.getSettlementStatus().name()));

        return groupedBySupporter.entrySet().stream()
                .map(
                        entry -> {
                            String[] keyParts = entry.getKey().split(":");
                            Long mateId = Long.parseLong(keyParts[0]);
                            String status = keyParts[1];
                            List<Payment> matePayments = entry.getValue();

                            Supporter supporter = supporterMap.get(mateId);
                            if (supporter == null) return null;

                            double feeRate =
                                    (supporter.getCustomFeeRate() != null)
                                            ? supporter.getCustomFeeRate()
                                            : 0.15;

                            long totalAmount =
                                    matePayments.stream().mapToLong(Payment::getAmount).sum();
                            long totalFee = (long) (totalAmount * feeRate);
                            long totalSettlementAmount = totalAmount - totalFee;
                            int totalHours =
                                    matePayments.stream().mapToInt(Payment::getHours).sum();

                            return SettlementListDto.builder()
                                    .mateId(mateId)
                                    .mateName(supporter.getName())
                                    .totalAmount(totalAmount)
                                    .feeRate(feeRate)
                                    .fee(totalFee)
                                    .settlementAmount(totalSettlementAmount)
                                    .hours(totalHours)
                                    .serviceRate(supporter.getServiceRate())
                                    .rateType(supporter.getRateType())
                                    .bankName(supporter.getBankName())
                                    .bankCode(getBankCode(supporter.getBankName()))
                                    .accountNumber(supporter.getAccountNumber())
                                    .status(status)
                                    .build();
                        })
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(SettlementListDto::getStatus).reversed())
                .collect(Collectors.toList());
    }

    public boolean requestInicisRefund(Payment payment) throws Exception {
        SimpleDateFormat fourteenFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        String timestamp = fourteenFormat.format(new Date());
        String type = "refund";
        String clientIp = "127.0.0.1";
        String key = signKey;

        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("tid", payment.getTid());
        dataMap.put("msg", "예약 거절 환불");

        JSONObject dataJson = new JSONObject(dataMap);

        String plainTxt = key + mid + type + timestamp + dataJson;
        plainTxt = plainTxt.replaceAll("\\\\", "");

        String hashData = calculateSHA512(plainTxt);

        JSONObject respJson = new JSONObject();
        respJson.put("mid", mid);
        respJson.put("type", type);
        respJson.put("timestamp", timestamp);
        respJson.put("clientIp", clientIp);
        respJson.put("data", dataJson);
        respJson.put("hashData", hashData);

        String apiUrl = "https://iniapi.inicis.com/v2/pg/refund";
        URL reqUrl = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection) reqUrl.openConnection();

        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);

        try (java.io.OutputStream os = conn.getOutputStream()) {
            os.write(respJson.toString().getBytes(StandardCharsets.UTF_8));
            os.flush();
        }
        try (BufferedReader br =
                new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String responseLine = br.readLine();
            Map<String, Object> responseMap =
                    objectMapper.readValue(responseLine, new TypeReference<>() {});
            String resultCode = (String) responseMap.get("resultCode");

            if ("00".equals(resultCode) || "0000".equals(resultCode)) {
                payment.setStatus(Payment.PaymentStatus.CANCELLED);
                return true;
            } else {
                log.error("환불 실패 사유: {}", responseMap.get("resultMsg"));
                return false;
            }
        } catch (Exception e) {
            log.error("환불 통신 중 오류: {}", e.getMessage());
            return false;
        }
    }

    private String calculateSHA512(String plainText) throws Exception {
        java.security.MessageDigest msg = java.security.MessageDigest.getInstance("SHA-512");
        msg.update(plainText.getBytes());
        return String.format("%0128x", new java.math.BigInteger(1, msg.digest()));
    }

    @Transactional(readOnly = true)
    public List<SettlementListDto> getSettlementListByUserId(Long userId) {
        Supporter supporter =
                supporterRepository
                        .findByUserId(userId)
                        .orElseThrow(() -> new RuntimeException("서포터즈 권한이 없는 사용자입니다."));
        return getMateSettlementList(supporter.getId());
    }

    @Transactional(readOnly = true)
    public List<SettlementListDto> getMonthlySettlement(Long userId, String yearMonth) {
        Supporter supporter =
                supporterRepository
                        .findByUserId(userId)
                        .orElseThrow(() -> new RuntimeException("서포터 정보를 찾을 수 없습니다."));

        java.time.YearMonth targetMonth = java.time.YearMonth.parse(yearMonth);
        java.time.Instant start =
                targetMonth.atDay(1).atStartOfDay().toInstant(java.time.ZoneOffset.UTC);
        java.time.Instant end =
                targetMonth
                        .atEndOfMonth()
                        .atTime(java.time.LocalTime.MAX)
                        .toInstant(java.time.ZoneOffset.UTC);

        List<Payment> payments =
                paymentRepository.findByMateIdAndCreatedAtBetweenWithBuyer(
                        supporter.getId(), start, end);
        if (payments.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> paymentIds = payments.stream().map(Payment::getId).toList();
        List<Reservation> reservations = reservationRepository.findAllByPaymentIdIn(paymentIds);
        Map<Long, Reservation> reservationMap =
                reservations.stream()
                        .collect(Collectors.toMap(r -> r.getPayment().getId(), r -> r));

        double totalFeeRate =
                (supporter.getCustomFeeRate() != null) ? supporter.getCustomFeeRate() : 0.15;

        return payments.stream()
                .filter(p -> p.getStatus() == Payment.PaymentStatus.PAID)
                .map(
                        p -> {
                            long total = p.getAmount();

                            long tax = (long) (total * 0.033);
                            double platformRate = totalFeeRate - 0.033;
                            long platformFee = (long) (total * platformRate);
                            long finalSettlement = total - tax - platformFee;

                            Reservation reservation = reservationMap.get(p.getId());

                            return SettlementListDto.builder()
                                    .id(p.getId())
                                    .buyerNickname(p.getBuyer().getNickname())
                                    .mateId(supporter.getId())
                                    .mateName(supporter.getName())
                                    .totalAmount(total)
                                    .fee(platformFee)
                                    .taxAmount(tax)
                                    .settlementAmount(finalSettlement)
                                    .feeRate(platformRate)
                                    .hours(p.getHours())
                                    .status(p.getSettlementStatus().name())
                                    .serviceDate(p.getCreatedAt())
                                    .rateType(supporter.getRateType())
                                    .reservationId(reservation != null ? reservation.getId() : null)
                                    .reservationStatus(
                                            reservation != null
                                                    ? reservation.getStatus().name()
                                                    : null)
                                    .build();
                        })
                .collect(Collectors.toList());
    }

    @Transactional
    public void processPayPalPaymentSuccess(
            String paypalOrderId,
            String paypalTid,
            Long krwAmount,
            Long buyerId,
            Long mateId,
            Integer hours,
            Integer peopleCount) {

        User buyer =
                userRepository
                        .findById(buyerId)
                        .orElseThrow(() -> new RuntimeException("구매자 정보를 찾을 수 없습니다."));

        Supporter supporter =
                supporterRepository
                        .findById(mateId)
                        .orElseThrow(() -> new RuntimeException("메이트 정보를 찾을 수 없습니다."));

        Payment payment =
                Payment.builder()
                        .tid(paypalTid)
                        .amount(krwAmount)
                        .payMethod("PAYPAL")
                        .status(Payment.PaymentStatus.PAID)
                        .settlementStatus(Payment.SettlementStatus.NOT_STARTED)
                        .buyer(buyer)
                        .mate(supporter)
                        .hours(hours)
                        .peopleCount(peopleCount)
                        .build();

        paymentRepository.save(payment);

        Reservation reservation =
                Reservation.builder()
                        .payment(payment)
                        .supporter(supporter)
                        .user(buyer)
                        .status(Reservation.ReservationStatus.PENDING)
                        .build();

        reservationRepository.save(reservation);
    }

    @Value("${paypal.client}")
    private String clientId;

    @Value("${paypal.secret}")
    private String secret;

    @Value("${paypal.mode}")
    private String paypalMode;

    public boolean requestPayPalRefund(Payment payment) {
        try {
            String baseDomain =
                    "live".equalsIgnoreCase(paypalMode)
                            ? "https://api-m.paypal.com"
                            : "https://api-m.sandbox.paypal.com";

            URL tokenUrl = new URL(baseDomain + "/v1/oauth2/token");
            HttpURLConnection tokenConn = (HttpURLConnection) tokenUrl.openConnection();
            tokenConn.setRequestMethod("POST");

            String authString = clientId + ":" + secret;
            String base64Auth =
                    Base64.getEncoder().encodeToString(authString.getBytes(StandardCharsets.UTF_8));
            tokenConn.setRequestProperty("Authorization", "Basic " + base64Auth);
            tokenConn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            tokenConn.setDoOutput(true);

            try (java.io.OutputStream os = tokenConn.getOutputStream()) {
                os.write("grant_type=client_credentials".getBytes(StandardCharsets.UTF_8));
            }

            if (tokenConn.getResponseCode() != 200) {
                log.error("페이팔 인증 토큰 발급 실패 | 응답 코드: {}", tokenConn.getResponseCode());
                return false;
            }

            String tokenResponse;
            try (BufferedReader br =
                    new BufferedReader(
                            new InputStreamReader(
                                    tokenConn.getInputStream(), StandardCharsets.UTF_8))) {
                tokenResponse = br.lines().collect(Collectors.joining());
            }

            Map<String, Object> tokenMap =
                    objectMapper.readValue(
                            tokenResponse, new TypeReference<Map<String, Object>>() {});
            String accessToken = (String) tokenMap.get("access_token");

            String captureId = payment.getTid();
            String refundApiUrl = baseDomain + "/v2/payments/captures/" + captureId + "/refund";

            URL refundUrl = new URL(refundApiUrl);
            HttpURLConnection refundConn = (HttpURLConnection) refundUrl.openConnection();
            refundConn.setRequestMethod("POST");
            refundConn.setRequestProperty("Content-Type", "application/json");

            refundConn.setRequestProperty("Authorization", "Bearer " + accessToken);
            refundConn.setDoOutput(true);

            String jsonInputString = "{}";
            try (java.io.OutputStream os = refundConn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = refundConn.getResponseCode();
            if (responseCode == 201) {
                payment.setStatus(Payment.PaymentStatus.CANCELLED);
                log.info("페이팔 전체 환불 성공 | Capture ID: {}", captureId);
                return true;
            } else {
                try (BufferedReader errorBr =
                        new BufferedReader(
                                new InputStreamReader(
                                        refundConn.getErrorStream(), StandardCharsets.UTF_8))) {
                    String errorResponse = errorBr.lines().collect(Collectors.joining());
                    log.error(
                            "페이팔 환불 실패 상세 사유 | 응답 코드: {} | 에러 내용: {}", responseCode, errorResponse);
                } catch (Exception ex) {
                    log.error("페이팔 환불 실패 | 응답 코드: {}", responseCode);
                }
                return false;
            }

        } catch (Exception e) {
            log.error("페이팔 환불 처리 중 예외 발생: {}", e.getMessage());
            return false;
        }
    }

    public Map<String, String> getMobilePaymentRequestParams(
            String price, User buyer, Long mateId, Integer hours) {
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String orderNumber = "wpay_" + timestamp;

        Map<String, String> params = new HashMap<>();
        params.put("P_MID", mid);
        params.put("P_OID", orderNumber);
        params.put("P_AMT", price);
        params.put("P_GOODS", "MYKOT");
        params.put("P_UNAME", buyer.getName());
        String cleanPhone =
                buyer.getPhone() != null ? buyer.getPhone().replaceAll("[^0-9]", "") : "";
        params.put("P_MOBILE", cleanPhone);
        params.put("P_EMAIL", buyer.getEmail());

        params.put("P_NEXT_URL", backUrl + "/api/v1/payment/return-mobile");
        String notationData = "buyerId=" + buyer.getId() + "&mateId=" + mateId + "&hours=" + hours;
        params.put("P_NOTI", notationData);

        return params;
    }
}
