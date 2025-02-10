package com.ja.kilometer.util;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

public class AppUtil {

    
    /**
     * 이미지 저장
     * 배열로 받을 경우 for문 사용
     * @param file
     * @return String
     */
    public static String saveImage(MultipartFile file) {

        String os = System.getProperty("os.name").toLowerCase();
        
        // os 에 따라 경로 변경
        String rootPath;
        if(os.contains("win")){
            rootPath = "C:/kilometerImage/";
        }else if(os.contains("mac")){
            rootPath = "/Users/test/kilometerImage/";
        }else{
            rootPath = "/home/ubuntu/kilometer/kilometerImage/";
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd/");
        String todayPath = sdf.format(new Date());

        File uploadDir = new File(rootPath + todayPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        String filename = UUID.randomUUID().toString() + "_" + System.currentTimeMillis() + ext;

        try {
            file.transferTo(new File(uploadDir, filename));
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return todayPath+filename;
    }
}
