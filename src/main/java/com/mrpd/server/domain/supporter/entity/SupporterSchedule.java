package com.mrpd.server.domain.supporter.entity;

import jakarta.persistence.*;
import java.time.LocalTime;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "supporter_schedules")
public class SupporterSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supporter_id")
    private Supporter supporter;

    @Column(name = "day_of_week")
    private String day;

    private LocalTime startTime;
    private LocalTime endTime;

    @Column(name = "sessions")
    private String sessions;
}
