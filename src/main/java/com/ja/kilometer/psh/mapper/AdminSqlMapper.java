package com.ja.kilometer.psh.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ja.kilometer.psh.dto.StudyCafeProductDto;

@Mapper
public interface AdminSqlMapper {

    Map<String, Object> getCafeAndAdminInfo(int id);

    List<Map<String, Object>> getAllCafes();

    void updateCafeInfo(@Param("id") int id, 
                        @Param("cafe_name") String cafe_name, 
                        @Param("contact") String contact, 
                        @Param("city") String city, 
                        @Param("district") String district, 

                        @Param("neighborhood") String neighborhood, 
                        @Param("detail_address") String detail_address, 
                        @Param("main_image") String main_image);

    void insertDetailImage(@Param("study_cafe_id") int study_cafe_id, @Param("image_path") String image_path);

    void insertProduct(StudyCafeProductDto studyCafeProductDto);
    void updateProduct(StudyCafeProductDto studyCafeProductDto);
    void deleteProduct(int id);
    List<StudyCafeProductDto> getProductsByCafeId(int study_cafe_id);
    StudyCafeProductDto getProductById(int productId);

    Map<String, Object> getProductAndCafeInfoByProductId(int product_id);

    void decreaseAvailableSlots(int productId);

    List<Map<String, Object>> getReviewsByCafeId(int study_cafe_id);
    int getReviewCountByCafeId(int study_cafe_id);
    Double getAverageRatingByCafeId(int study_cafe_id);

}
