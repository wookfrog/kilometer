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

import com.ja.kilometer.hmy.dto.GiftOrdersDto;
import com.ja.kilometer.hmy.dto.GiftProductDto;
import com.ja.kilometer.hmy.service.GiftService;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.util.AppUtil;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("gift")
public class GiftController {

    @Autowired
    private GiftService giftService;

    @RequestMapping("giftListPage")
    public String giftListPage(Model model) {

        List<Map<String, Object>> list = giftService.giftProductList();

        // model.addAttribute("list", list);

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

    @RequestMapping("giftOrderPage")
    public String giftOrderPage(HttpSession session, Model model, @RequestParam("id") int id){

        GiftProductDto giftProductDto = giftService.findGiftProduct(id);
        UserDto userInfo = (UserDto)session.getAttribute("userInfo");
        String formattedPrice = String.format("%,d", giftProductDto.getPrice());

        model.addAttribute("giftProductDto", giftProductDto);
        model.addAttribute("userInfo", userInfo);
        model.addAttribute("formattedPrice", formattedPrice);

        return "hmy/giftOrderPage";
    }

    @RequestMapping("giftOrderProcess")
    public String giftOrderProcess(HttpSession session, GiftOrdersDto giftOrdersDto){
       
        UserDto userInfo = (UserDto)session.getAttribute("userInfo");
        
        int userPk = userInfo.getId();
        giftOrdersDto.setUser_id(userPk);

        giftService.giftOrderProcess(giftOrdersDto);

        return "redirect:/gift/giftOrderCompletePage?user_id=" + userPk;
    }

    @RequestMapping("giftOrderListPage")
    public String giftOrderListPage(){

        // List<Map<String, Object>> list = giftService.giftOrderList(id, order_status);

        // model.addAttribute("list", list);

        return "hmy/giftOrderListPage";
    }

    @RequestMapping("giftOrderCompletePage")
    public String giftOrderCompletePage(HttpSession session, Model model, @RequestParam("user_id") int user_id){

        Map<String, Object> result = giftService.findLastOrder(user_id);
        UserDto userInfo = (UserDto)session.getAttribute("userInfo");

        model.addAttribute("giftOrdersDto", result.get("giftOrdersDto"));
        model.addAttribute("giftProductDto", result.get("giftProductDto"));
        model.addAttribute("userInfo", userInfo);
        model.addAttribute("formattedPrice", result.get("formattedPrice"));
        model.addAttribute("userPointDto", result.get("userPointDto"));
        model.addAttribute("formattedTotalPrice", result.get("formattedTotalPrice"));
        model.addAttribute("giftBarcodeDto", result.get("giftBarcodeDto"));

        return "hmy/giftOrderCompletePage";
    }

    @RequestMapping("userOrderListPage")
    public String userOrderListPage(){

        return "hmy/userOrderListPage";
    }

    @RequestMapping("userOrderDetailPage")
    public String userOrderDetailPage(){

        return "hmy/userOrderDetailPage";
    }


}
