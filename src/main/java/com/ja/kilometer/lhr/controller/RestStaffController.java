package com.ja.kilometer.lhr.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ja.kilometer.home.service.HomeService;
import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.kdy.dto.AttendanceLogDto;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.lhr.dto.KiloTalkCommentDto;
import com.ja.kilometer.lhr.dto.KiloTalkLikeDto;
import com.ja.kilometer.lhr.dto.StaffDto;
import com.ja.kilometer.lhr.dto.UserKiloTalkDto;
import com.ja.kilometer.lhr.service.StaffService;
import com.ja.kilometer.psh.dto.StudyCafeAdminDto;
import com.ja.kilometer.psh.dto.StudyCafeDto;
import com.ja.kilometer.util.AppUtil;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("api/staff")
public class RestStaffController {

    @Autowired
    HomeService homeService;
    @Autowired
    StaffService staffService;

    // 테스트 용 로그인 체크
    @RequestMapping("userLogin")
    public RestResponseDto userLogin(UserDto params,HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = staffService.getUserInfo(params);
        if(userInfo != null){
            responseDto.add("userDto", userInfo);  
            session.setAttribute("userInfo", userInfo);
        }
        
        return responseDto;
    }

    @RequestMapping("userInfo")
    public RestResponseDto userInfo(HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = getSessionUserInfo(session);
        
        if(userInfo == null){
            responseDto.setResult("fail");
            responseDto.setMessage("로그인이 필요합니다.");
            return responseDto;
        }
        userInfo.setPassword("");
        userInfo.setAccount_name("");
        responseDto.add("userInfo", userInfo);
        return responseDto;
    }

    @RequestMapping("getUserInfo")
    public RestResponseDto getUserInfo(HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = (UserDto)session.getAttribute("userInfo");
        
        if(userInfo != null){
            userInfo.setAccount_name(null);
            userInfo.setPassword(null);
            responseDto.add("userInfo",homeService.userInfoFindById(userInfo.getId()));
            responseDto.add("kiloReport", homeService.getKiloReportInfo(userInfo.getId()));
        }

        return responseDto;
    }
    
    @RequestMapping("studyCafeLogin")
    public RestResponseDto studyCafeLogin(StudyCafeAdminDto params, HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();
        StudyCafeAdminDto studyCafeAdminDto = staffService.getStudyUserInfo(params);
        
        if(studyCafeAdminDto != null){
            session.setAttribute("studyCafeAdminInfo", studyCafeAdminDto);
            responseDto.add("studyCafeAdminDto", studyCafeAdminDto);
        }   
        
        return responseDto;
    }
    @RequestMapping("login")
    public RestResponseDto login(StaffDto params, HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();
        Map<String,Object> map = staffService.getStaffInfo(params);
        if(map != null ){
            session.setAttribute("staffInfo", map);
            responseDto.add("staffInfo", map);
            responseDto.setResult("success");
        }else{
            responseDto.setResult("fail");
        }
        return responseDto;
    }

    /**
     * 닉네임 체크
     * @param nickname
     * @return
     */
    @RequestMapping("nicknameCheck")
    public RestResponseDto nicknameCheck(@RequestParam("nickname")String nickname){
        RestResponseDto responseDto = new RestResponseDto();
        boolean isNickname = homeService.isNickname(nickname);

        if(isNickname == true){
            responseDto.setResult("success");
            responseDto.setReason("사용할 수 있는 닉네임이에요.");
        }else{
            responseDto.setResult("fail");
            responseDto.setReason("사용할 수 없는 닉네임이에요.");
        }

        return responseDto;
    }

    /**
     * 닉네임 업데이트
     * @param nickname
     * @return
     */
    @RequestMapping("updateNickname")
    public RestResponseDto updateNickname(HttpSession session, @RequestParam("nickname")String nickname){
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = getSessionUserInfo(session);
        homeService.updateNickname(userInfo.getId(), nickname);
        responseDto.setResult("success");
        responseDto.setMessage("닉네임이 변경 되었습니다.");
        return responseDto;
    }
    
    /**
     * 스태프 메인화면 대쉬보드
     * @return
     */
    @GetMapping("getDashBoard")
    public RestResponseDto getDashBoard(){
        RestResponseDto responseDto = new RestResponseDto();
        List<Map<String,Object>> list = staffService.getStoresByRegio();
        responseDto.add("usersCount", staffService.getUsersCount());
        responseDto.add("storesCount", staffService.getStoresCount());
        responseDto.add("regiolist", list);
        responseDto.setResult("success");

        return responseDto;
    }

