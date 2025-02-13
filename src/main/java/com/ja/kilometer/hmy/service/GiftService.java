package com.ja.kilometer.hmy.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.hmy.dto.GiftBarcodeDto;
import com.ja.kilometer.hmy.dto.GiftCategoryDto;
import com.ja.kilometer.hmy.dto.GiftLikeDto;
import com.ja.kilometer.hmy.dto.GiftOrdersDto;
import com.ja.kilometer.hmy.dto.GiftProductDto;
import com.ja.kilometer.hmy.dto.GiftReviewDto;
import com.ja.kilometer.hmy.mapper.GiftSqlMapper;
import com.ja.kilometer.hmy.qrCode.QRCodeGenerator;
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

            GiftLikeDto giftLikeDto = new GiftLikeDto();

            giftLikeDto.setProduct_id(giftProductDto.getId());

            Map<String, Object> map = new HashMap<>();
            map.put("giftProductDto", giftProductDto);
            map.put("giftCategoryDto", giftCategoryDto);
            map.put("isLike", giftSqlMapper.getMyLikeCount(giftLikeDto));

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

    public int totalOrdersByProduct(int product_id){
        int total_count = giftSqlMapper.totalOrdersByProduct(product_id);

        return total_count;
    }

    public void giftOrderProcess(GiftOrdersDto giftOrdersDto) {
        // 1. 상품 정보 가져오기
        GiftProductDto giftProductDto = giftSqlMapper.findGiftProduct(giftOrdersDto.getProduct_id());
    
        // 2. 총 가격 계산
        int total_price = giftProductDto.getPrice() * giftOrdersDto.getOrder_quantity();
        giftOrdersDto.setTotal_price(total_price);
    
        // 3. gift_orders 테이블에 주문 정보 삽입
        giftSqlMapper.orderGiftProduct(giftOrdersDto);
    
        // 4. 사용자 포인트 차감
        UserPointDto userPointDto = giftSqlMapper.findUserPoint(giftOrdersDto.getUser_id());
        userPointDto.setMinus_point(total_price);
        userPointDto.setCurrent_point(userPointDto.getCurrent_point() - giftOrdersDto.getTotal_price());
        userPointDto.setTotal_point(userPointDto.getTotal_point());
        giftSqlMapper.minusPoint(userPointDto);
    
        // 5. 상품 카테고리 설정
        GiftCategoryDto giftCategoryDto = new GiftCategoryDto();
        giftOrdersDto.setCategory_id(giftCategoryDto.getId());
    
        // 6. 상품 수량 업데이트
        Map<String, Object> params = new HashMap<>();
        params.put("product_id", giftOrdersDto.getProduct_id());
        params.put("order_quantity", giftOrdersDto.getOrder_quantity());
        giftSqlMapper.updateGiftProductQuantity(params);
    
        // 7. 바코드 생성
        String barcode = QRCodeGenerator.generateRandomBarcode(); // 바코드 생성

        // 8. 바코드 이미지 경로 생성
        String barcodeImage = QRCodeGenerator.generateBarcodeImage("/Users/test/kilometerImage/", barcode); // 경로를 바꿔서 사용

        // 9. gift_barcode 테이블에 바코드 정보 삽입
        Map<String, Object> barcodeParams = new HashMap<>();
        barcodeParams.put("order_id", giftOrdersDto.getId()); // gift_orders 테이블에서 생성된 order_id 사용
        barcodeParams.put("barcode_image", barcodeImage); // 바코드 이미지 경로

        // 10. 바코드 저장 (gift_barcode 테이블에 삽입)
        giftSqlMapper.insertBarcode(giftOrdersDto.getId(), barcodeImage);

    }
    
    public List<Map<String, Object>> giftOrderList(int id, String status){

        List<Map<String, Object>> result = new ArrayList<>();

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

    public void cancleGiftOrder(int id){
        GiftOrdersDto giftOrdersDto = giftSqlMapper.findOrderById(id);

        GiftProductDto giftProductDto = giftSqlMapper.findGiftProduct(giftOrdersDto.getProduct_id());

        int total_price = giftProductDto.getPrice() * giftOrdersDto.getOrder_quantity();
        giftOrdersDto.setTotal_price(total_price);

        UserPointDto userPointDto = giftSqlMapper.findUserPoint(giftOrdersDto.getUser_id());
        userPointDto.setPlus_point(total_price);
        userPointDto.setCurrent_point(userPointDto.getCurrent_point() + giftOrdersDto.getTotal_price());
        userPointDto.setTotal_point(userPointDto.getTotal_point() + giftOrdersDto.getTotal_price());
        giftSqlMapper.plusPoint(userPointDto);

        giftSqlMapper.cancleGiftOrder(id);
    }

    public Map<String, Object> findLastOrder(int user_id){
        
        Map<String, Object> result = new HashMap<>();

        GiftOrdersDto giftOrdersDto = giftSqlMapper.findLastOrder(user_id);
        GiftProductDto giftProductDto = giftSqlMapper.findGiftProduct(giftOrdersDto.getProduct_id());
        GiftBarcodeDto giftBarcodeDto = giftSqlMapper.findByBarcode(giftOrdersDto.getId());

        int total_price = giftProductDto.getPrice() * giftOrdersDto.getOrder_quantity();
        giftOrdersDto.setTotal_price(total_price);

        UserPointDto userPointDto = giftSqlMapper.findUserPoint(user_id);

        result.put("giftOrdersDto", giftOrdersDto);
        result.put("giftProductDto", giftProductDto);
        result.put("userPointDto", userPointDto);
        result.put("giftBarcodeDto", giftBarcodeDto);
        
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

    public void plusPoint(UserPointDto userPointDto, int id){
        userPointDto.setId(id);
        giftSqlMapper.plusPoint(userPointDto);
    }

    public UserPointDto findUserPoint(int id){
        UserPointDto userPointDto = giftSqlMapper.findUserPoint(id);
        return userPointDto;
    }

    public List<Map<String, Object>> findByCategoryProductList(int id, String status, int user_id){

        List<Map<String, Object>> result = new ArrayList<>();

        List<GiftProductDto> giftProductList = giftSqlMapper.findCategoryProductList(id, status);

        
        for(GiftProductDto giftProductDto : giftProductList){
            GiftCategoryDto giftCategoryDto = giftSqlMapper.findCategoryId(giftProductDto.getCategory_id());

            GiftLikeDto giftLikeDto = new GiftLikeDto();

            giftLikeDto.setProduct_id(giftProductDto.getId());
            giftLikeDto.setUser_id(user_id);
            Map<String, Object> map = new HashMap<>();

            map.put("giftProductDto", giftProductDto);
            map.put("giftCategoryDto", giftCategoryDto);
            if(user_id != 0){
                map.put("isLike", giftSqlMapper.getMyLikeCount(giftLikeDto));
            }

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

        GiftBarcodeDto giftBarcodeDto = giftSqlMapper.findByBarcode(giftOrdersDto.getId());

        giftOrdersDto.setProduct_id(giftProductDto.getId());

        map.put("giftOrdersDto", giftOrdersDto);
        map.put("giftProductDto", giftProductDto);
        map.put("userInfo", userInfo);
        map.put("giftCategoryDto", giftCategoryDto);
        map.put("giftBarcodeDto", giftBarcodeDto);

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

    public void writeReview(GiftReviewDto giftReviewDto){
        giftSqlMapper.writeReview(giftReviewDto);
    }

    public List<Map<String, Object>> findReviewByProductId(int product_id){

        List<Map<String, Object>> result = new ArrayList<>();

        List<GiftReviewDto> giftReviewList = giftSqlMapper.findReviewByProductId(product_id);

        for(GiftReviewDto giftReviewDto : giftReviewList){
            GiftProductDto giftProductDto = giftSqlMapper.findGiftProduct(product_id);
            GiftOrdersDto giftOrdersDto = giftSqlMapper.findOrderById(giftReviewDto.getOrder_id());
            UserDto userInfo = homeMapper.findById(giftOrdersDto.getUser_id());

            giftReviewDto.setProduct_id(giftProductDto.getId());

            Map<String, Object> map = new HashMap<>();

            map.put("giftReviewDto", giftReviewDto);
            map.put("giftProductDto", giftProductDto);
            map.put("giftOrdersDto", giftOrdersDto);
            map.put("userInfo", userInfo);

            result.add(map);
        }

        return result;
    }

    public void createLike(GiftLikeDto giftLikeDto){
        giftSqlMapper.createLike(giftLikeDto);
    }

    public void deleteLike(GiftLikeDto giftLikeDto){
        giftSqlMapper.deleteLike(giftLikeDto);
    }

    public boolean getMyLikeCount(GiftLikeDto giftLikeDto){
        return giftSqlMapper.getMyLikeCount(giftLikeDto) > 0;
    }

    public int getTotalLikeCount(int product_id){
        return giftSqlMapper.getTotalLikeCount(product_id);
    }

    public List<Map<String, Object>> searchProducts(String name, String brand) {
        return giftSqlMapper.searchProducts(name, brand);
    }
}
