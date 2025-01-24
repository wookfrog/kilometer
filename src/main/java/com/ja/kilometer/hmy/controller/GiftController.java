package com.ja.kilometer.hmy.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ja.kilometer.hmy.dto.GiftProductDto;
import com.ja.kilometer.hmy.service.GiftService;
import com.ja.kilometer.util.AppUtil;

@Controller
@RequestMapping("gift")
public class GiftController {

    @Autowired
    private GiftService giftService;

    @RequestMapping("giftListPage")
    public String giftListPage(Model model) {

        List<Map<String, Object>> list = giftService.giftProductList();

        model.addAttribute("list", list);

        return "hmy/giftListPage";
    }

    @RequestMapping("giftShopPage")
    public String giftShopPage(Model model) {

        List<Map<String, Object>> list = giftService.giftProductList();

        model.addAttribute("list", list);
        
        return "hmy/giftShopPage";
    }
    
    @RequestMapping("registerProductProcess")
    public String registerProductProcess(GiftProductDto params, @RequestParam("title_image2") MultipartFile title_image2, RedirectAttributes redirectAttributes) {
        String filePath = "/images/" +AppUtil.saveImage(title_image2);
        
        params.setTitle_image(filePath); // DTO에 경로 설정

        // 서비스 호출
        giftService.registerGiftProduct(params);

        // 등록 후 리다이렉트
        return "redirect:/gift/giftListPage";
    }

    @RequestMapping("updateGiftProduct")
    public String updateGiftProduct(GiftProductDto giftProductDto, @RequestParam("id") int id){
        giftService.updateGiftProduct(giftProductDto, id);

        return "redirect:/gift/giftListPage";
    }

}