    /**
     * 유효한 스터디 카페 결제 정보 가져오기
     * @param session
     * @return
     */
    @GetMapping("valid-cafe")
    public RestResponseDto getValidCafe(HttpSession session ){
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = (UserDto)session.getAttribute("userInfo");

        List<StudyCafeDto> list = homeService.findValidStudyCafesByUserId(userInfo.getId());

        if(list.size() > 0 ){
            responseDto.add("cafeInfo", list);
            responseDto.setReason("cafeDto is not null");
            responseDto.setMessage("유효한 스터디 카페 결제 정보가 있습니다.");
            responseDto.setResult("success"); 
        }else{
            responseDto.setResult("fail");
            responseDto.setReason("cafeDto is null");
            responseDto.setMessage("유효한 스터디 카페 결제 정보가  없습니다.");
        }

        return responseDto;
    }

    /**
     * 체크인 등록 
     * @param session
     * @param studyCafeId
     * @return
     */
    @PostMapping("checkin")
    public RestResponseDto checkin(HttpSession session, @RequestParam("studyCafeId") int studyCafeId){
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = (UserDto)session.getAttribute("userInfo");

        homeService.registerCheckIn(userInfo.getId(), studyCafeId);

        return responseDto;
    }

    /**
     * 체크인 기록 확인
     * @param session
     * @return
     */
    @GetMapping("isCheckIn")
    public RestResponseDto isCheckIn(HttpSession session){
        RestResponseDto respnoseDto = new RestResponseDto();
        UserDto userInfo = (UserDto)session.getAttribute("userInfo");
        AttendanceLogDto attendanceLogDto = homeService.ischeckIn(userInfo.getId());
        
        if(attendanceLogDto != null){
            respnoseDto.add("isCheckIn", attendanceLogDto);
            respnoseDto.setResult("success");
            respnoseDto.setReason("data ok");
            respnoseDto.setMessage("입실기록이 있습니다.");
        }else{
            respnoseDto.setResult("fail");
            respnoseDto.setReason("data null");
            respnoseDto.setMessage("입실기록이 없습니다.");
        }

        return respnoseDto;
    }

    /**
     * 체크아웃 (퇴실 체크) 
     * @param session
     * @param exitTime
     * @return
     */
    @PutMapping("checkOut")
    public RestResponseDto checkOut(HttpSession session, 
                                    @RequestParam("exitTime")double exitTime, 
                                    @RequestParam("point")int point){
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = getSessionUserInfo(session);
        int result = homeService.exitTimeUpdate(userInfo.getId(),exitTime);
        homeService.createPoint(userInfo.getId(), point);
        if(result == 1){
            responseDto.setResult("success");
            responseDto.setMessage("퇴실완료");
        }else{
            responseDto.setResult("fail");
            responseDto.setMessage("퇴실실패");
        }

        return responseDto;
    }

    /**
     * 체크인 리스트 가져오기
     * @param session
     * @return
     */
    @GetMapping("getCheckinList")
    public RestResponseDto getCheckinInfo(HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = getSessionUserInfo(session);
        responseDto.add("checkinInfo", homeService.getCheckinList(userInfo.getId()));
        responseDto.setResult("success");
        return responseDto;
    }
    
    /**
     * 현재 포인트 누적포인트 가져오기기
     * @param session
     * @return
     */
    @GetMapping("getPoint")
    public RestResponseDto getPoint(HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = getSessionUserInfo(session);
        responseDto.add("point", homeService.getPointUserId(userInfo.getId()));
        responseDto.setResult("success");
        return responseDto;
    }

    /**
     * 포인트 내역 리스트
     * @param session
     * @return
     */
    @GetMapping("getPointList")
    public RestResponseDto getPointList(HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = getSessionUserInfo(session);
        responseDto.add("point", homeService.getPointListUserId(userInfo.getId()));
        responseDto.setResult("success");
        return responseDto;
    }

    /**
     * 댓글 등록
     * @param session
     * @param postId
     * @param comment
     * @return
     */
    @RequestMapping("registerComment")
    public RestResponseDto registerComment(HttpSession session, KiloTalkCommentDto params) {
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = getSessionUserInfo(session);
        
        
        if (userInfo != null) {
            params.setUser_id(userInfo.getId());
            boolean result = homeService.createComment(params);

            if (result) {
                responseDto.setResult("success");
                responseDto.setMessage("댓글이 등록되었습니다.");
            } else {
                responseDto.setResult("fail");
                responseDto.setMessage("댓글 등록에 실패했습니다.");
            }
        } else {
            responseDto.setResult("fail");
            responseDto.setMessage("로그인이 필요합니다.");
        }

        return responseDto;
    }
    
