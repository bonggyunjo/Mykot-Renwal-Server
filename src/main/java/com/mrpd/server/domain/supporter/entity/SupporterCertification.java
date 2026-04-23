package com.mrpd.server.domain.supporter.entity;

import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class SupporterCertification {
    private String type;
    private String name;
    private String score;
    private String date;
    private String issuer;
    private String certNo;
}
