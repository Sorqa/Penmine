package com.test.novel;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
public class ViewHistoryVO {
    private int userno;
    private int nv_id;
    private int ep_id;
    private int age;
    private int gender;
    private Date rDate;
}
