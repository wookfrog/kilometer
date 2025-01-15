package com.ja.kilometer.kakao.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor  // 역직렬화를 위한 기본 생성자
@JsonIgnoreProperties(ignoreUnknown = true)
public class KakaoTokenResponseDto {
    @JsonProperty("token_type")
    public String token_type;
    @JsonProperty("access_token")
    public String access_token;
    @JsonProperty("id_token")
    public String id_token;
    @JsonProperty("expires_in")
    public Integer expires_in;
    @JsonProperty("refresh_token")
    public String refresh_token;
    @JsonProperty("refresh_token_expires_in")
    public Integer refresh_token_expires_in;
    @JsonProperty("scope")
    public String scope;
}
