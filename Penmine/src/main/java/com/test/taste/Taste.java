package com.test.taste;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Taste {
    private int nvId;
    private String nvTitle;
    private String nvDesc;
    private String epContents;
    private String nvCtgName;
    private List<String> nvtagName;
}
