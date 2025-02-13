package com.ja.kilometer.hmy.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ja.kilometer.hmy.dto.GiftBarcodeDto;
import com.ja.kilometer.hmy.dto.GiftCategoryDto;
import com.ja.kilometer.hmy.dto.GiftLikeDto;
import com.ja.kilometer.hmy.dto.GiftOrdersDto;
import com.ja.kilometer.hmy.dto.GiftProductDto;
import com.ja.kilometer.hmy.dto.GiftReviewDto;
import com.ja.kilometer.kdy.dto.UserPointDto;

@Mapper
public interface GiftSqlMapper {
    public void registerGiftProduct(GiftProductDto giftProductDto);
    public List<GiftProductDto> giftProductList();
    public GiftCategoryDto findCategoryId(int id);
    public void deleteGiftProduct(int id);
    public void updateGiftProduct(GiftProductDto giftProductDto);
    public GiftProductDto findGiftProduct(int id);
    public void orderGiftProduct(GiftOrdersDto giftOrdersDto);
    public List<GiftOrdersDto> giftOrderList(@Param("category_id") int category_id, @Param("status") String status);
    public void cancleGiftOrder(int id);
    public GiftOrdersDto findLastOrder(int user_id);
    public void minusPoint(UserPointDto userPointDto);
    public void plusPoint(UserPointDto userPointDto);
    public UserPointDto findUserPoint(int id);
    public List<GiftProductDto> findCategoryProductList(@Param("category_id") int category_id, @Param("status") String status);
    public void updateGiftProductQuantity(Map<String, Object> params);
    public int checkQuantity(int id);
    public GiftOrdersDto findOrderById(int id);
    public List<GiftOrdersDto> findByUserOrder(int user_id);
    public void requestCancleByOrder(@Param("id") int id, @Param("user_id") int user_id);
    public void writeReview(GiftReviewDto giftReviewDto);
    public List<GiftReviewDto> findReviewByProductId(int product_id);
    public int totalOrdersByProduct(int product_id);
    public void insertBarcode(@Param("order_id") int order_id, @Param("barcode_image") String barcode_image);
    public GiftBarcodeDto findByBarcode(int order_id);
    public void createLike(GiftLikeDto giftLikeDto);
    public void deleteLike(GiftLikeDto giftLikeDto);
    public int getMyLikeCount(GiftLikeDto giftLikeDto);
    public int getTotalLikeCount(int product_id);
    public List<Map<String, Object>> searchProducts(@Param("name") String name, @Param("brand") String brand);

}
