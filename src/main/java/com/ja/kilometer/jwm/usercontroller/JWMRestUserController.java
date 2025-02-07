package com.ja.kilometer.jwm.usercontroller;

import java.util.Map;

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

    @RequestMapping("getPreviousDuration")
    public RestResponseDto getPreviousDuration(HttpSession session){
        RestResponseDto response = new RestResponseDto();
        UserDto userInfo = (UserDto)session.getAttribute("userInfo");
        Double preduration = jwmUserService.getPreviousDuration(userInfo.getId());
        if(preduration != null){
            response.setResult("success");
            response.add("previousDuration", preduration );

        }else{
            response.setResult("fail");
        }
        

        return response;
    } 

    @RequestMapping("momchanceAcceptOrReject")
    public RestResponseDto momchanceAcceptOrReject(@RequestParam("acceptOrReject") int acceptOrReject , @RequestParam("momchanceId") int momchanceId){
        RestResponseDto response = new RestResponseDto();
        response.setResult("success");

        if(acceptOrReject == 1)jwmUserService.acceptMomchance(momchanceId);
        if(acceptOrReject == -1)jwmUserService.rejectMomchance(momchanceId);
        


        return response;
    }
    @RequestMapping("findAcceptMomchance")
    public RestResponseDto findAcceptMomchance(HttpSession session){
        UserDto userInfo = (UserDto)session.getAttribute("userInfo");
        RestResponseDto response = new RestResponseDto();
        Map<String,Object> map = jwmUserService.findAcceptMomchance(userInfo.getId());
        if(map != null){
            response.setResult("success");
            response.add("acceptMomchance", map);
        }else{
            response.add("acceptMomchance", null);

        }
        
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
