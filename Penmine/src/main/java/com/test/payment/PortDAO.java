package com.test.payment;

import com.test.novel.NovelVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.List;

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

    public int OkCoin(int userno) {
        int coin = 0;
        String sql = "SELECT COUNT(impuid) FROM payments WHERE userno=?";
        int a = jdbcTemplate.queryForObject(sql,Integer.class,userno);

        if(a>0){
            String sql2 = "SELECT SUM(amount)-SUM(cancelamount) AS coin FROM payments WHERE userno=?";
            return jdbcTemplate.queryForObject(sql2,Integer.class,userno);
        }else{
            return coin;
        }
    }

    public void updateCancel(int userno) {
        String selectSql = "SELECT impuid, cancelamount " +
                "FROM payments " +
                "WHERE userno = ? AND (amount - cancelamount) >= 120 " +
                "ORDER BY lastdate ASC " +
                "FETCH FIRST 1 ROWS ONLY";

        String updateSql = "UPDATE payments SET cancelamount = ? WHERE impuid = ?";

        // 1. 조건에 맞는 레코드 조회
        RowMapper<PaymentVO> rowMapper = (rs, rowNum) -> {
            PaymentVO payment = new PaymentVO();
            payment.setImpuid(rs.getString("impuid"));
            payment.setCancelamount(rs.getInt("cancelamount"));
            return payment;
        };

        PaymentVO payment = jdbcTemplate.query(selectSql, rowMapper, userno)
                .stream()
                .findFirst()
                .orElse(null);

        // 2. cancelamount 업데이트
        if (payment != null) {
            int newCancelAmount = payment.getCancelamount() + 120;
            int rowsUpdated = jdbcTemplate.update(updateSql, newCancelAmount, payment.getImpuid());

            if (rowsUpdated > 0) {
                System.out.println("Successfully updated cancelamount for impuid: " + payment.getImpuid());
            } else {
                System.out.println("Failed to update cancelamount.");
            }
        } else {
            System.out.println("No record found matching the criteria.");
        }
    }

    public int getCoin(int userno) {
        String sql = "SELECT SUM(amount)-SUM(cancelamount) FROM payments WHERE userno = ?";
        Integer result = jdbcTemplate.queryForObject(sql, Integer.class, userno);
        int a = (result != null) ? result : 0;
        if(a==0){
            return 0;
        }else if(a>0){
            return a/120;
        }else{
            return 0;
        }

    }

    public List<PaymentVO> getcoinList(int userno) {
        String sql = "SELECT merchantuid,amount,cancelamount,lastdate FROM payments WHERE userno = ?";
        return jdbcTemplate.query(
                sql,
                new Object[]{userno},
                new BeanPropertyRowMapper<>(PaymentVO.class)
        );
    }
}
