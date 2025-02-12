package com.ja.kilometer.psh.controller;

import java.io.File;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping; 
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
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

    /** 관리자 홈(카페 정보 + 요금제 목록) */
    @RequestMapping("adminCafeInfoPage")
    public String adminCafeInfoPage(HttpSession session, Model model) {
        StudyCafeAdminDto studyCafeAdminDto = (StudyCafeAdminDto) session.getAttribute("studyCafeAdminInfo");
        if (studyCafeAdminDto == null) {
            return "redirect:/cafe/loginPage";
        }

        // 카페/관리자 정보
        Map<String, Object> adminInfo = adminService.getCafeAndAdminInfo(studyCafeAdminDto.getId());
        // 요금제 목록
        List<StudyCafeProductDto> productList = adminService.getProducts(studyCafeAdminDto.getId());

        model.addAttribute("adminInfo", adminInfo);
        model.addAttribute("productList", productList);

        return "psh/adminCafeInfoPage";
    }

    @RequestMapping("totalSalesPage")
    public String totalSalesPage() {
        return "psh/totalSalesPage";
    }

    @RequestMapping("dailySalesPage")
    public String dailySalesPage() {
        return "psh/dailySalesPage";
    }

    @RequestMapping("userManagementPage")
    public String userManagementPage() {
        return "psh/userManagementPage";
    }

    /** 전체 카페 리스트 */
    @RequestMapping("cafeListPage")
    public String cafeListPage(Model model) {
        List<Map<String, Object>> cafeList = adminService.getAllCafes();
        model.addAttribute("cafeList", cafeList);
        return "psh/cafeListPage";
    }

    /** 특정 카페 상세 보기 */
    @RequestMapping("viewCafeDetailPage/{id}")
    public String viewCafeDetailPage(@PathVariable("id") int id, Model model, HttpSession session) {
        Map<String, Object> cafeInfo = adminService.getCafeAndAdminInfo(id);
        List<StudyCafeProductDto> productList = adminService.getProducts(id);
        Double ratingAvg = adminService.getAverageRatingByCafeId(id);
        int reviewCount = adminService.getReviewCountByCafeId(id);
        List<Map<String, Object>> reviewList = adminService.getReviewsByCafeId(id);

        model.addAttribute("cafeInfo", cafeInfo);
        model.addAttribute("productList", productList);
        model.addAttribute("ilminRoomList", reservationService.studyRoomList(id));
        model.addAttribute("reviewCount", reviewCount);
        model.addAttribute("ratingAvg", ratingAvg);
        model.addAttribute("reviewList", reviewList);

        return "psh/viewCafeDetailPage";
    }

    /** 전체 리뷰 보기 */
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

    /** 결제 페이지 */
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

    /** 결제 진행 */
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

    /** 관리자 정보 변경 페이지 */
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


    /** 관리자 정보 업데이트 */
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

        // 1. 메인 이미지
        String main_image_path = null;
        if (main_image != null && !main_image.isEmpty()) {
            main_image_path = saveFile(main_image, "main");
        }

        // 2. 상세 이미지들
        List<String> detail_image_paths = new ArrayList<>();
        if (detail_images != null) {
            for (MultipartFile detail_image : detail_images) {
                if (!detail_image.isEmpty()) {
                    String detail_image_path = saveFile(detail_image, "detail");
                    detail_image_paths.add(detail_image_path);
                }
            }
        }

        // 3. 주소 분리 로직 개선
        //    만약 주소가 4개 토큰 이상인 경우, 4번째 이후를 전부 detail_address로 합치도록 변경
        String[] address_parts = address.split("\\s+");
        String city = address_parts.length > 0 ? address_parts[0] : "";
        String district = address_parts.length > 1 ? address_parts[1] : "";
        String neighborhood = address_parts.length > 2 ? address_parts[2] : "";
        String detail_address = "";
        if (address_parts.length > 3) {
            // index 3부터 끝까지를 합쳐 detail_address에 저장
            detail_address = String.join(" ", Arrays.copyOfRange(address_parts, 3, address_parts.length));
        }

        // 4. DB 업데이트
        adminService.updateCafeInfo(
            studyCafeAdminDto.getId(),
            cafe_name,
            contact,
            city,
            district,
            neighborhood,
            detail_address,
            main_image_path // 예: "/images/main/xxxx.jpg"
        );

        // 상세 이미지 DB 저장
        adminService.saveDetailImages(studyCafeAdminDto.getId(), detail_image_paths);

        // 수정 후 이동할 페이지 (필요에 따라 경로 변경)
        return "redirect:/cafe/adminCafeInfoPage";
    }

    /* =====================
       요금제 CRUD
     ===================== */

    // 등록
    @PostMapping("/admin/addProduct")
    public String addProduct(HttpSession session, StudyCafeProductDto params) {
        StudyCafeAdminDto studyCafeAdminDto = (StudyCafeAdminDto) session.getAttribute("studyCafeAdminInfo");
        if (studyCafeAdminDto == null) {
            return "redirect:/cafe/loginPage";
        }
        params.setStudy_cafe_id(studyCafeAdminDto.getStudy_cafe_id());
        adminService.insertProduct(params);

        return "redirect:/cafe/adminCafeInfoPage";
    }

    // 수정
    @PostMapping("/admin/updateProduct")
    public String updateProduct(StudyCafeProductDto params) {
        adminService.updateProduct(params);
        return "redirect:/cafe/adminCafeInfoPage";
    }

    // 삭제
    @PostMapping("/admin/deleteProduct")
    public String deleteProduct(@RequestParam("productId") int productId) {
        adminService.deleteProduct(productId);
        return "redirect:/cafe/adminCafeInfoPage";
    }

    // 단건 조회 
    @GetMapping("/admin/getProduct/{productId}")
    @ResponseBody
    public StudyCafeProductDto getProduct(@PathVariable("productId") int productId) {
        return adminService.getProductById(productId);
    }

    /* =====================
       파일 저장 메서드
     ===================== */
     private String saveFile(MultipartFile file, String type) {
        try {
            String osName = System.getProperty("os.name").toLowerCase();
            String basePath;
    
            if (osName.contains("win")) {
                basePath = "C:/kilometerImage/";
            } else if (osName.contains("mac")) {
                basePath = "/Users/test/kilometerImage/";
            } else if (osName.contains("linux")) {
                basePath = "/kilometerImage/";
            } else {
                basePath = "/Users/psh/uploads/";
            }
    
            String uploadDir = basePath + type + "/";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                System.out.println("📂 저장 폴더가 존재하지 않아 생성합니다: " + uploadDir);
                boolean isCreated = dir.mkdirs();
                System.out.println("📂 폴더 생성 성공 여부: " + isCreated);
            }
    
            // 원본 파일 이름
            String originalFileName = file.getOriginalFilename();
            if (originalFileName == null) {
                originalFileName = "unknown";
            }
    
            // 안전한 파일 이름 변환
            String safeFileName = UUID.randomUUID().toString() + "_"
                    + Normalizer.normalize(originalFileName, Normalizer.Form.NFD)
                                .replaceAll("[^\\p{ASCII}]", "")
                                .replaceAll("\\s+", "_");
    
            File dest = new File(uploadDir + safeFileName);
            file.transferTo(dest);
    
            System.out.println("✅ 파일이 저장되었습니다: " + dest.getAbsolutePath());
    
            return "/images/" + type + "/" + safeFileName;
    
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}