package com.ja.kilometer.psh.controller;

import java.io.File;
import java.nio.charset.StandardCharsets;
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

import com.ja.kilometer.psh.dto.StudyCafeAdminDto;
import com.ja.kilometer.psh.service.AdminService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("cafe")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @RequestMapping("loginPage")
    public String loginPage() {
        return "psh/loginPage";
    }

    @RequestMapping("roomPage")
    public String roomPage() {
        return "psh/roomPage";
    }

    @RequestMapping("viewCafeInfoPage")
    public String viewCafeInfoPage(HttpSession session, Model model) {
        StudyCafeAdminDto studyCafeAdminDto = (StudyCafeAdminDto) session.getAttribute("studyCafeAdminInfo");

        if (studyCafeAdminDto == null) {
            return "redirect:/cafe/loginPage";
        }

        Map<String, Object> adminInfo = adminService.getCafeAndAdminInfo(studyCafeAdminDto.getId());
        model.addAttribute("adminInfo", adminInfo);

        return "psh/viewCafeInfoPage";
    }

    @RequestMapping("adminChangeInfoPage")
    public String adminChangeInfoPage(HttpSession session, Model model) {
        StudyCafeAdminDto studyCafeAdminDto = (StudyCafeAdminDto) session.getAttribute("studyCafeAdminInfo");

        if (studyCafeAdminDto == null) {
            return "redirect:/cafe/loginPage";
        }

        Map<String, Object> adminInfo = adminService.getCafeAndAdminInfo(studyCafeAdminDto.getId());
        model.addAttribute("adminInfo", adminInfo);

        return "psh/adminChangeInfoPage";
    }

    @RequestMapping("cafeListPage")
    public String cafeListPage(Model model) {
        List<Map<String, Object>> cafeList = adminService.getAllCafes();
        model.addAttribute("cafeList", cafeList);
        return "psh/cafeListPage";
    }

    @RequestMapping("viewCafeDetailPage/{id}")
    public String viewCafeDetailPage(@PathVariable("id") int id, Model model) {
        Map<String, Object> cafeInfo = adminService.getCafeAndAdminInfo(id);
        model.addAttribute("cafeInfo", cafeInfo);
        return "psh/viewCafeDetailPage";
    }

    @PostMapping("/admin/updateInfo")
    public String updateInfo(
        @RequestParam("cafeName") String cafeName,
        @RequestParam("contact") String contact,
        @RequestParam("address") String address,
        @RequestParam("mainImage") MultipartFile mainImage,
        @RequestParam("detailImages") MultipartFile[] detailImages,
        HttpSession session
    ) {
        StudyCafeAdminDto studyCafeAdminDto = (StudyCafeAdminDto) session.getAttribute("studyCafeAdminInfo");
        if (studyCafeAdminDto == null) {
            return "redirect:/cafe/loginPage";
        }

        // 1. 메인 이미지 저장
        String mainImagePath = saveFile(mainImage, "main");

        // 2. 상세 이미지 저장
        List<String> detailImagePaths = new ArrayList<>();
        for (MultipartFile detailImage : detailImages) {
            if (!detailImage.isEmpty()) {
                String detailImagePath = saveFile(detailImage, "detail");
                detailImagePaths.add(detailImagePath);
            }
        }

        // 3. 주소 분리
        String[] addressParts = address.split(" ");
        String city = addressParts[0];
        String district = addressParts[1];
        String neighborhood = addressParts[2];
        String detailAddress = addressParts.length > 3 ? addressParts[3] : "";

        // 4. 저장한 경로를 DB에 저장
        adminService.updateCafeInfo(studyCafeAdminDto.getId(), cafeName, contact, city, district, neighborhood, detailAddress, mainImagePath);
        adminService.saveDetailImages(studyCafeAdminDto.getId(), detailImagePaths);

        return "redirect:/cafe/viewCafeInfoPage";
    }

    // 파일을 저장하는 메서드
    private String saveFile(MultipartFile file, String type) {
        try {
            String uploadDir = "/Users/psh/uploads/" + type + "/";

            // 디렉토리가 없으면 생성
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 파일 이름을 안전한 형식으로 변환
            String originalFileName = file.getOriginalFilename();
            String safeFileName = UUID.randomUUID().toString() + "_" + Normalizer.normalize(originalFileName, Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", "").replaceAll("\\s+", "_");

            // 파일 저장
            File dest = new File(uploadDir + safeFileName);
            file.transferTo(dest); // 이 줄이 파일을 지정된 경로에 저장합니다.

            return "/uploads/" + type + "/" + safeFileName;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
