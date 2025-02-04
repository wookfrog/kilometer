package com.ja.kilometer.hmy.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.ja.kilometer.hmy.dto.GiftCategoryDto;
import com.ja.kilometer.hmy.dto.GiftOrdersDto;
import com.ja.kilometer.hmy.dto.GiftProductDto;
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
    public List<GiftOrdersDto> giftOrderList();
    public void cancelGiftOrder(int id);
    public GiftOrdersDto findLastOrder(int user_id);
    public void minusPoint(UserPointDto userPointDto);
    public UserPointDto findUserPoint(int id);
    public List<GiftProductDto> findCategoryProductList(int id);
}
