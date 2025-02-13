package com.ja.kilometer.hmy.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ja.kilometer.hmy.dto.GiftLikeDto;
import com.ja.kilometer.hmy.dto.GiftReviewDto;
import com.ja.kilometer.hmy.service.GiftService;
import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.kdy.dto.UserDto;

import jakarta.servlet.http.HttpSession;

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

    @RequestMapping("cancleGiftOrder")
    public RestResponseDto cancleGiftOrder(@RequestParam("id") int id){
        RestResponseDto responseDto = new RestResponseDto();

        responseDto.setResult("success");

        giftService.cancleGiftOrder(id);

        return responseDto;
    }

    @RequestMapping("getSessionId")
    public RestResponseDto getSessionId(HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();

        responseDto.setResult("success");

        UserDto userInfo = (UserDto)session.getAttribute("userInfo");

        if (userInfo == null) {
            responseDto.setResult("fail");
            responseDto.setReason("로그인 되지 않았습니다.");
        } else {
            if (userInfo != null) {
                responseDto.add("id", userInfo.getId());
            }
        }

        return responseDto;
    }

    @RequestMapping("findByCategoryProduct")
    public RestResponseDto findByCategoryProduct(HttpSession session, @RequestParam("category_id") int id,  @RequestParam(value = "status" , required = false) String status) {
        RestResponseDto responseDto = new RestResponseDto();

        UserDto userInfo = (UserDto)session.getAttribute("userInfo");
        int userId = 0;
        if(session.getAttribute("userInfo") != null){
            
            userId = userInfo.getId();
        }


        List<Map<String, Object>> gifts = giftService.findByCategoryProductList(id, status, userId);
        
        responseDto.setResult("success");
        responseDto.add("findByCategoryProduct", gifts);


        return responseDto;
    }

    @RequestMapping("findOrderListByCategory")
    public RestResponseDto findOrderListByCategory(@RequestParam("category_id") int id,  @RequestParam(value = "status" , required = false) String status){
        RestResponseDto responseDto = new RestResponseDto();

        List<Map<String, Object>> orderList = giftService.giftOrderList(id, status);
        
        responseDto.setResult("success");
        responseDto.add("findOrderListByCategory", orderList);

        return responseDto;
    }

    public RestResponseDto checkQuantity(@RequestParam("id") int productId, @RequestParam("order_quantity") int orderQuantity) {
        RestResponseDto responseDto = new RestResponseDto();
    
        // 재고 확인
        int availableQuantity = giftService.checkQuantity(productId);
    
        // 재고가 부족하면 실패 응답
        if (availableQuantity < orderQuantity) {
            responseDto.setResult("error");
            responseDto.setMessage("재고가 부족합니다.");
        } else {
            responseDto.setResult("success");
        }
    
        return responseDto;
    }

    @RequestMapping("productDetail")
    public RestResponseDto productDetail(@RequestParam("id") int id){
        RestResponseDto responseDto = new RestResponseDto();
        
        responseDto.add("productDetail",  giftService.findGiftProduct(id));
        responseDto.add("count", giftService.totalOrdersByProduct(id));
        return responseDto;
    }

    @RequestMapping("findOrderById")
    public RestResponseDto findOrderById(@RequestParam("id") int id){
        RestResponseDto responseDto = new RestResponseDto();
        
        Map<String, Object> map = giftService.findOrderById(id);

        responseDto.setResult("succuss");
        responseDto.add("findOrderById", map);

        return responseDto;
    }

    @RequestMapping("findByUserOrder")
    public RestResponseDto findByUserOrder(@RequestParam("user_id") int user_id){
        RestResponseDto responseDto = new RestResponseDto();

        List<Map<String, Object>> userOrder = giftService.findByUserOrder(user_id);

        responseDto.setResult("success");
        responseDto.add("findByUserOrder", userOrder);

        return responseDto;
    }

    @RequestMapping("requestCancleByOrder")
    public RestResponseDto requestCancleByOrder(@RequestParam("id") int id, @RequestParam("user_id") int user_id){
        RestResponseDto responseDto = new RestResponseDto();

        responseDto.setResult("success");

        giftService.requestCancleByOrder(id, user_id);

        return responseDto;
    }

    @RequestMapping("writeReview")
    public RestResponseDto writeRiview(GiftReviewDto giftReviewDto){
        RestResponseDto responseDto = new RestResponseDto();

        responseDto.setResult("success");

        giftService.writeReview(giftReviewDto);

        return responseDto;
    }

    @RequestMapping("findReviewByProductId")
    public RestResponseDto findReviewByProductId(@RequestParam("product_id") int product_id){
        RestResponseDto responseDto = new RestResponseDto();

        List<Map<String, Object>> findReviewByProductId = giftService.findReviewByProductId(product_id);

        responseDto.setResult("success");
        responseDto.add("findReviewByProductId", findReviewByProductId);

        return responseDto;
    }

    @RequestMapping("createLike")
    public RestResponseDto createLike(GiftLikeDto giftLikeDto){
        RestResponseDto responseDto = new RestResponseDto();

        responseDto.setResult("success");

        giftService.createLike(giftLikeDto);

        return responseDto;
    }

    @RequestMapping("deleteLike")
    public RestResponseDto deleteLike(GiftLikeDto giftLikeDto){
        RestResponseDto responseDto = new RestResponseDto();

        responseDto.setResult("success");

        giftService.deleteLike(giftLikeDto);

        return responseDto;
    }

    @RequestMapping("isLiked")
    public RestResponseDto isLiked(GiftLikeDto giftLikeDto){
        RestResponseDto responseDto = new RestResponseDto();

        responseDto.setResult("succuss");
        responseDto.add("isLiked", giftService.getMyLikeCount(giftLikeDto));

        return responseDto;
    }

    @RequestMapping("getTotalLikeCount")
    public RestResponseDto getTotalLikeCount(@RequestParam("product_id") int product_id){
        RestResponseDto responseDto = new RestResponseDto();

        responseDto.setResult("success");
        responseDto.add("totalCount", giftService.getTotalLikeCount(product_id));

        return responseDto;
    }

    @RequestMapping("searchProducts")
    public RestResponseDto searchProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String brand) {

        RestResponseDto responseDto = new RestResponseDto();
        List<Map<String, Object>> products = giftService.searchProducts(name, brand);

        responseDto.setResult("success");
        responseDto.add("products", products);

        return responseDto;
    }

    @RequestMapping("listCreateLike")
    public RestResponseDto listCreateLike(GiftLikeDto giftLikeDto){
        RestResponseDto responseDto = new RestResponseDto();

        responseDto.setResult("success");
        giftService.createLike(giftLikeDto);

        return responseDto;
    }

    @RequestMapping("listDeleteLike")
    public RestResponseDto listDeleteLike(GiftLikeDto giftLikeDto){
        RestResponseDto responseDto = new RestResponseDto();

        responseDto.setResult("success");

        giftService.deleteLike(giftLikeDto);

        return responseDto;
    }

    public RestResponseDto listIsLiked(GiftLikeDto giftLikeDto){
        RestResponseDto responseDto = new RestResponseDto();

        responseDto.setResult("success");

        responseDto.add("listIsLiked", giftService.getMyLikeCount(giftLikeDto));

        return responseDto;
    }

    

}
