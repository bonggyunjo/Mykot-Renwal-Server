package com.mrpd.server.domain.payment.controller;

import com.mrpd.server.domain.payment.dto.PaymentHistoryDto;
import com.mrpd.server.domain.payment.dto.SettlementListDto;
import com.mrpd.server.domain.payment.service.PaymentService;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.domain.supporter.entity.SupporterOption;
import com.mrpd.server.domain.supporter.repository.SupporterRepository;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.security.SecurityUser;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Controller
@RequestMapping("api/v1/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final UserRepository userRepository;
    private final SupporterRepository supporterRepository;

    @Value("${custom.dev.backUrl}")
    private String backUrl;

    @GetMapping("/generate-url")
    @ResponseBody
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, String>> generatePaymentUrl(
            @RequestParam("amount") Long clientAmount,
            @RequestParam("hours") Integer hours,
            @RequestParam("peopleCount") Integer peopleCount,
            @RequestParam(value = "optionNames", required = false) List<String> optionNames,
            @RequestParam("mateId") Long mateId,
            @RequestParam("buyerId") Long buyerId,
            HttpServletRequest request) {

        Supporter supporter =
                supporterRepository
                        .findById(mateId)
                        .orElseThrow(() -> new RuntimeException("해당 메이트 정보를 찾을 수 없습니다."));

        Long dbServiceRate = supporter.getServiceRate();
        Long serverCalculatedAmount = dbServiceRate * hours * peopleCount;
        if (optionNames != null && !optionNames.isEmpty()) {
            Long optionsTotal =
                    supporter.getAdditionalOptions().stream()
                            .filter(opt -> optionNames.contains(opt.getName()))
                            .mapToLong(SupporterOption::getPrice)
                            .sum();
            serverCalculatedAmount += optionsTotal;
        }
        if (!serverCalculatedAmount.equals(clientAmount)) {
            throw new RuntimeException("결제 금액이 불일치합니다.");
        }

        String userAgent = request.getHeader("User-Agent");
        boolean isMobileOrApp =
                userAgent != null
                        && (userAgent.contains("Mobile") || userAgent.contains("Capacitor"));

        String targetEndpoint = isMobileOrApp ? "request-mobile" : "request";

        String paymentUrl =
                String.format(
                        "%s/api/v1/payment/%s?amount=%s&hours=%s&peopleCount=%s&mateId=%s&buyerId=%s",
                        backUrl,
                        targetEndpoint,
                        serverCalculatedAmount,
                        hours,
                        peopleCount,
                        mateId,
                        buyerId);

        Map<String, String> response = new HashMap<>();
        response.put("paymentUrl", paymentUrl);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/request-mobile")
    public String checkoutMobile(
            @RequestParam("amount") String amount,
            @RequestParam("hours") Integer hours,
            @RequestParam("mateId") Long mateId,
            @RequestParam("buyerId") Long buyerId,
            Model model)
            throws Exception {

        User user =
                userRepository
                        .findById(buyerId)
                        .orElseThrow(
                                () -> new RuntimeException("해당 ID의 사용자를 찾을 수 없습니다: " + buyerId));

        Map<String, String> mobileParams =
                paymentService.getMobilePaymentRequestParams(amount, user, mateId, hours);

        model.addAttribute("params", mobileParams);
        model.addAttribute("P_INI_PAYMENT", "CARD");

        return "payment/checkout_mobile";
    }

    @PostMapping("/return-mobile")
    public String mobilePaymentReturn(HttpServletRequest request, Model model) throws Exception {
        String pStatus = request.getParameter("P_STATUS");
        String pRmesg = request.getParameter("P_RMESG1");
        String pNoti = request.getParameter("P_NOTI");

        if ("00".equals(pStatus)) {
            Map<String, String> dataMap = new HashMap<>();
            if (pNoti != null && !pNoti.isEmpty()) {
                String[] pairs = pNoti.split("&");
                for (String pair : pairs) {
                    String[] keyValue = pair.split("=");
                    if (keyValue.length == 2) {
                        dataMap.put(keyValue[0], keyValue[1]);
                    }
                }
            }
            Long buyerId = Long.parseLong(dataMap.getOrDefault("buyerId", "0"));
            Long mateId = Long.parseLong(dataMap.getOrDefault("mateId", "0"));
            Integer hours = Integer.parseInt(dataMap.getOrDefault("hours", "1"));
            Integer peopleCount = Integer.parseInt(dataMap.getOrDefault("peopleCount", "1"));
            Map<String, String> resultMap = new HashMap<>();
            resultMap.put("resultCode", "0000");
            resultMap.put("tid", request.getParameter("P_TID"));
            resultMap.put("TotPrice", request.getParameter("P_AMT"));
            resultMap.put("payMethod", request.getParameter("P_TYPE"));

            paymentService.processPaymentSuccess(resultMap, buyerId, mateId, hours, peopleCount);
            return "redirect:mykot://payment/success";

        } else {
            log.warn("모바일 결제 인증 실패 | 사유: {}", pRmesg);
            model.addAttribute("message", pRmesg);
            return "payment/error";
        }
    }

    @GetMapping("/request")
    public String checkout(
            @RequestParam("amount") String amount,
            @RequestParam("hours") Integer hours,
            @RequestParam("mateId") Long mateId,
            @RequestParam("buyerId") Long buyerId,
            Model model)
            throws Exception {

        User user =
                userRepository
                        .findById(buyerId)
                        .orElseThrow(
                                () -> new RuntimeException("해당 ID의 사용자를 찾을 수 없습니다: " + buyerId));

        Map<String, String> params = paymentService.getPaymentRequestParams(null, amount);
        model.addAllAttributes(params);
        model.addAttribute("returnUrl", paymentService.getReturnUrl());
        model.addAttribute("closeUrl", paymentService.getCloseUrl());
        model.addAttribute("goodname", "MYKOT");
        model.addAttribute("buyername", user.getName());
        model.addAttribute("buyertel", user.getPhone());
        model.addAttribute("buyeremail", user.getEmail());

        String merchantData = "buyerId=" + buyerId + "&mateId=" + mateId + "&hours=" + hours;
        model.addAttribute("merchantData", merchantData);

        return "payment/checkout";
    }

    @PostMapping("/return")
    public String paymentReturn(HttpServletRequest request, Model model) throws Exception {
        String mid = request.getParameter("mid");
        String orderNumber = request.getParameter("orderNumber");
        if (orderNumber == null) {
            orderNumber = request.getParameter("oid");
        }
        String authToken = request.getParameter("authToken");
        String resultCode = request.getParameter("resultCode");
        String merchantData = request.getParameter("merchantData");

        if ("0000".equals(resultCode)) {
            Map<String, String> authParams = new HashMap<>();
            authParams.put("authToken", authToken);
            authParams.put("authUrl", request.getParameter("authUrl"));
            authParams.put("mid", mid);

            String finalResultJson = paymentService.requestFinalApproval(authParams);
            Map<String, String> resultMap = paymentService.parseJsonToMap(finalResultJson);
            Map<String, String> dataMap = new HashMap<>();
            if (merchantData != null && !merchantData.isEmpty()) {
                String[] pairs = merchantData.split("&");
                for (String pair : pairs) {
                    String[] keyValue = pair.split("=");
                    if (keyValue.length == 2) {
                        dataMap.put(keyValue[0], keyValue[1]);
                    }
                }
            }

            Long buyerId = Long.parseLong(dataMap.getOrDefault("buyerId", "0"));
            Long mateId = Long.parseLong(dataMap.getOrDefault("mateId", "0"));
            Integer hours = Integer.parseInt(dataMap.getOrDefault("hours", "1"));
            Integer peopleCount = Integer.parseInt(dataMap.getOrDefault("peopleCount", "1"));

            paymentService.processPaymentSuccess(resultMap, buyerId, mateId, hours, peopleCount);

            model.addAttribute(
                    "script",
                    "if (window.opener) {"
                            + "  window.opener.postMessage({ type: 'PAYMENT_SUCCESS', tid: '"
                            + resultMap.get("tid")
                            + "' }, '*');"
                            + "  window.close();"
                            + "} else { self.close(); }");

            return "payment/callback";

        } else {
            log.warn("결제 인증 실패 | 사유: {}", request.getParameter("resultMsg"));
            model.addAttribute("message", request.getParameter("resultMsg"));
            return "payment/error";
        }
    }

    @GetMapping("/close")
    @ResponseBody
    public String paymentClose() {
        return "<html><body><script>"
                + "try { window.close(); } catch(e) { self.close(); }"
                + "</script></body></html>";
    }

    @GetMapping("/history")
    @ResponseBody
    public ResponseEntity<?> getMyPaymentHistory(@AuthenticationPrincipal SecurityUser user) {
        Long buyerId = user.getId();
        List<PaymentHistoryDto> history = paymentService.getMyPaymentHistory(buyerId);
        return ResponseEntity.ok(Map.of("data", history));
    }

    @GetMapping("/settlement")
    public ResponseEntity<?> getMateSettlementList(
            @AuthenticationPrincipal SecurityUser userDetails) {
        Long userId = userDetails.getId();
        List<SettlementListDto> settlements = paymentService.getSettlementListByUserId(userId);

        return ResponseEntity.ok(Map.of("data", settlements));
    }

    @GetMapping("/settlement/monthly")
    public ResponseEntity<?> getMonthlySettlement(
            @AuthenticationPrincipal SecurityUser userPrincipal, @RequestParam String yearMonth) {

        List<SettlementListDto> result =
                paymentService.getMonthlySettlement(userPrincipal.getId(), yearMonth);
        return ResponseEntity.ok(Map.of("data", result));
    }

    @lombok.Data
    public static class PayPalSuccessRequest {
        private String paypalOrderId;
        private String paypalTid;
        private Long amount;
        private Long buyerId;
        private Long mateId;
        private Integer hours;
        private Integer peopleCount;
    }

    @PostMapping("/paypal-success")
    @ResponseBody
    public ResponseEntity<Map<String, String>> processPayPalSuccess(
            @RequestBody PayPalSuccessRequest request) {
        log.info(
                "PayPal 결제 데이터 백엔드 수신 완료 - 주문 ID: {}, 금액: {}",
                request.getPaypalOrderId(),
                request.getAmount());

        try {
            paymentService.processPayPalPaymentSuccess(
                    request.getPaypalOrderId(),
                    request.getPaypalTid(),
                    request.getAmount(),
                    request.getBuyerId(),
                    request.getMateId(),
                    request.getHours(),
                    request.getPeopleCount());

            Map<String, String> response = new HashMap<>();
            response.put("result", "SUCCESS");
            response.put("message", "PayPal 결제 정보가 성공적으로 반영되었습니다.");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("PayPal 결제 처리 중 백엔드 서버 에러 발생: {}", e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("result", "FAIL");
            errorResponse.put("message", e.getMessage());

            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}
