package com.ja.kilometer.kim.controller;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.ja.kilometer.kim.dto.RoomImageDto;
import com.ja.kilometer.kim.dto.StudyRoomDto;

@Controller
@RequestMapping("studyroom")
public class ReservatationController {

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

    @RequestMapping("studyRoomRegisterProcess")
    public String studyRoomRegisterProcess(StudyRoomDto studyroomDto,@RequestParam("uploadFile") MultipartFile uMultipartFile, @RequestParam("uploadFiles") MultipartFile[] uploadFiles){
        
        String rootPath = "C:/uploadFiles/";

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
            String originalFileName = uMultipartFile.getOriginalFilename();
            
            String uuid = UUID.randomUUID().toString(); // 객체를 문자열로 표현하는 메서드
            long currentTime = System.currentTimeMillis();
            
            String fileName = uuid + "_" + currentTime;
            
            //확장자명 추출
            String ext = originalFileName.substring(originalFileName.lastIndexOf("."));
            fileName += ext;
            
            try{
                //업로드된 파일을 지정된 경로(rootPath + todayPath + fileName)에 저장
                uMultipartFile.transferTo(new File(rootPath + todayPath + fileName));
            }catch(Exception e){
                e.printStackTrace();
            }
            
            // DB작업용 Dto 생성
            
            // productDto2.setOriginal_filename(originalFileName);
            studyroomDto.setImage_link(todayPath + fileName);


        List<RoomImageDto> roomImageDtoList = new ArrayList<>();

        //파일 처리 구간
        for(MultipartFile uploadFile : uploadFiles){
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
            
        // userService.registerProduct(productDto,productImageDtoList);

        return "redirect:kim/studyRoomRegister";
    }
}
