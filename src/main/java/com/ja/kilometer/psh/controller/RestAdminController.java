package com.ja.kilometer.psh.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ja.kilometer.psh.service.AdminService;
import com.ja.kilometer.jwm.dto.RestResponseDto;

@RestController
public class RestAdminController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/api/cafes")
    public List<Map<String, Object>> getAllCafes() {
        return adminService.getAllCafes();
    }
}
