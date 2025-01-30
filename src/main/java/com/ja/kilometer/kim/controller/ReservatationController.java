package com.ja.kilometer.kim.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kim.dto.RoomReservationDto;
import com.ja.kilometer.kim.dto.RoomReservationTimeDto;
import com.ja.kilometer.kim.service.ReservationService;
import com.ja.kilometer.psh.dto.StudyCafeAdminDto;
import com.ja.kilometer.psh.service.AdminService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("studyroom")
public class ReservatationController {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private AdminService adminService;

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

    @RequestMapping("studyRoomTest")
    public String studyRoomTest(@RequestParam("id")int id, Model model, HttpSession session, RoomReservationDto roomReservationDto){
        
        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        
        Map<String, Object> cafeInfo = adminService.getCafeAndAdminInfo(id);

        // model.addAttribute("roomReservationTimeDto", reservationService.alreadyReservation(roomReservationTimeDto));


        model.addAttribute("roomList", reservationService.studyRoomUserList(id));
        model.addAttribute("cafeInfo", cafeInfo);

        return "kim/studyRoomTest";
        
    }

    @RequestMapping("registerRoomProcess")
    public String registerRoomProcess(RoomReservationDto roomReservationDto, HttpSession session,@RequestParam("selectedTime") String selecteTime){

        UserDto userDto = (UserDto) session.getAttribute("userInfo");

        roomReservationDto.setUser_id(userDto.getId());
        
        String [] result = selecteTime.split(",");
        
        reservationService.insertRoomReservationDto(roomReservationDto, result);

        return "redirect:/studyroom/reservationComplete";
    }

    @RequestMapping("reservationComplete")
    public String reservationComplete(){


        return "kim/reservationComplete";
    }

    @RequestMapping("studyRoomHistory")
    public String studyRoomHistory(){


        return "kim/studyRoomHistory";
    }

    

    
}
