package com.ja.kilometer.psh.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.psh.service.AdminService;

@RestController
public class RestAdminController {

    @Autowired
    private AdminService adminService;

    public RestResponseDto getCafeInfo() {
        RestResponseDto responseDto = new RestResponseDto();
        

        return responseDto;
    }
}
