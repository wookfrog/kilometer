package com.ja.kilometer.hmy.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("gift")
public class GiftController {

    @RequestMapping("giftListPage")
    public String giftListPage() {

        return "hmy/giftListPage";
    }
}
