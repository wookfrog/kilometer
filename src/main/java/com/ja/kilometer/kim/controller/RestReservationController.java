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
        @RequestParam("selectedValues") int []selectedValues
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
       
       reservationService.insertStudyroom(studyroomDto, roomImageDtoList, selectedValues);

       return responseDto;

    }

    // @RequestMapping("studyRoomRegisterProcess")
    // public String studyRoomRegisterProcess(StudyRoomDto studyroomDto
    // ,@RequestParam("uploadFile") MultipartFile uMultipartFile, @RequestParam("uploadFiles") MultipartFile[] uploadFiles
    // ){
    //     System.out.println("");
    //     System.out.println("");
    //     System.out.println("=========================");
    //     System.out.println("파일 이름 " + uMultipartFile.getOriginalFilename());
    //     System.out.println("=========================");
    //     System.out.println("");
    //     System.out.println("");

    //     String rootPath = "C:/uploadFiles/";

    //      SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd/");
    //         String todayPath = sdf.format(new Date());
            
    //         File todayFolderForCreate = new File(rootPath + todayPath);
            
    //         //이 파일이 존재하지않으면 폴더를 다 만들어라 라는 코드
    //         if(!todayFolderForCreate.exists()){
    //             boolean dirsCreated = todayFolderForCreate.mkdirs();
                
    //             if(dirsCreated){
    //                 System.out.println("폴더가 생성되었습니다.");
    //             }else{
    //                 System.out.println("폴더 생성 실패");
    //             }
    //         }
    //         String originalFileName = uMultipartFile.getOriginalFilename();
            
    //         String uuid = UUID.randomUUID().toString(); // 객체를 문자열로 표현하는 메서드
    //         long currentTime = System.currentTimeMillis();
            
    //         String fileName = uuid + "_" + currentTime;
            
    //         //확장자명 추출
    //         String ext = originalFileName.substring(originalFileName.lastIndexOf("."));
    //         fileName += ext;
            
    //         try{
    //             //업로드된 파일을 지정된 경로(rootPath + todayPath + fileName)에 저장
    //             uMultipartFile.transferTo(new File(rootPath + todayPath + fileName));
    //         }catch(Exception e){
    //             e.printStackTrace();
    //         }
            
    //         // DB작업용 Dto 생성
            
    //         // productDto2.setOriginal_filename(originalFileName);
    //         studyroomDto.setImage_link(todayPath + fileName);


    //     List<RoomImageDto> roomImageDtoList = new ArrayList<>();

    //     //파일 처리 구간
    //     for(MultipartFile uploadFile : uploadFiles){
    //         if(uploadFile.isEmpty()){
    //             continue;
    //         }
            
    //         //파일명 충돌 회피 - 랜덤 + 시간 조합
    //         originalFileName = uploadFile.getOriginalFilename();
            
    //         uuid = UUID.randomUUID().toString(); // 객체를 문자열로 표현하는 메서드
    //         currentTime = System.currentTimeMillis();
            
    //         fileName = uuid + "_" + currentTime;
            
    //         //확장자명 추출
    //         ext = originalFileName.substring(originalFileName.lastIndexOf("."));
    //         fileName += ext;
            
    //         try{
    //             //업로드된 파일을 지정된 경로(rootPath + todayPath + fileName)에 저장
    //             uploadFile.transferTo(new File(rootPath + todayPath + fileName));
    //         }catch(Exception e){
    //             e.printStackTrace();
    //         }
            
    //         // DB작업용 Dto 생성
    //         RoomImageDto roomImageDto = new RoomImageDto();
    //         roomImageDto.setOriginal_filename(originalFileName);
    //         roomImageDto.setLocation(todayPath + fileName);
    //         roomImageDtoList.add(roomImageDto);
    //     }
            
    //     reservationService.insertStudyroom(studyroomDto, roomImageDtoList);
    //     System.out.println(studyroomDto + uMultipartFile.getOriginalFilename() + uploadFiles);

    //     return "redirect:/cafe/roomPage";
    // }
    @RequestMapping("getlist")
    public RestResponseDto getlist(@RequestParam("startDate")String startDate, @RequestParam("endDate") String endDate, @RequestParam("roomType")String roomType){
        RestResponseDto restResponseDto = new RestResponseDto();
        restResponseDto.setResult("success");
        restResponseDto.add("list", reservationService.findReservationStudyroomList(startDate, endDate, roomType));
        System.out.println(reservationService.findReservationStudyroomList(startDate, endDate, roomType));
        return restResponseDto;
    }

    @RequestMapping("getCommentList")
    public RestResponseDto getTotalCartCount(@RequestParam("startDate")String startDate, @RequestParam("endDate") String endDate, @RequestParam("roomType")String roomType){
        RestResponseDto restResponseDto = new RestResponseDto();
        restResponseDto.setResult("success");
        restResponseDto.add("list", reservationService.findReservationStudyroomList(startDate, endDate, roomType));
        System.out.println(reservationService.findReservationStudyroomList(startDate, endDate, roomType));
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

    // @RequestMapping("updateStudyRoom")
    // public RestResponseDto updateStudyRoom(StudyRoomDto studyRoomDto){
    //     RestResponseDto restResponseDto = new RestResponseDto();
    //     restResponseDto.setResult("success");
        
    //     reservationService.updateStudyRoom(studyRoomDto);

    //     return restResponseDto;
    // }   
    
    @RequestMapping("studyRoomUpdateProcess1")
    public RestResponseDto studyRoomUpdateProcess1(
        StudyRoomDto studyroomDto,
        @RequestParam(value = "uploadFile", required = false) MultipartFile roomMainImage,
        @RequestParam(value = "uploadFiles", required = false) MultipartFile[] roomDetailImages,
        @RequestParam(value = "selectedValues", required = false ) int []selectedValues
    ) {

        RestResponseDto responseDto = new RestResponseDto();
        // String rootPath = "C:/kilometerImage/";
        // SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd/");
        // String todayPath = sdf.format(new Date());

        // File todayFolderForCreate = new File(rootPath + todayPath);
        // if (!todayFolderForCreate.exists()) {
        //     boolean dirsCreated = todayFolderForCreate.mkdirs();
        //     if (!dirsCreated) {
        //         System.out.println("폴더 생성 실패");
        //         responseDto.setMessage("폴더 생성에 실패했습니다.");
        //         return responseDto;
        //     }
        // }

        // String originalFileName = roomMainImage.getOriginalFilename();
        // String uuid = UUID.randomUUID().toString();
        // long currentTime = System.currentTimeMillis();
        // String ext = originalFileName.substring(originalFileName.lastIndexOf("."));
        // String fileName = uuid + "_" + currentTime + ext;

        // try {
        //     roomMainImage.transferTo(new File(rootPath + todayPath + fileName));
        //     studyroomDto.setImage_link(todayPath + fileName); // 경로를 DTO에 설정
        // } catch (Exception e) {
        //     e.printStackTrace();
        //     responseDto.setMessage("이미지 업로드에 실패했습니다.");
        //     return responseDto;
        // }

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
       
       reservationService.updateStudyroom(studyroomDto, roomImageDtoList, selectedValues);
       System.out.println(">>>>>>" + studyroomDto);


       return responseDto;

    }
}
