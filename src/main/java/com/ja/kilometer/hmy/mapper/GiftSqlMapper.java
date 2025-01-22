package com.ja.kilometer.hmy.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.ja.kilometer.hmy.dto.GiftProductDto;

@Mapper
public interface GiftSqlMapper {
    public void registerGiftProduct(GiftProductDto giftProductDto);
}
