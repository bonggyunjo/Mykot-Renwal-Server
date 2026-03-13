package com.mrpd.server.domain.tour.dto.response;

import com.mrpd.server.domain.tour.entity.TourInfoOffice;
import com.mrpd.server.global.annotation.Translate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Translate
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TourInfoOfficeResponse {

    private String uioSeq;
    private String name;
    private String address;
    private String tel;
    private String opTime;
    private Double lat;
    private Double lng;
    private String foreignLang;
    private String introduction;

    public static TourInfoOfficeResponse from(TourInfoOffice office) {
        return TourInfoOfficeResponse.builder()
                .uioSeq(office.getUioSeq())
                .name(office.getName())
                .address(office.getAddress())
                .tel(office.getTel())
                .opTime(office.getOpTime())
                .lat(office.getLat() != null ? Double.parseDouble(office.getLat()) : null)
                .lng(office.getLng() != null ? Double.parseDouble(office.getLng()) : null)
                .foreignLang(office.getForeignLang())
                .introduction(office.getIntroduction())
                .build();
    }
}
