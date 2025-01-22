package com.ja.kilometer.kakao.dto;

import java.util.Date;

import lombok.Data;

@Data
public class KakaoResponseDto {
    private String tid;
    private boolean tms_result;
    private Date created_at;
    private String next_redirect_pc_url;
    private String next_redirect_mobile_url;
    private String next_redirect_app_url;
    private String android_app_scheme;
    private String ios_app_scheme;
}