    /**
     * 댓글 리스트
     * @param postId
     * @return
     */
    @RequestMapping("getCommentList")
    public RestResponseDto getCommentList(@RequestParam("id") int postId) {
        RestResponseDto responseDto = new RestResponseDto();

        List<Map<String, Object>> comments = homeService.getCommenList(postId);
        if (comments != null && !comments.isEmpty()) {
            responseDto.add("comments", comments);
            responseDto.setResult("success");
        } else {
            responseDto.setResult("fail");
            responseDto.setMessage("No comments found for the given post ID.");
        }
        return responseDto;
    }

    /**
     * 킬로톡 게시글 등록
     * @param session
     * @param title
     * @param content
     * @param img
     * @return
     */
    @RequestMapping("registerKiloTalk")
    public RestResponseDto registerKiloTalk(
                                    HttpSession session, 
                                    @RequestParam("title") String title,
                                    @RequestParam("content") String content,
                                    @RequestParam(value = "img", required = false) MultipartFile img){
        RestResponseDto responseDto = new RestResponseDto();
        UserKiloTalkDto kiloTalk = new UserKiloTalkDto();

        UserDto userInfo = getSessionUserInfo(session);

        if(userInfo == null){
            responseDto.setResult("fail");
            return responseDto;
        }

        if(!img.isEmpty()){
            String image = AppUtil.saveImage(img);
            kiloTalk.setImage(image);
        }

        kiloTalk.setTitle(title);
        kiloTalk.setContent(content);
        kiloTalk.setUser_id(userInfo.getId());

        boolean result = homeService.createKiloTalk(kiloTalk);
        if(result){
            responseDto.setResult("success");
        }else{
            responseDto.setResult("fail");
        }

        return responseDto;
    }
    
    @RequestMapping("removeKiloTalk")
    public RestResponseDto removeKiloTalk(
                                            HttpSession session, 
                                            @RequestParam("id") int postId,
                                            @RequestParam("userId")int userId) {
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = getSessionUserInfo(session);

        if (userInfo == null) {
            responseDto.setResult("fail");
            responseDto.setMessage("로그인이 필요합니다.");
            return responseDto;
        }
        
        if(userInfo.getId() != userId){
            responseDto.setResult("fail");
            responseDto.setMessage("작성자가 아닙니다.");
            return responseDto;

        }
        boolean result = homeService.deleteKiloTalk(postId);
        
        if (result) {
            responseDto.setResult("success");
            responseDto.setMessage("게시글이 삭제되었습니다.");
        } else {
            responseDto.setResult("fail");
            responseDto.setMessage("게시글 삭제에 실패했습니다.");
        }

        return responseDto;
    }
    
    @RequestMapping("removeComment")
    public RestResponseDto removeComment(HttpSession session, @RequestParam("id")int id){
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = getSessionUserInfo(session);
        if(userInfo == null){
            responseDto.setResult("fail");
            responseDto.setMessage("로그인이 필요합니다.");
        }
        homeService.removeComment(id);
        responseDto.setReason("success");
        responseDto.setMessage("삭제 성공");
        return responseDto;
    }
    
    @RequestMapping("like")
    public RestResponseDto like(HttpSession session,
                                @RequestParam("kiloTalkId")int kiloTalkId,
                                @RequestParam("talkLike")int talkLike){
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = getSessionUserInfo(session);
        if(userInfo == null){
            responseDto.setResult("fail");
            responseDto.setMessage("로그인이 필요합니다.");
        }
        KiloTalkLikeDto kiloTalkLike = new KiloTalkLikeDto();
        kiloTalkLike.setUser_id(userInfo.getId());
        kiloTalkLike.setKilo_talk_id(kiloTalkId);
        kiloTalkLike.setTalk_like(talkLike);
        int result = homeService.likePorcess(kiloTalkLike);
        
        if(result == 0){
            responseDto.setResult("fail");
            responseDto.setMessage("프로세스 실행이 실패했습니다.");
            return responseDto;
        }
        responseDto.setResult("success");
        responseDto.setMessage("프로세스 실행이 성공했습니다.");
        return responseDto;
    }
    
    @RequestMapping("getKiloLikeInfo")
    public RestResponseDto getKiloLikeInfo(HttpSession session,@RequestParam("id")int id){
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = getSessionUserInfo(session);
        if(userInfo == null){
            responseDto.setResult("fail");
            responseDto.setMessage("로그인이 필요합니다.");
        }
        KiloTalkLikeDto kiloTalkLike = new KiloTalkLikeDto();
        kiloTalkLike.setUser_id(userInfo.getId());
        kiloTalkLike.setKilo_talk_id(id);
        responseDto.add("likeMap", homeService.getKiloTalkLikeCount(id));
        responseDto.add("userLike", homeService.getKiloTalkIsLike(kiloTalkLike));
        return responseDto;
    }
    
    
    private UserDto getSessionUserInfo(HttpSession session){
        return (UserDto)session.getAttribute("userInfo");
    }
}
