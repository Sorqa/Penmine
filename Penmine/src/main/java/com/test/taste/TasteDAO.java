package com.test.taste;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Repository
public class TasteDAO {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Taste> getAllNovelsOneEPTag(){
        String sql = "SELECT nv.nv_id, nv.nv_title, nv.nv_desc, ev.ep_contents, cg.nvctg_name FROM novels nv\n" +
                "LEFT JOIN episode ev ON nv.nv_id = ev.nv_id\n" +
                "JOIN  nvctg_list li ON nv.nv_id = li.nv_id\n" +
                "JOIN nvctg cg ON li.nvctg_id = cg.nvctg_id\n" +
                "JOIN (\n" +
                "        SELECT nv_id, MIN(ep_date) AS first_ep_date\n" +
                "        FROM episode\n" +
                "        GROUP BY nv_id\n" +
                "    ) first_ep ON ev.nv_id = first_ep.nv_id AND ev.ep_date = first_ep.first_ep_date\n" +
                "WHERE nv.is_secret = 0 AND nv.is_adult = 0\n" +
                "GROUP BY nv.nv_id, nv.nv_title, nv.nv_desc, ev.ep_contents, cg.nvctg_name\n" +
                "ORDER BY nv.nv_id";
        List<Taste> results = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Taste Taste = new Taste();
            Taste.setNvId(rs.getInt("nv_id"));
            Taste.setNvTitle(rs.getString("nv_title"));
            Taste.setNvDesc(rs.getString("nv_desc"));
            Taste.setEpContents(rs.getString("ep_contents"));
            Taste.setNvCtgName(rs.getString("nvctg_name"));
            return Taste;
        });

        String sql2 = "SELECT nl.nv_id,nt.nvtag_name FROM nvtag nt LEFT JOIN nvtag_list nl ON nl.nvtag_id = nt.nvtag_id ORDER BY nl.nv_id";
        List<Map<Integer, String>> tagMappings = jdbcTemplate.query(sql2, (rs, rowNum) -> {
            Map<Integer, String> map = new HashMap<>();
            map.put(rs.getInt("nv_id"), rs.getString("nvtag_name"));
            return map;
        });

        // `nv_id` 기준으로 태그 정보를 매핑
        Map<Integer, List<String>> tagMap = new HashMap<>();
        for (Map<Integer, String> tagMapping : tagMappings) {
            for (Map.Entry<Integer, String> entry : tagMapping.entrySet()) {
                int nvId = entry.getKey();
                String nvtagName = entry.getValue();
                tagMap.computeIfAbsent(nvId, k -> new ArrayList<>()).add(nvtagName);
            }
        }

        // 결과와 태그 매핑
        for (Taste taste : results) {
            if (tagMap.containsKey(taste.getNvId())) {
                taste.setNvtagName(tagMap.get(taste.getNvId()));
            }
        }

        return results;
    }

}
