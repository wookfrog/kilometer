package com.ja.kilometer.hmy.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ja.kilometer.hmy.service.GiftService;
import com.ja.kilometer.jwm.dto.RestResponseDto;

@RestController
@RequestMapping("api/gift")
public class RestGiftController {

    @Autowired
    private GiftService giftService;

    @RequestMapping("deleteGiftProduct")
    public RestResponseDto deleteGiftProduct(@RequestParam("id") int id){
        RestResponseDto responseDto = new RestResponseDto();

        responseDto.setResult("success");

        giftService.deleteGiftProduct(id);

        return responseDto;
    }

    @RequestMapping("cancelGiftOrder")
    public RestResponseDto cancelGiftOrder(@RequestParam("id") int id){
        RestResponseDto responseDto = new RestResponseDto();

        responseDto.setResult("success");

        giftService.cancelGiftOrder(id);

        return responseDto;
    }

    @RequestMapping("findByCategoryProduct")
    public RestResponseDto findByCategoryProduct(@RequestParam("category_id") int id) {
        RestResponseDto responseDto = new RestResponseDto();
        
        List<Map<String, Object>> gifts = giftService.findByCategoryProductList(id);
        
        responseDto.setResult("success");
        responseDto.add("findByCategoryProduct", gifts);

        return responseDto;
    }

}
