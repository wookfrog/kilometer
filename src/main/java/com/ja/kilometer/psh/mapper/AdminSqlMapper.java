package com.ja.kilometer.psh.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AdminSqlMapper {

    Map<String, Object> getCafeAndAdminInfo(int id);

    List<Map<String, Object>> getAllCafes();

    void updateCafeInfo(@Param("id") int id, 
                        @Param("cafeName") String cafeName, 
                        @Param("contact") String contact, 
                        @Param("city") String city, 
                        @Param("district") String district, 
                        @Param("neighborhood") String neighborhood, 
                        @Param("detailAddress") String detailAddress, 
                        @Param("mainImage") String mainImage);

    void insertDetailImage(@Param("studyCafeId") int studyCafeId, @Param("imagePath") String imagePath);
}
