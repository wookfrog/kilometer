package com.ja.kilometer.jwm.dto;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

import lombok.Data;

@Data
public class RestResponseDto {

    private String result;
    private String reason;
    private String message;
    private Map<String , Object> data = new HashMap<>();

    public void add(String key , Object value){
        data.put(key, value);
    }

}
