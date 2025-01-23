package com.ja.kilometer.hmy.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.hmy.dto.GiftCategoryDto;
import com.ja.kilometer.hmy.dto.GiftProductDto;
import com.ja.kilometer.hmy.mapper.GiftSqlMapper;

@Service
public class GiftService {

    @Autowired
    private GiftSqlMapper giftSqlMapper;

    public void registerGiftProduct(GiftProductDto giftProductDto){
        giftSqlMapper.registerGiftProduct(giftProductDto);
    }

    public List<Map<String, Object>> giftProductList(){
        List<Map<String, Object>> result = new ArrayList<>();

        List<GiftProductDto> giftProductDtoList = giftSqlMapper.giftProductList();

        for(GiftProductDto giftProductDto : giftProductDtoList){
            GiftCategoryDto giftCategoryDto = giftSqlMapper.findCategoryId(giftProductDto.getCategory_id());
            Map<String, Object> map = new HashMap<>();
            map.put("giftProductDto", giftProductDto);
            map.put("giftCategoryDto", giftCategoryDto);

            String formattedPrice = String.format("%,d", giftProductDto.getPrice());
            map.put("formattedPrice", formattedPrice);
            
            result.add(map);
        }

        return result;
    }

    public void deleteGiftProduct(int id){
        giftSqlMapper.deleteGiftProduct(id);
    }

    public void updateGiftProduct(GiftProductDto giftProductDto, int id){
        giftProductDto.setId(id);
        giftSqlMapper.updateGiftProduct(giftProductDto);
    }
}
