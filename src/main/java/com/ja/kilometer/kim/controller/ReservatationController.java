package com.ja.kilometer.kim.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ja.kilometer.kim.dto.StudyRoomDto;
import com.ja.kilometer.kim.service.ReservationService;
import com.ja.kilometer.psh.dto.StudyCafeAdminDto;

import jakarta.servlet.http.HttpSession;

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
    public String roomPage(Model model, HttpSession session) {

        StudyCafeAdminDto studyCafeAdminDto = (StudyCafeAdminDto) session.getAttribute("studyCafeAdminInfo");
        int cafeId = studyCafeAdminDto.getStudy_cafe_id();

        model.addAttribute("roomList", reservationService.studyRoomList(cafeId));
        // model.addAttribute("amenitiesList", reservationService.findAmenitiesAll());
        

        return "psh/roomPage";
    }

    
}
