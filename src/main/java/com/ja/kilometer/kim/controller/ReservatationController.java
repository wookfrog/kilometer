package com.ja.kilometer.kim.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ja.kilometer.kim.service.ReservationService;

@Controller
@RequestMapping("studyroom")
public class ReservatationController {

    @Autowired
    private ReservationService reservationService;

    @RequestMapping("selectPage")
    public String selectPage(){
        return "kim/roomSelectPage";
    }

    @RequestMapping("listPage")
    public String roomListPage(){
        return "kim/listPage";
    }

    @RequestMapping("studyRoomRegisterPage")
    public String studyRoomRegisterPage(){
        return "kim/studyRoomRegister";
    }

    @RequestMapping("roomPage")
    public String roomPage(Model model) {

        model.addAttribute("roomList", reservationService.studyRoomList());
        System.out.println("테스트");
        System.out.println(reservationService.studyRoomList());
    

        return "psh/roomPage";
    }

    
}
