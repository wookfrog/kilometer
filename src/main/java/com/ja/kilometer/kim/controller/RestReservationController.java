package com.ja.kilometer.kim.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kim.dto.RoomImageDto;
import com.ja.kilometer.kim.dto.RoomReservationDto;
import com.ja.kilometer.kim.dto.StudyRoomDto;
import com.ja.kilometer.kim.dto.StudyRoomSatisFactionDto;
import com.ja.kilometer.kim.service.ReservationService;
import com.ja.kilometer.psh.dto.StudyCafeAdminDto;
import com.ja.kilometer.psh.dto.StudyCafeDto;
import com.ja.kilometer.util.AppUtil;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("api/studyroom")
public class RestReservationController {

    @Autowired
    private ReservationService reservationService;

    @PostMapping("studyRoomRegisterProcess1")
    public RestResponseDto studyRoomRegisterProcess1(
        StudyRoomDto studyroomDto,
        @RequestParam(value =  "uploadFile", required = false ) MultipartFile roomMainImage,
        @RequestParam(value =  "uploadFiles", required = false) MultipartFile[] roomDetailImages,
        @RequestParam("selectedValues") int []selectedValues,
        HttpSession session
    ) {

        RestResponseDto responseDto = new RestResponseDto();

           
        studyroomDto.setImage_link(AppUtil.saveImage(roomMainImage));


       List<RoomImageDto> roomImageDtoList = new ArrayList<>();

       //파일 처리 구간
       for(MultipartFile uploadFile : roomDetailImages){
           if(uploadFile.isEmpty()){
               continue;
           }
           
           // DB작업용 Dto 생성
           RoomImageDto roomImageDto = new RoomImageDto();
           roomImageDto.setLocation(AppUtil.saveImage(uploadFile));
           roomImageDtoList.add(roomImageDto);
       }
       StudyCafeAdminDto studyCafeAdminDto = (StudyCafeAdminDto) session.getAttribute("studyCafeAdminInfo");

       studyroomDto.setStudy_cafe_id(studyCafeAdminDto.getStudy_cafe_id());

       reservationService.insertStudyroom(studyroomDto, roomImageDtoList, selectedValues);

       return responseDto;

    }

    @RequestMapping("getlist")
    public RestResponseDto getlist(@RequestParam(value = "page", defaultValue = "1") int page, 
    @RequestParam(value = "startDate", required = false)String startDate, 
    @RequestParam(value = "endDate", required = false) String endDate, 
    @RequestParam(value = "roomType", required = false)String roomType, HttpSession session){
        StudyCafeAdminDto studyCafeAdminDto = (StudyCafeAdminDto) session.getAttribute("studyCafeAdminInfo");
        
       // 페이지네이션 계산
        int offset = (page - 1) * 10;

        RestResponseDto restResponseDto = new RestResponseDto();
        restResponseDto.setResult("success");
        restResponseDto.add("list", reservationService.findReservationStudyroomList(startDate, endDate, roomType, studyCafeAdminDto.getStudy_cafe_id(), offset));
        return restResponseDto;
    }

    @RequestMapping("studyRoomData")
    public RestResponseDto studyRoomData(@RequestParam("id")int id){
        RestResponseDto restResponseDto = new RestResponseDto();
        restResponseDto.setResult("success");
        restResponseDto.add("studyRoomDto", reservationService.findByStudyRoomId(id));
        restResponseDto.add("ImageDto", reservationService.findImageByStudyRoomid(id));
        restResponseDto.add("studyCafeDto", reservationService.findImageByStudyRoomid(id));

        return restResponseDto;
    }

    
    @RequestMapping("studyRoomUpdateProcess1")
    public RestResponseDto studyRoomUpdateProcess1(
        StudyRoomDto studyroomDto,
        @RequestParam(value = "uploadFile", required = false) MultipartFile roomMainImage,
        @RequestParam(value = "uploadFiles", required = false) MultipartFile[] roomDetailImages,
        @RequestParam(value = "selectedValues", required = false ) int []selectedValues,
        HttpSession session
    ) {


        RestResponseDto responseDto = new RestResponseDto();

        
        
        if(roomMainImage != null){
            
            studyroomDto.setImage_link(AppUtil.saveImage(roomMainImage));


            
        }
        List<RoomImageDto> roomImageDtoList = new ArrayList<>();
        
        if(roomDetailImages != null){
            
            for(MultipartFile uploadFile : roomDetailImages){
                if(uploadFile.isEmpty()){
                    continue;
                }
                
                
                // DB작업용 Dto 생성
                RoomImageDto roomImageDto = new RoomImageDto();
                roomImageDto.setLocation(AppUtil.saveImage(uploadFile));
                roomImageDtoList.add(roomImageDto);
            }
        }


       //파일 처리 구간

       StudyCafeAdminDto studyCafeAdminDto = (StudyCafeAdminDto) session.getAttribute("studyCafeAdminInfo");
        int cafeId = studyCafeAdminDto.getStudy_cafe_id();
        studyroomDto.setStudy_cafe_id(cafeId);
       
       reservationService.updateStudyroom(studyroomDto, roomImageDtoList, selectedValues);


       return responseDto;

    }

