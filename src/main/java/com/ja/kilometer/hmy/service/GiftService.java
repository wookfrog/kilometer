package com.ja.kilometer.hmy.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.hmy.dto.GiftCategoryDto;
import com.ja.kilometer.hmy.dto.GiftOrdersDto;
import com.ja.kilometer.hmy.dto.GiftProductDto;
import com.ja.kilometer.hmy.mapper.GiftSqlMapper;
import com.ja.kilometer.home.mapper.HomeMapper;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kdy.dto.UserPointDto;

@Service
public class GiftService {

    @Autowired
    private GiftSqlMapper giftSqlMapper;
    
    @Autowired
    private HomeMapper homeMapper;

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

    public GiftProductDto findGiftProduct(int id){
        GiftProductDto giftProductDto = giftSqlMapper.findGiftProduct(id);

        return giftProductDto;
    }

    public void giftOrderProcess(GiftOrdersDto giftOrdersDto){
        GiftProductDto giftProductDto = giftSqlMapper.findGiftProduct(giftOrdersDto.getProduct_id());
    
        int total_price = giftProductDto.getPrice() * giftOrdersDto.getOrder_quantity();
        giftOrdersDto.setTotal_price(total_price);
        giftSqlMapper.orderGiftProduct(giftOrdersDto);
        
        UserPointDto userPointDto = giftSqlMapper.findUserPoint(giftOrdersDto.getUser_id());
        userPointDto.setMinus_point(total_price);
        userPointDto.setCurrent_point(total_price);
        userPointDto.setTotal_point(userPointDto.getTotal_point() - giftOrdersDto.getTotal_price());
        giftSqlMapper.minusPoint(userPointDto);

        GiftCategoryDto giftCategoryDto = new GiftCategoryDto();
        giftOrdersDto.setCategory_id(giftCategoryDto.getId());
        
        // Map을 사용하여 두 파라미터를 전달
        Map<String, Object> params = new HashMap<>();
        params.put("product_id", giftOrdersDto.getProduct_id());
        params.put("order_quantity", giftOrdersDto.getOrder_quantity());

        giftSqlMapper.updateGiftProductQuantity(params);
    }
    

    public List<Map<String, Object>> giftOrderList(int id, String status){

        List<Map<String, Object>> result = new ArrayList<>();

        System.out.println(id);
        List<GiftOrdersDto> giftOrdersDtoList = giftSqlMapper.giftOrderList(id, status);

        for(GiftOrdersDto giftOrdersDto : giftOrdersDtoList){
            GiftProductDto giftProductDto = giftSqlMapper.findGiftProduct(giftOrdersDto.getProduct_id());
            GiftCategoryDto giftCategoryDto = giftSqlMapper.findCategoryId(giftProductDto.getCategory_id());
            UserDto userDto = homeMapper.findById(giftOrdersDto.getUser_id());
            int buy_point = giftProductDto.getPrice() * giftOrdersDto.getOrder_quantity();
            Map<String, Object> map = new HashMap<>();
            map.put("giftOrdersDto", giftOrdersDto);
            map.put("giftProductDto", giftProductDto);
            map.put("giftCategoryDto", giftCategoryDto);
            map.put("userDto", userDto);
            map.put("buy_point", buy_point);

            result.add(map);
        }

        return result;
    }

    public void cancelGiftOrder(int id){
        giftSqlMapper.cancelGiftOrder(id);
    }

    public Map<String, Object> findLastOrder(int user_id){
        
        Map<String, Object> result = new HashMap<>();

        GiftOrdersDto giftOrdersDto = giftSqlMapper.findLastOrder(user_id);
        GiftProductDto giftProductDto = giftSqlMapper.findGiftProduct(giftOrdersDto.getProduct_id());

        int total_price = giftProductDto.getPrice() * giftOrdersDto.getOrder_quantity();
        giftOrdersDto.setTotal_price(total_price);

        UserPointDto userPointDto = giftSqlMapper.findUserPoint(user_id);

        result.put("giftOrdersDto", giftOrdersDto);
        result.put("giftProductDto", giftProductDto);
        result.put("userPointDto", userPointDto);
        
        String formattedPrice = String.format("%,d", giftOrdersDto.getTotal_price());
        result.put("formattedPrice", formattedPrice);
        String formattedTotalPrice = String.format("%,d", userPointDto.getTotal_point());
        result.put("formattedTotalPrice", formattedTotalPrice);


        return result;
    }

    public void minusPoint(UserPointDto userPointDto, int id){
        userPointDto.setId(id);
        giftSqlMapper.minusPoint(userPointDto);
    }

    public UserPointDto findUserPoint(int id){
        UserPointDto userPointDto = giftSqlMapper.findUserPoint(id);
        return userPointDto;
    }

    public List<Map<String, Object>> findByCategoryProductList(int id, String status){

        List<Map<String, Object>> result = new ArrayList<>();

        List<GiftProductDto> giftProductList = giftSqlMapper.findCategoryProductList(id, status);
        
        for(GiftProductDto giftProductDto : giftProductList){
            GiftCategoryDto giftCategoryDto = giftSqlMapper.findCategoryId(giftProductDto.getCategory_id());

            Map<String, Object> map = new HashMap<>();

            map.put("giftProductDto", giftProductDto);
            map.put("giftCategoryDto", giftCategoryDto);

        //     String formattedPrice = String.format("%,d", giftProductDto.getPrice());
        //     map.put("formattedPrice", formattedPrice);

            result.add(map);
        }

        return result;
    }

    public int checkQuantity(int id){
        int quantity = giftSqlMapper.checkQuantity(id);

        return quantity;
    }

    public Map<String, Object> findOrderById(int id){
        Map<String, Object> map = new HashMap<>();
        
        GiftOrdersDto giftOrdersDto = giftSqlMapper.findOrderById(id);

        GiftProductDto giftProductDto = giftSqlMapper.findGiftProduct(giftOrdersDto.getProduct_id());

        UserDto userInfo = homeMapper.findById(giftOrdersDto.getUser_id());

        GiftCategoryDto giftCategoryDto = giftSqlMapper.findCategoryId(giftOrdersDto.getCategory_id());

        giftOrdersDto.setProduct_id(giftProductDto.getId());

        map.put("giftOrdersDto", giftOrdersDto);
        map.put("giftProductDto", giftProductDto);
        map.put("userInfo", userInfo);
        map.put("giftCategoryDto", giftCategoryDto);

        return map;
    }

    public List<Map<String, Object>> findByUserOrder(int user_id){
        List<Map<String, Object>> result = new ArrayList<>();

        List<GiftOrdersDto> giftOrdersList = giftSqlMapper.findByUserOrder(user_id);

        for(GiftOrdersDto giftOrdersDto : giftOrdersList){
            GiftProductDto giftProductDto = giftSqlMapper.findGiftProduct(giftOrdersDto.getProduct_id());

            Map<String, Object> map = new HashMap<>();

            map.put("giftOrdersDto", giftOrdersDto);
            map.put("giftProductDto", giftProductDto);

            result.add(map);
        }
        return result;
    }

    public void requestCancleByOrder(int id, int user_id){
        giftSqlMapper.requestCancleByOrder(id, user_id);
    }
}
