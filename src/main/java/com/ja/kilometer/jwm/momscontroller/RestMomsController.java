package com.ja.kilometer.jwm.momscontroller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.RestController;

@RestController
public class RestMomsController {

    private String result;
    private String reason;
    private Map<String , Object> data = new HashMap<>();

    public void add(String key , Object value){
        data.put(key, value);
    }


}
