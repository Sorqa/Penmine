package com.test.payment;

import com.test.novel.NovelVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;

@Repository
public class PortDAO {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public int insertPay(String impUid, String merchantUid, Integer amount, int userno) {
        String sql = "INSERT INTO payments (impuid,merchantuid,amount,userno) VALUES (?,?,?,?)";
        return jdbcTemplate.update(sql, impUid, merchantUid, amount, userno);
    }

    public PaymentVO getByMerchentUid(String merchantUid) {
        String sql = "SELECT * FROM payments WHERE merchantuid=?";
        return jdbcTemplate.queryForObject(sql, (rs, i) ->
                        new PaymentVO(
                                rs.getString("impuid"),
                                rs.getString("merchantuid"),
                                rs.getInt("amount"),          // 예시
                                rs.getInt("cancelamount"),    // 예시
                                rs.getInt("userno"),          // 예시
                                rs.getDate("lastdate")    // 예시
                        )
                , merchantUid);
    }

    public int updateRefund(String impuid, int amount) {
        String sql = "UPDATE payments SET cancelamount=?  WHERE impuid=?";
        return jdbcTemplate.update(sql, amount, impuid);
    }
}
