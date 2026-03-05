package com.mrpd.server.domain.friends.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "friends_menu")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartnerMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "friends_id")
    private BenefitPartner benefitPartner;

    private String menuName;
    private Long price;
    private String menuDescription;
    private String menuPhoto;

    @Column(name = "is_halal")
    private boolean isHalal;

    @Column(name = "is_vegan")
    private boolean isVegan;

    private int spicyLevel;

    @Column(nullable = false)
    private boolean isMain;

    public void updateIsMain(boolean isMain) {
        this.isMain = isMain;
    }

    @Column(nullable = false)
    private boolean mainService = false;

    @Column(name = "search_name")
    private String searchMenuName;

    public void updateSearchName() {
        if (this.menuName != null) {
            this.searchMenuName = this.menuName.replaceAll("\\s+", "").toLowerCase();
        }
    }
}
