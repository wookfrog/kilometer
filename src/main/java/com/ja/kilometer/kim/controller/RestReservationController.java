package com.ja.kilometer.kim.controller;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.kim.dto.RoomImageDto;
import com.ja.kilometer.kim.dto.StudyRoomDto;
import com.ja.kilometer.kim.service.ReservationService;
import com.ja.kilometer.psh.dto.StudyCafeAdminDto;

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

         System.out.println("부가시설 정보" + selectedValues[0]);
        RestResponseDto responseDto = new RestResponseDto();

        String rootPath = "C:/kilometerImage/";

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd/");
           String todayPath = sdf.format(new Date());
           
           File todayFolderForCreate = new File(rootPath + todayPath);
           
           //이 파일이 존재하지않으면 폴더를 다 만들어라 라는 코드
           if(!todayFolderForCreate.exists()){
               boolean dirsCreated = todayFolderForCreate.mkdirs();
               
               if(dirsCreated){
                   System.out.println("폴더가 생성되었습니다.");
               }else{
                   System.out.println("폴더 생성 실패");
               }
           }
           String originalFileName = roomMainImage.getOriginalFilename();
           
           String uuid = UUID.randomUUID().toString(); // 객체를 문자열로 표현하는 메서드
           long currentTime = System.currentTimeMillis();
           
           String fileName = uuid + "_" + currentTime;
           
           //확장자명 추출
           String ext = originalFileName.substring(originalFileName.lastIndexOf("."));
           fileName += ext;
           
           try{
               //업로드된 파일을 지정된 경로(rootPath + todayPath + fileName)에 저장
               roomMainImage.transferTo(new File(rootPath + todayPath + fileName));
           }catch(Exception e){
               e.printStackTrace();
           }
           
           
           studyroomDto.setImage_link(todayPath + fileName);


       List<RoomImageDto> roomImageDtoList = new ArrayList<>();

       //파일 처리 구간
       for(MultipartFile uploadFile : roomDetailImages){
           if(uploadFile.isEmpty()){
               continue;
           }
           
           //파일명 충돌 회피 - 랜덤 + 시간 조합
           originalFileName = uploadFile.getOriginalFilename();
           
           uuid = UUID.randomUUID().toString(); // 객체를 문자열로 표현하는 메서드
           currentTime = System.currentTimeMillis();
           
           fileName = uuid + "_" + currentTime;
           
           //확장자명 추출
           ext = originalFileName.substring(originalFileName.lastIndexOf("."));
           fileName += ext;
           
           try{
               //업로드된 파일을 지정된 경로(rootPath + todayPath + fileName)에 저장
               uploadFile.transferTo(new File(rootPath + todayPath + fileName));
           }catch(Exception e){
               e.printStackTrace();
           }
           
           // DB작업용 Dto 생성
           RoomImageDto roomImageDto = new RoomImageDto();
           roomImageDto.setOriginal_filename(originalFileName);
           roomImageDto.setLocation(todayPath + fileName);
           roomImageDtoList.add(roomImageDto);
       }
       StudyCafeAdminDto studyCafeAdminDto = (StudyCafeAdminDto) session.getAttribute("studyCafeAdminInfo");

       studyroomDto.setStudy_cafe_id(studyCafeAdminDto.getStudy_cafe_id());

       reservationService.insertStudyroom(studyroomDto, roomImageDtoList, selectedValues);

       return responseDto;

    }

    @RequestMapping("getlist")
    public RestResponseDto getlist(@RequestParam(value = "startDate", required = false)String startDate, @RequestParam(value = "endDate", required = false) String endDate, @RequestParam(value = "roomType", required = false)String roomType, HttpSession session){
        StudyCafeAdminDto studyCafeAdminDto = (StudyCafeAdminDto) session.getAttribute("studyCafeAdminInfo");
        
        RestResponseDto restResponseDto = new RestResponseDto();
        restResponseDto.setResult("success");
        restResponseDto.add("list", reservationService.findReservationStudyroomList(startDate, endDate, roomType, studyCafeAdminDto.getStudy_cafe_id()));
        System.out.println(reservationService.findReservationStudyroomList(startDate, endDate, roomType, studyCafeAdminDto.getStudy_cafe_id()));
        return restResponseDto;
    }

    @RequestMapping("studyRoomData")
    public RestResponseDto studyRoomData(@RequestParam("id")int id){
        RestResponseDto restResponseDto = new RestResponseDto();
        restResponseDto.setResult("success");
        restResponseDto.add("studyRoomDto", reservationService.findByStudyRoomId(id));
        System.out.println(">>>>>>>" +  reservationService.findByStudyRoomId(id));
        restResponseDto.add("ImageDto", reservationService.findImageByStudyRoomid(id));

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

        String rootPath = "C:/kilometerImage/";

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd/");
        String todayPath = sdf.format(new Date());
           
        File todayFolderForCreate = new File(rootPath + todayPath);
           
        //이 파일이 존재하지않으면 폴더를 다 만들어라 라는 코드
        if(!todayFolderForCreate.exists()){
            boolean dirsCreated = todayFolderForCreate.mkdirs();
            
            if(dirsCreated){
                System.out.println("폴더가 생성되었습니다.");
            }else{
                System.out.println("폴더 생성 실패");
            }
        }
        String originalFileName = roomMainImage.getOriginalFilename();
        
        String uuid = UUID.randomUUID().toString(); // 객체를 문자열로 표현하는 메서드
        long currentTime = System.currentTimeMillis();
        
        String fileName = uuid + "_" + currentTime;
        
        //확장자명 추출
        String ext = originalFileName.substring(originalFileName.lastIndexOf("."));
        fileName += ext;
        
        try{
            //업로드된 파일을 지정된 경로(rootPath + todayPath + fileName)에 저장
            roomMainImage.transferTo(new File(rootPath + todayPath + fileName));
        }catch(Exception e){
            e.printStackTrace();
        }
        
        // DB작업용 Dto 생성
        
        // productDto2.setOriginal_filename(originalFileName);
        studyroomDto.setImage_link(todayPath + fileName);


       List<RoomImageDto> roomImageDtoList = new ArrayList<>();

       //파일 처리 구간
       for(MultipartFile uploadFile : roomDetailImages){
           if(uploadFile.isEmpty()){
               continue;
           }
           
           //파일명 충돌 회피 - 랜덤 + 시간 조합
           originalFileName = uploadFile.getOriginalFilename();
           
           uuid = UUID.randomUUID().toString(); // 객체를 문자열로 표현하는 메서드
           currentTime = System.currentTimeMillis();
           
           fileName = uuid + "_" + currentTime;
           
           //확장자명 추출
           ext = originalFileName.substring(originalFileName.lastIndexOf("."));
           fileName += ext;
           
           try{
               //업로드된 파일을 지정된 경로(rootPath + todayPath + fileName)에 저장
               uploadFile.transferTo(new File(rootPath + todayPath + fileName));
           }catch(Exception e){
               e.printStackTrace();
           }
           
           // DB작업용 Dto 생성
           RoomImageDto roomImageDto = new RoomImageDto();
           roomImageDto.setOriginal_filename(originalFileName);
           roomImageDto.setLocation(todayPath + fileName);
           roomImageDtoList.add(roomImageDto);
       }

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

    
}
