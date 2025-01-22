package com.ja.kilometer.psh.service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.psh.mapper.AdminSqlMapper;

@Service
public class AdminService {

    @Autowired
    AdminSqlMapper adminSqlMapper;

    public Map<String, Object> getCafeAndAdminInfo(int id) {
        Map<String, Object> adminInfo = adminSqlMapper.getCafeAndAdminInfo(id);
        if (adminInfo != null && adminInfo.get("detail_images") != null) {
            String detailImages = (String) adminInfo.get("detail_images");
            List<String> detailImageList = List.of(detailImages.split(","));
            adminInfo.put("detail_image_list", detailImageList);
        }
        System.err.println("adminInfo: " + adminInfo);
        return adminInfo;
    }

    public List<Map<String, Object>> getAllCafes() {
        return adminSqlMapper.getAllCafes();
    }

    public void updateCafeInfo(int id, String cafeName, String contact, String city, String district, String neighborhood, String detailAddress, String mainImage) {
        adminSqlMapper.updateCafeInfo(id, cafeName, contact, city, district, neighborhood, detailAddress, mainImage);
    }

    public void saveDetailImages(int studyCafeId, List<String> detailImagePaths) {
        for (String imagePath : detailImagePaths) {
            if (imagePath != null && !imagePath.isEmpty()) {
                adminSqlMapper.insertDetailImage(studyCafeId, imagePath);
            }
        }
    }
}
