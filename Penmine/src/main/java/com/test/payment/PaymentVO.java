package com.test.payment;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
public class PaymentVO {
    private String impuid;
    private String merchantuid;
    private int amount;
    private int cancelamount;
    private int userno;
    private Date lastdate;

    public PaymentVO(String impuid, String merchantuid, int amount, int cancelamount, int userno, Date lastdate) {
        this.impuid = impuid;
        this.merchantuid = merchantuid;
        this.amount = amount;
        this.cancelamount = cancelamount;
        this.userno = userno;
        this.lastdate = lastdate;
    }
}
