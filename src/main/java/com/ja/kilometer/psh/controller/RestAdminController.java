package com.ja.kilometer.psh.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.psh.dto.StudyCafeAdminDto;
import com.ja.kilometer.psh.dto.StudyCafeProductDto;
import com.ja.kilometer.psh.service.AdminService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("api/admin")
public class RestAdminController {

    @Autowired
    private AdminService adminService;

    @GetMapping("getAllCafes")
    public List<Map<String, Object>> getAllCafes() {
        List<Map<String, Object>> cafes = adminService.getAllCafes();
        for (Map<String, Object> cafe : cafes) {
            int cafeId = (int) cafe.get("id");
            Double ratingAvg = adminService.getAverageRatingByCafeId(cafeId);
            int reviewCount = adminService.getReviewCountByCafeId(cafeId);
            cafe.put("ratingAvg", ratingAvg);
            cafe.put("reviewCount", reviewCount);
        }
        return cafes;
    }

    // 요금제 상품 등록
    @PostMapping("insertProduct")
    public RestResponseDto insertProduct(HttpSession session, StudyCafeProductDto params) {
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");

        StudyCafeAdminDto studyCafeAdminDto = (StudyCafeAdminDto)session.getAttribute("studyCafeAdminInfo");
        params.setStudy_cafe_id(studyCafeAdminDto.getStudy_cafe_id());

        adminService.insertProduct(params);

        return responseDto;
    }

    // 요금제 상품 수정
    @PostMapping("updateProduct")
    public RestResponseDto updateProduct(StudyCafeProductDto params) {
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");

        adminService.updateProduct(params);

        return responseDto;
    }

    // 요금제 상품 삭제
    @PostMapping("deleteProduct")
    public RestResponseDto deleteProduct(int id) {
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");

        adminService.deleteProduct(id);

        return responseDto;
    }

    // 요금제 상품 리스트
    @GetMapping("getProducts")
    public RestResponseDto getProducts(int study_cafe_id) {
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");
        responseDto.add("productList", adminService.getProducts(study_cafe_id));
        
        return responseDto;
    }

    // 상품 and 카페 정보
    @GetMapping("getProductAndCafeInfoByProductId")
    public RestResponseDto getProductAndCafeInfoByProductId(int product_id, HttpSession session) {
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");
        responseDto.add("productAndCafeInfo", adminService.getProductAndCafeInfoByProductId(product_id));
        responseDto.add("userInfo", session.getAttribute("userInfo"));

        return responseDto;
    }

}
