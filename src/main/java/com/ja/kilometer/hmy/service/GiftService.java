package com.ja.kilometer.hmy.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.hmy.dto.GiftProductDto;
import com.ja.kilometer.hmy.mapper.GiftSqlMapper;

@Service
public class GiftService {

    @Autowired
    private GiftSqlMapper giftSqlMapper;

    public void registerGiftProduct(GiftProductDto giftProductDto){
        giftSqlMapper.registerGiftProduct(giftProductDto);
    }
}
