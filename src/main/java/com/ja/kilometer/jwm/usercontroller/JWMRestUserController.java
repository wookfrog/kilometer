package com.ja.kilometer.jwm.usercontroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ja.kilometer.jwm.dto.ParentUserDto;
import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.jwm.userservice.JWMUserService;
import com.ja.kilometer.kdy.dto.UserDto;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("api/user")
public class JWMRestUserController {

    @Autowired
    private JWMUserService jwmUserService;


    @RequestMapping("parentConnectionList")
    public RestResponseDto parentConnectionList(HttpSession session ){
        RestResponseDto response = new RestResponseDto();
        response.setResult("success");

         UserDto userInfo = (UserDto)session.getAttribute("userInfo");
         response.add("parentConnectList", jwmUserService.getParentConnectionList(userInfo.getId()));

        return response;
    }

    @RequestMapping("confirmConnection")
    public RestResponseDto acceptConnection(@RequestParam("parent_children_id") int parent_children_id, @RequestParam("yesOrNo") String yesOrNo){
        RestResponseDto response = new RestResponseDto();
        response.setResult("success");
        if(yesOrNo.equals("y"))jwmUserService.connnectionYes(parent_children_id);
        if(yesOrNo.equals("n"))jwmUserService.connnectionNo(parent_children_id);
        

        return response;
    }
    @RequestMapping("findMomchance")
    public RestResponseDto findMomchance(HttpSession session){
        RestResponseDto response = new RestResponseDto();
        response.setResult("success");
        UserDto userInfo = (UserDto)session.getAttribute("userInfo");
        response.add("isReceivedMomchance",  jwmUserService.findReceivedMomchance(userInfo.getId()));
        

        return response;
    }

    @RequestMapping("getParentInfoByParentUserId")
    public RestResponseDto getParentInfoByParentUserId(@RequestParam("parentChildrenId") int parent_children_id){
        RestResponseDto response = new RestResponseDto();
        response.setResult("success");
        response.add("parentInfo",  jwmUserService.getParentInfoByParentUserId(parent_children_id));
        

        return response;
    }





    // @RequestMapping("getMomchanceHistroyList")
    // public RestResponseDto getMomchanceHistroyList(HttpSession session ,@RequestParam("intervalMonth") int intervalMonth , @RequestParam("orderBy") int orderBy){
    //     RestResponseDto responseDto = new RestResponseDto();
    //     responseDto.setResult("success");
    //     UserDto userInfo = (UserDto)session.getAttribute("userInfo");

    //     responseDto.add("momchanceHistory",  momsService.selectMomChanceHistory(parentUserDto.getId() , intervalMonth , orderBy));

    //     return responseDto;
    // }




}
