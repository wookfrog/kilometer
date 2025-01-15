package com.ja.kilometer.kim.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kim.dto.RoomReservationDto;
import com.ja.kilometer.kim.service.ReservationService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("api/studyroom")
public class RestReservationController {

    @Autowired
    private ReservationService reservationService;

    @RequestMapping("getCommentList")
    public RestResponseDto getTotalCartCount(@RequestParam("startDate")String startDate, @RequestParam("endDate") String endDate, @RequestParam("roomType")String roomType){
        RestResponseDto restResponseDto = new RestResponseDto();
        restResponseDto.setResult("success");
        restResponseDto.add("list", reservationService.findReservationStudyroomList(startDate, endDate, roomType));
        System.out.println(reservationService.findReservationStudyroomList(startDate, endDate, roomType));
        return restResponseDto;
    }
}
