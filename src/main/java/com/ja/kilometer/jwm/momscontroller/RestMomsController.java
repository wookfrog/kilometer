package com.ja.kilometer.jwm.momscontroller;

import java.sql.Time;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ja.kilometer.jwm.dto.ParentChildrenDto;
import com.ja.kilometer.jwm.dto.ParentUserDto;
import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.jwm.momsservice.MomsService;
import com.ja.kilometer.kdy.dto.UserDto;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("api/moms")
public class RestMomsController {

    @Autowired
    private MomsService momsService;

    @RequestMapping("confirmnickname")
    public RestResponseDto confirmnickname(@RequestParam("nickname") String nickname){
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");
        responseDto.add("isnickname",  momsService.confirmnickname(nickname));

        return responseDto;
    }

    @RequestMapping("confirmchildUser")
    public RestResponseDto confirmchildUser(HttpSession session,@RequestParam("phone") String phone){
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");
        ParentUserDto parentUserDto = (ParentUserDto)session.getAttribute("parentUser");
        Integer user_id= momsService.findUserByPhoneNum(phone);
        if (user_id == null) {
            responseDto.setReason("가입 하지 않은 회원입니다.");
            return responseDto;
        }

        List<ParentChildrenDto> pcList = momsService.parentChildrenList(parentUserDto.getId()) ;
        for(ParentChildrenDto pc : pcList){
            if(pc.getUser_id()== user_id){
                responseDto.setReason("이미 연동이 되었거나 연동신청이 된 회원입니다.");
                return responseDto;
            }
        }
        ParentChildrenDto pc = new ParentChildrenDto();
        pc.setParent_id(parentUserDto.getId());
        pc.setUser_id(user_id);
        momsService.applicationParentChild(pc);


        responseDto.setReason("자녀 추가 요청 완료");

        return responseDto;
    }

    @RequestMapping("childInfo")
    public RestResponseDto childInfo(HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        int parent_id = parentUserDto.getId();
        responseDto.add("parentChildrenListInfo",momsService.parentChildrenInfoList(parent_id));


        return responseDto;
    }

    @RequestMapping("deletechild")
    public RestResponseDto deletechild(HttpSession session, ParentChildrenDto parentChildrenDto){
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        parentChildrenDto.setParent_id(parentUserDto.getId()); 

        momsService.deleteChild(parentChildrenDto);

        return responseDto;
    }

    @RequestMapping("resendMomchance")
    public RestResponseDto resendMomchance( @RequestParam("id") int id){
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");

        momsService.updateMomChanceReadStateN(id);
        return responseDto;
    }

    @RequestMapping("weekAttendanceLog")
    public RestResponseDto weekAttendanceLog(HttpSession session , @RequestParam("weeknum") String param){
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        

        responseDto.add("weekAttendanceLog", momsService.AttendanceLog(parentUserDto.getId(), param));



        return responseDto;
    }

    @RequestMapping("monthAttendanceLog")
    public RestResponseDto monthAttendanceLog(HttpSession session, @RequestParam("year") String year , @RequestParam("month") String month){
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        responseDto.add("monthAttendanceLog", momsService.monthAttendanceLog(parentUserDto.getId(), year, month));
        
        
        


        return responseDto;
    }

    @RequestMapping("yearAttendanceLog")
    public RestResponseDto yearAttendanceLog(HttpSession session, @RequestParam("year") String year){
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        responseDto.add("yearAttendanceLog", momsService.yearAttendanceLog(parentUserDto.getId(), year));
        
        return responseDto;
    }

    
    @RequestMapping("getMomchanceHistroyList")
    public RestResponseDto getMomchanceHistroyList(HttpSession session ,@RequestParam("intervalMonth") int intervalMonth , @RequestParam("orderBy") int orderBy){
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");

        responseDto.add("momchanceHistory",  momsService.selectMomChanceHistory(parentUserDto.getId() , intervalMonth , orderBy));

        return responseDto;
    }

    @RequestMapping("isCheckIn")
    public RestResponseDto isCheckIn(@RequestParam("user_id")int user_id){
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");

        responseDto.add("isCheckIn",  momsService.isCheckInByUserId(user_id));

        return responseDto;
    }

    @RequestMapping("firstChildUpdate")
    public RestResponseDto firstChildUpdate(HttpSession session,@RequestParam("user_id") int user_id){
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        momsService.changeFirstChild(parentUserDto.getId(), user_id);

        return responseDto;
    }





}
