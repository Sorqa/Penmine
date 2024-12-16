package com.test.novel;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "PUCHASED")
public class Puchased {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PUID")
    private Long puid; // Primary Key, 구매 ID

    @Column(name = "EP_ID", nullable = false)
    private int epId; // Episode ID

    @Column(name = "USERNO", nullable = false)
    private int userNo; // 사용자 ID (Foreign Key)

    private LocalDateTime puchases;  // 메시지 전송 시간

    @PrePersist
    protected void onCreate() {
        this.puchases = LocalDateTime.now();
    }
}
