package com.ja.kilometer.kim.controller;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Locale;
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
    public String roomListPage(HttpSession session){
        
        return "kim/listPage";
    }

    @RequestMapping("studyRoomRegisterPage")
    public String studyRoomRegisterPage(){
        return "kim/studyRoomRegister";
    }

    @RequestMapping("roomPage")
    public String roomPage(Model model, HttpSession session) {


        StudyCafeAdminDto studyCafeAdminDto = (StudyCafeAdminDto) session.getAttribute("studyCafeAdminInfo");

        if(studyCafeAdminDto == null){
            return "redirect:/cafe/loginPage";
        }

        int cafeId = studyCafeAdminDto.getStudy_cafe_id();

        model.addAttribute("roomList", reservationService.studyRoomList(cafeId));
        // model.addAttribute("amenitiesList", reservationService.findAmenitiesAll());
        

        return "psh/roomPage";
    }

    @RequestMapping("studyRoomTest")
    public String studyRoomTest(@RequestParam("id")int id, Model model, HttpSession session, RoomReservationDto roomReservationDto){
        
        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        if(userDto == null){
            return "/home/login";
        }
        
        Map<String, Object> cafeInfo = adminService.getCafeAndAdminInfo(id);

        // model.addAttribute("roomReservationTimeDto", reservationService.alreadyReservation(roomReservationTimeDto));


        model.addAttribute("roomList", reservationService.studyRoomUserList(id));
        model.addAttribute("cafeInfo", cafeInfo);

        return "kim/studyRoomTest";
        
    }

    @RequestMapping("registerRoomProcess")
    public String registerRoomProcess(RoomReservationDto roomReservationDto, HttpSession session,@RequestParam("selectedTime") String selecteTime){

        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        if(userDto == null){
            return "redirect:/home/login";
        }

        roomReservationDto.setUser_id(userDto.getId());
        
        String [] result = selecteTime.split(",");
        
        int reservationId =  reservationService.insertRoomReservationDto(roomReservationDto, result);

        return "redirect:/studyroom/reservationComplete?id=" + reservationId;
    }

    @RequestMapping("reservationComplete")
    public String reservationComplete(Model model , @RequestParam("id")int reservationId, @RequestParam(value = "cafeid", required = false, defaultValue = "0")int cafeid , HttpSession session){
    Map<String, Object> reservationInfo = reservationService.reservationInfo(reservationId);

    UserDto userDto = (UserDto) session.getAttribute("userInfo");
        if(userDto == null){
            return "redirect:/home/login";
        }
    
            Date date = ((RoomReservationDto) reservationInfo.get("roomReservationDto")).getDate();
            LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd (EEEE)", Locale.KOREAN);
            String formattedDate = localDate.format(formatter);

            model.addAttribute("formattedDate", formattedDate);
            model.addAttribute("reservationInfo", reservationInfo);
            model.addAttribute("cafeid", cafeid);  // 추가
        
        return "kim/reservationComplete";
    }

    @RequestMapping("studyRoomHistory")
    public String studyRoomHistory(HttpSession session, Model model,@RequestParam(name = "date", required = false) String date, @RequestParam(name = "id", required = false)int id){

        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        if(userDto == null){
            return "redirect:/home/login";
        }

        List<Map<String,Object>> hoogieInfo = reservationService.hoogieInfo(userDto.getId());

        // Map<String, Object> reservationInfo = reservationService.reservationInfo(id);

        model.addAttribute("roomHistory", reservationService.studyRoomHistory(userDto,date,id));
        model.addAttribute("hoogieInfo", hoogieInfo);
        // model.addAttribute("reservationInfo", reservationInfo);

        return "kim/studyRoomHistory";
    }

    @RequestMapping("satisListPage")
    public String satisListPage(){


        return "kim/satisListPage";
    }

    @RequestMapping("noticePage")
    public String noticePage(){


        return "kim/noticePage";
    }

    @RequestMapping("noticeDetailPage")
    public String noticeDetailPage(){


        return "kim/noticeDetailPage";
    }

    @RequestMapping("milizNews")
    public String milizNews(){


        return "kim/milizNews";
    }

    @RequestMapping("registerPage")
    public String registerPage(){


        return "kim/registerPage";
    }



    

    
}