    @RequestMapping("studyRoomDeleteProcess")
    public RestResponseDto studyRoomDeleteProcess(@RequestParam("id")int id , HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();
        reservationService.deleteStudyRoom(id);
        responseDto.setResult("success");
        return responseDto;
    }

    @RequestMapping("studyRoomDelete")
    public RestResponseDto studyRoomDelete(@RequestParam("studyRoomId") int studyRoomId , @RequestParam("studyCafeId") int studyCafeId, HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();
        reservationService.deleteByStudyRoom(studyRoomId, studyCafeId);
        responseDto.setResult("success");
        return responseDto;
    }

    @RequestMapping("alreadyReservation")
    public RestResponseDto alreadyReservation(RoomReservationDto roomReservationDto){
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.add("reservedTimes", reservationService.getReservedTimes(roomReservationDto));
        responseDto.setResult("success");
        
        // reservationService.getReservedTimes(roomReservationDto);
        return responseDto;
        //@RequestBody를 사용하면, RoomReservationDto 객체를 JSON 형식으로 받을 수 있습니다.
    }

    @RequestMapping("reservationCount")
    public RestResponseDto reservationCount(
    @RequestParam("startDate") String startDate ,
    @RequestParam("endDate") String endDate,
    @RequestParam("studyroomId")int studyroomId){

        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");

        List<Map<String,Object>> result = reservationService.countTime(startDate, studyroomId, endDate);
        responseDto.add("result", result);
        
        return responseDto;
    }


    @RequestMapping("studyRoomAllHistory")
    public RestResponseDto studyRoomAllHistory(@RequestParam(name = "id", required = false) String id, HttpSession session) {
    UserDto userDto = (UserDto) session.getAttribute("userInfo");

    RestResponseDto responseDto = new RestResponseDto();
    Map<String, Object> historyData = reservationService.studyRoomAllHistory(userDto, id);
    responseDto.add("studyRoomAllHistory", historyData);
    responseDto.setResult("success");
    return responseDto;
}

    @RequestMapping("deleteReservation")
    public RestResponseDto deleteReservation(@RequestParam(name = "id", required = false) int id, HttpSession session) {
        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        RestResponseDto responseDto = new RestResponseDto();
        reservationService.deleteReservation(id);
        responseDto.setResult("success");
        return responseDto;
    
    }

    @RequestMapping("studyCafeDto")
    public RestResponseDto studyCafeDto(@RequestParam(name = "id", required = false)int id) {
        RestResponseDto responseDto = new RestResponseDto();
        StudyCafeDto studyCafeDto = reservationService.studyCafeDto(id);
        responseDto.add("studyCafeDto", studyCafeDto);
        responseDto.setResult("success");
        return responseDto;
    }

    @RequestMapping("reservationCountThreeOut")
    public RestResponseDto reservationCountThreeOut(HttpSession session) {
        UserDto userDto = (UserDto) session.getAttribute("userInfo");

        RestResponseDto responseDto = new RestResponseDto();
        reservationService.reservationCount(userDto.getId());
        responseDto.add("reservationCount", reservationService.reservationCount(userDto.getId()));
        responseDto.setResult("success");
        return responseDto;
   
    }

    @RequestMapping("satisfaction")
    public RestResponseDto satisfaction(HttpSession session, @RequestBody StudyRoomSatisFactionDto studyRoomSatisFactionDto) {
        UserDto userDto = (UserDto) session.getAttribute("userInfo");

        RestResponseDto responseDto = new RestResponseDto();
        reservationService.insertsatisfaction(studyRoomSatisFactionDto);
        responseDto.setResult("success");
        return responseDto;
    }

    @RequestMapping("hoogieInfoList")
    public RestResponseDto hoogieInfoList(HttpSession session,
    @RequestParam(value = "startDate", required = false)String startDate, 
    @RequestParam(value = "endDate", required = false) String endDate, 
    @RequestParam(value = "grade", required = false)String grade) {

        System.out.println("startDate >> " + startDate);
        System.out.println("endDate >> " + endDate);
        System.out.println("grade >> " + startDate);
        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.add("hoogieInfoList" , reservationService.hoogieInfoList(startDate, endDate, grade));
        responseDto.setResult("success");
        return responseDto;
    }



    


    
}
