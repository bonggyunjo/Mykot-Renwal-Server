package com.mrpd.server.domain.notification.service;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import lombok.extern.slf4j.Slf4j;
import net.nurigo.sdk.NurigoApp;
import net.nurigo.sdk.message.model.KakaoOption;
import net.nurigo.sdk.message.model.Message;
import net.nurigo.sdk.message.request.SingleMessageSendingRequest;
import net.nurigo.sdk.message.response.SingleMessageSentResponse;
import net.nurigo.sdk.message.service.DefaultMessageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AlimtalkService {

    @Value("${solapi.api.key:dummy_key}")
    private String apiKey;

    @Value("${solapi.api.secret:dummy_secret}")
    private String apiSecret;

    @Value("${solapi.sender.number:01000000000}")
    private String senderNumber;

    @Value("${solapi.kakao.pfid:dummy_pfid}")
    private String pfId;

    @Value("${solapi.kakao.templateId:dummy_templateId}")
    private String templateId;

    private DefaultMessageService messageService;

    @PostConstruct
    public void init() {
        try {
            // Using dummy url for initialization if properties are not set to prevent startup crash
            if (!"dummy_key".equals(apiKey)) {
                this.messageService =
                        NurigoApp.INSTANCE.initialize(apiKey, apiSecret, "https://api.solapi.com");
            }
        } catch (Exception e) {
            log.error("Failed to initialize Solapi message service", e);
        }
    }

    public boolean sendInquiryAlimtalk(
            String toPhoneNumber, String senderName, String messageContent) {
        if (this.messageService == null) {
            log.warn(
                    "Solapi Message Service is not initialized. Skipping Alimtalk sending to {}",
                    toPhoneNumber);
            return false;
        }

        if (toPhoneNumber == null || toPhoneNumber.isBlank()) {
            log.warn("Phone number is missing. Cannot send Alimtalk.");
            return false;
        }

        try {
            Message message = new Message();
            // Remove hyphens from phone number
            String to = toPhoneNumber.replaceAll("-", "");
            message.setFrom(senderNumber);
            message.setTo(to);

            KakaoOption kakaoOption = new KakaoOption();
            kakaoOption.setPfId(pfId);
            kakaoOption.setTemplateId(templateId);

            // Variables for the template
            HashMap<String, String> variables = new HashMap<>();
            variables.put("#{상대방명}", senderName);

            String truncatedMessage = messageContent;
            if (truncatedMessage != null && truncatedMessage.length() > 20) {
                truncatedMessage = truncatedMessage.substring(0, 20) + "...";
            }
            variables.put("#{대화내용}", truncatedMessage != null ? truncatedMessage : "");

            String currentTime =
                    java.time.LocalDateTime.now()
                            .format(
                                    java.time.format.DateTimeFormatter.ofPattern(
                                            "yyyy-MM-dd HH:mm"));
            variables.put("#{메시지수신일시}", currentTime);

            kakaoOption.setVariables(variables);

            message.setKakaoOptions(kakaoOption);

            SingleMessageSentResponse response =
                    this.messageService.sendOne(new SingleMessageSendingRequest(message));
            log.info("Alimtalk sent successfully. MessageId: {}", response.getMessageId());
            return true;
        } catch (Exception e) {
            log.error("Failed to send Alimtalk to {}", toPhoneNumber, e);
            return false;
        }
    }
}
