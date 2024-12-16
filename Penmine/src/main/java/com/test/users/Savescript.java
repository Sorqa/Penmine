package com.test.users;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;
import jakarta.persistence.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "SAVESCRIPT")
public class Savescript {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SCID")
    private Long scid; // Primary Key, 책갈피 ID

    @Column(name = "EP_ID", nullable = false)
    private int epId; // Episode ID

    @Column(name = "NV_ID", nullable = false)
    private int nvId; // Novel ID

    @Column(name = "TEXT", length = 200, nullable = false)
    private String text; // 저장된 텍스트

    @Column(name = "USERNO", nullable = false)
    private int userNo; // 사용자 ID (Foreign Key)

    private LocalDateTime see;  // 메시지 전송 시간

    @PrePersist
    protected void onCreate() {
        this.see = LocalDateTime.now();
    }
}

