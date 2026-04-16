package com.mrpd.server.domain.payment.controller;

import com.mrpd.server.domain.payment.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/request")
    public String checkout(Model model) throws Exception {
        Map<String, String> params = paymentService.getPaymentRequestParams();

        model.addAllAttributes(params);
        model.addAttribute("buyername", "현정");
        model.addAttribute("buyertel", "01040183599");
        model.addAttribute("buyeremail", "jane9701@naver.com");

        return "payment/checkout";
    }

    @PostMapping("/return")
    @ResponseBody
    public String paymentReturn(HttpServletRequest request) throws Exception {
        String mid = request.getParameter("mid");
        String orderNumber = request.getParameter("oid");
        String authToken = request.getParameter("authToken");
        String resultCode = request.getParameter("resultCode");

        log.info("결제 인증 응답 수신 | 가맹점ID: {} | 주문번호: {} | 결과코드: {}",
                mid, orderNumber, resultCode);

        if ("0000".equals(resultCode)) {
            Map<String, String> authParams = new HashMap<>();
            authParams.put("authToken", authToken);
            authParams.put("authUrl", request.getParameter("authUrl"));
            authParams.put("mid", mid);

            String finalResultJson = paymentService.requestFinalApproval(authParams);

            log.info("최종 승인 결과 JSON: {}", finalResultJson);
            return finalResultJson;

        } else {
            log.warn("결제 인증 실패 | 사유: {}", request.getParameter("resultMsg"));
            return "결제 실패: " + request.getParameter("resultMsg");
        }
    }
}