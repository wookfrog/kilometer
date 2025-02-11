package com.ja.kilometer.psh.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ja.kilometer.psh.dto.StudyCafeProductDto;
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

    public void updateCafeInfo(int id, String cafe_name, String contact, String city, String district, String neighborhood, String detail_address, String main_image) {
        adminSqlMapper.updateCafeInfo(id, cafe_name, contact, city, district, neighborhood, detail_address, main_image);
    }

    public void saveDetailImages(int study_cafe_id, List<String> detail_image_paths) {
        for (String image_path : detail_image_paths) {
            if (image_path != null && !image_path.isEmpty()) {
                adminSqlMapper.insertDetailImage(study_cafe_id, image_path);
            }
        }
    }

    public void insertProduct(StudyCafeProductDto studyCafeProductDto) {
        adminSqlMapper.insertProduct(studyCafeProductDto);
    }

    public void updateProduct(StudyCafeProductDto studyCafeProductDto) {
        adminSqlMapper.updateProduct(studyCafeProductDto);
    }

    public void deleteProduct(int id) {
        adminSqlMapper.deleteProduct(id);
    }

    public List<StudyCafeProductDto> getProducts(int study_cafe_id) {
        return adminSqlMapper.getProductsByCafeId(study_cafe_id);
    }

    public StudyCafeProductDto getProductById(int productId) {
        return adminSqlMapper.getProductById(productId);
    }

    public Map<String, Object> getProductAndCafeInfoByProductId(int product_id) {
        return adminSqlMapper.getProductAndCafeInfoByProductId(product_id);
    }

    public boolean purchaseProduct(int productId) {
        StudyCafeProductDto product = adminSqlMapper.getProductById(productId);
        if (product.getAvailable_slots() > 0) {
            adminSqlMapper.decreaseAvailableSlots(productId);
            return true;
        }
        return false;
    }

    public List<Map<String, Object>> getReviewsByCafeId(int study_cafe_id) {
        return adminSqlMapper.getReviewsByCafeId(study_cafe_id);
    }

    public int getReviewCountByCafeId(int study_cafe_id) {
        return adminSqlMapper.getReviewCountByCafeId(study_cafe_id);
    }

    public Double getAverageRatingByCafeId(int study_cafe_id) {
        return adminSqlMapper.getAverageRatingByCafeId(study_cafe_id);
    }
}
