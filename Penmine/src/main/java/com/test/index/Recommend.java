package com.test.index;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "RECOMMEND")
public class Recommend {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "REID")
    private Long reid; // Primary Key, 책갈피 ID

    @Column(name = "USERNO", nullable = false)
    private int userNo;

    @Column(name = "NV_ID", nullable = false)
    private int nvId;

}
