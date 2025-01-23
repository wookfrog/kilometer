package com.ja.kilometer.hmy.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.ja.kilometer.hmy.dto.GiftCategoryDto;
import com.ja.kilometer.hmy.dto.GiftProductDto;

@Mapper
public interface GiftSqlMapper {
    public void registerGiftProduct(GiftProductDto giftProductDto);
    public List<GiftProductDto> giftProductList();
    public GiftCategoryDto findCategoryId(int id);
    public void deleteGiftProduct(int id);
    public void updateGiftProduct(GiftProductDto giftProductDto);
}
