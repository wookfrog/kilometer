package com.ja.kilometer.lhr.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.ja.kilometer.lhr.service.StaffService;

@Controller
public class StaffController {

    @Autowired
    private StaffService staffService;

    

}
