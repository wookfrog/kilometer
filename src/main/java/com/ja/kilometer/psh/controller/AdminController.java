package com.ja.kilometer.psh.controller;

import java.io.File;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kim.service.ReservationService;
import com.ja.kilometer.psh.dto.StudyCafeAdminDto;
import com.ja.kilometer.psh.dto.StudyCafeProductDto;
import com.ja.kilometer.psh.service.AdminService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("cafe")
public class AdminController {

    @Autowired
    private AdminService adminService;
    @Autowired
    private ReservationService reservationService;

    @RequestMapping("loginPage")
    public String loginPage() {
        return "psh/loginPage";
    }

    @RequestMapping("roomPage")
    public String roomPage() {
        return "psh/roomPage";
    }

    @RequestMapping("adminCafeInfoPage")
    public String adminCafeInfoPage(HttpSession session, Model model) {
        StudyCafeAdminDto studyCafeAdminDto = (StudyCafeAdminDto) session.getAttribute("studyCafeAdminInfo");

        if (studyCafeAdminDto == null) {
            return "redirect:/cafe/loginPage";
        }

        Map<String, Object> adminInfo = adminService.getCafeAndAdminInfo(studyCafeAdminDto.getId());
        List<StudyCafeProductDto> productList = adminService.getProducts(studyCafeAdminDto.getId());

        model.addAttribute("adminInfo", adminInfo);
        model.addAttribute("productList", productList);

        return "psh/adminCafeInfoPage";
    }

    @RequestMapping("cafeListPage")
    public String cafeListPage(Model model) {
        List<Map<String, Object>> cafeList = adminService.getAllCafes();
        model.addAttribute("cafeList", cafeList);
        return "psh/cafeListPage";
    }

    @RequestMapping("viewCafeDetailPage/{id}")
    public String viewCafeDetailPage(@PathVariable("id") int id, Model model, HttpSession session) {
        Map<String, Object> cafeInfo = adminService.getCafeAndAdminInfo(id);
        List<StudyCafeProductDto> productList = adminService.getProducts(id);
        Double ratingAvg = adminService.getAverageRatingByCafeId(id);
        int reviewCount = adminService.getReviewCountByCafeId(id);
        List<Map<String, Object>> reviewList = adminService.getReviewsByCafeId(id);

        // model.addAttribute("roomList", reservationService.studyRoomUserList(id));
        model.addAttribute("cafeInfo", cafeInfo);
        model.addAttribute("productList", productList);
        model.addAttribute("ilminRoomList", reservationService.studyRoomList(id));
        model.addAttribute("reviewCount", reviewCount);
        model.addAttribute("ratingAvg", ratingAvg);
        model.addAttribute("reviewList", reviewList);

        return "psh/viewCafeDetailPage";
    }

    @RequestMapping("allReviewsPage/{study_cafe_id}")
    public String allReviewsPage(@PathVariable("study_cafe_id") int study_cafe_id, Model model) {
        List<Map<String, Object>> reviewList = adminService.getReviewsByCafeId(study_cafe_id);
        Double ratingAvg = adminService.getAverageRatingByCafeId(study_cafe_id);
        int reviewCount = adminService.getReviewCountByCafeId(study_cafe_id);

        model.addAttribute("reviewCount", reviewCount);
        model.addAttribute("ratingAvg", ratingAvg);
        model.addAttribute("reviewList", reviewList);
        return "psh/allReviewsPage";
    }

    @RequestMapping("paymentPage/{productId}")
    public String paymentPage(@PathVariable("productId") int productId, Model model, HttpSession session) {
        Map<String, Object> productAndCafeInfo = adminService.getProductAndCafeInfoByProductId(productId);
        StudyCafeProductDto product = adminService.getProductById(productId);
        UserDto userInfo = (UserDto) session.getAttribute("userInfo");

        model.addAttribute("productName", product.getProduct_description());
        model.addAttribute("productPrice", product.getProduct_price());
        model.addAttribute("productId", productId);
        model.addAttribute("productAndCafeInfo", productAndCafeInfo);
        model.addAttribute("userInfo", userInfo);
        return "psh/paymentPage";
    }

    @RequestMapping("purchaseProduct/{productId}")
    public String purchaseProduct(@PathVariable("productId") int productId, Model model) {
        boolean success = adminService.purchaseProduct(productId);
        if (success) {
            model.addAttribute("message", "Purchase successful!");
        } else {
            model.addAttribute("message", "Purchase failed. No available slots.");
        }
        return "redirect:/cafe/paymentPage/" + productId;
    }

    @PostMapping("/admin/updateInfo")
    public String updateInfo(
        @RequestParam("cafe_name") String cafe_name,
        @RequestParam("contact") String contact,
        @RequestParam("address") String address,
        @RequestParam("main_image") MultipartFile main_image,
        @RequestParam("detail_images") MultipartFile[] detail_images,
        HttpSession session
    ) {
        StudyCafeAdminDto studyCafeAdminDto = (StudyCafeAdminDto) session.getAttribute("studyCafeAdminInfo");
        if (studyCafeAdminDto == null) {
            return "redirect:/cafe/loginPage";
        }

        // 1. 메인 이미지 저장
        String main_image_path = saveFile(main_image, "main");

        // 2. 상세 이미지 저장
        List<String> detail_image_paths = new ArrayList<>();
        for (MultipartFile detail_image : detail_images) {
            if (!detail_image.isEmpty()) {
                String detail_image_path = saveFile(detail_image, "detail");
                detail_image_paths.add(detail_image_path);
            }
        }

        // 3. 주소 분리
        String[] address_parts = address.split(" ");
        String city = address_parts[0];
        String district = address_parts[1];
        String neighborhood = address_parts[2];
        String detail_address = address_parts.length > 3 ? address_parts[3] : "";

        // 4. 저장한 경로를 DB에 저장
        adminService.updateCafeInfo(studyCafeAdminDto.getId(), cafe_name, contact, city, district, neighborhood, detail_address, main_image_path);
        adminService.saveDetailImages(studyCafeAdminDto.getId(), detail_image_paths);

        return "redirect:/cafe/viewCafeInfoPage";
    }

    // 파일저장 메서드
    private String saveFile(MultipartFile file, String type) {
        try {
            String uploadDir = "/Users/psh/uploads/" + type + "/";

            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 파일 이름 변환
            String originalFileName = file.getOriginalFilename();
            String safeFileName = UUID.randomUUID().toString() + "_" + Normalizer.normalize(originalFileName, Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", "").replaceAll("\\s+", "_");

            // 파일 저장
            File dest = new File(uploadDir + safeFileName);
            file.transferTo(dest); 

            return "/uploads/" + type + "/" + safeFileName;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}
