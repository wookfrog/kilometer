package com.ja.kilometer.home.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.home.mapper.HomeMapper;
import com.ja.kilometer.jwm.dto.ParentUserDto;
import com.ja.kilometer.kdy.dto.AttendanceLogDto;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kdy.dto.UserPointDto;
import com.ja.kilometer.lhr.dto.KiloTalkCommentDto;
import com.ja.kilometer.lhr.dto.KiloTalkLikeDto;
import com.ja.kilometer.lhr.dto.UserKiloTalkDto;
import com.ja.kilometer.psh.dto.StudyCafeDto;

@Service
public class HomeService {

    @Autowired
    HomeMapper homeMapper;
    
    
    public UserDto getUserInfo(String email){
        return homeMapper.findByEmailUser(email);
    }

    public ParentUserDto getParentUserInfo(String email){
        return homeMapper.findByEmailParent(email);
    }

    public UserDto userInfoFindById(int id){
        return homeMapper.findById(id);
    }

    // 유효한 스터디 카페 결제 정보 가져오기
    public List<StudyCafeDto> findValidStudyCafesByUserId(int userId){
    return homeMapper.findValidStudyCafesByUserId(userId);
    }

    /**
     * 닉네임 중복 확인
     * @param nickname
     * @return boolean
     */
    public boolean isNickname(String nickname){
        return homeMapper.isNickname(nickname) == 0 ? true : false;

    }

    /**
     * 닉네임 업데이트
     * @param userId
     * @param nickname
     */
    public void updateNickname(int userId, String nickname){
        homeMapper.updateNickname(userId, nickname);
    }
    
    /**
     * 포인트 추가
     * @param params
     */
    public void createPoint(int userId, int point){
        UserPointDto userPointDto = new UserPointDto();
        userPointDto.setUser_id(userId);
        userPointDto.setPlus_point(point);
        userPointDto.setType_id(1);
        homeMapper.createPoint(userPointDto);
    }

    /**
     * 체크인 등록 
     * @param userId
     * @param studyCafeId
     */
    public void registerCheckIn(int userId, int studyCafeId){
        homeMapper.registerCheckIn(userId, studyCafeId);
    }


    /**
     * 체크인 유무 확인
     * @param userId
     * @return
     */
    public AttendanceLogDto ischeckIn(int userId){
        return homeMapper.ischeckIn(userId);
    }   


    /**
     * 체크아웃 등록 업데이트
     * @param userId
     * @param exitTime
     * @return
     */
    public int exitTimeUpdate(int userId, double exitTime){
        AttendanceLogDto attendanceLogDto = homeMapper.ischeckIn(userId);
        System.out.println("퇴실 시간 >>>>> " + exitTime);
        homeMapper.totalTimeUpdate(userId,exitTime);
        UserDto userDto = homeMapper.findById(userId);
        double totalHours = userDto.getTotal_hours();
        int level = userDto.getLevel_id();

        if((totalHours < 500 && totalHours >= 50) && level != 2){
            homeMapper.updateLevel(userId, 2);
        }

        if((totalHours < 1500 && totalHours >= 500) && level != 3){
            homeMapper.updateLevel(userId, 3);
        }

        if(totalHours >= 1500 && level != 4){
            homeMapper.updateLevel(userId, 4);
        }

        return homeMapper.exitTimeUpdate(attendanceLogDto.getId(), exitTime);
    }

    /**
     * 킬로 리포트 유저 정보 가져오기
     * @param userId
     * @return
     */
    public Map<String,Object> getKiloReportInfo(int userId){
        Map<String,Object> map = new HashMap<>();
        map.put("yesterdayStudyTime", homeMapper.getYesterdayStudyTime(userId));
        map.put("weekStudyTime", homeMapper.getThisWeekStudyTime(userId));
        map.put("attendanceDatesThisMonth", homeMapper.getAttendanceDatesThisMonth(userId));
        map.put("averageStudyTimeLastWeek", homeMapper.getAverageStudyTimeLastWeek(userId));

        return map;
    }

    /**
     * 킬로 체크인 로그 가져오기
     * @param userId
     * @return
     */
    public List<Map<String,Object>> getCheckinList(int userId){
        List<Map<String,Object>> list = new ArrayList<>();
        List<AttendanceLogDto> attendanceLogDtos = homeMapper.getCheckinList(userId);
        
        for(AttendanceLogDto dto : attendanceLogDtos){
            Map<String, Object> map = new HashMap<>();

            int cafeId = dto.getStudy_cafe_id();
            StudyCafeDto cafeDto = homeMapper.getCafeInfo(cafeId);

            map.put("attendanceLog", dto);
            map.put("cafeInfo", cafeDto);

            list.add(map);
        }

        return list;
    }

    /**
     * 현재 포인트, 누적 포인트 가져오기
     * @param userId
     * @return
     */
    public UserPointDto getPointUserId(int userId) {
        return homeMapper.getPointByUserId(userId);
    }

    /**
     * 포인트 리스트 
     * @param userId
     * @return
     */
    public List<UserPointDto> getPointListUserId(int userId){
        return homeMapper.getPointListUserId(userId);
    }

    public boolean createKiloTalk(UserKiloTalkDto kiloTalk){
        return homeMapper.createKiloTalk(kiloTalk) > 0 ? true : false;
    }

    /**
     * 킬로토크 리스트
     * @return
     */
    public List<Map<String,Object>> getUserKiloTalks(){
        List<Map<String,Object>> list = new ArrayList<>();
        List<UserKiloTalkDto> kiloTalks = homeMapper.getKiloTalkList();
        
        for(UserKiloTalkDto kiloTalk : kiloTalks){
            Map<String,Object> map = new HashMap<>();
            int commentCount = homeMapper.commentCount(kiloTalk.getId());
            
            map.put("kiloTalk", kiloTalk);
            map.put("commetCount", commentCount);
            map.put("userDto",homeMapper.findById(kiloTalk.getUser_id()));
            map.put("likeCount", homeMapper.getKiloTalkLikeTotalCount(kiloTalk.getId()));
        
            list.add(map);
        }
        
        return list;
    }

    /**
     * 게시판 삭제
     * @param id
     * @return
     */
    public boolean deleteKiloTalk(int id){
        return homeMapper.removekiloTalk(id) > 0 ? true : false;
    }

    /**
     * 킬로토크 상세
     * @param id
     * @return
     */
    public Map<String,Object> getKiloTalkDetail(int id){
        Map<String, Object> map = new HashMap<>();
        UserKiloTalkDto kiloTalk = homeMapper.getKiloTalkDetail(id);
        map.put("talkDetail", kiloTalk);
        map.put("userDto",homeMapper.findById(kiloTalk.getUser_id()));
        
        return map;
    }

    /**
     * 조회수 증가
     * @param id
     */
    public void addReadCount(int id){
        homeMapper.addReadCount(id);
    }

    // 댓글 생성
    public boolean createComment(KiloTalkCommentDto comment){
        int result = homeMapper.createComment(comment);
        return result > 0 ? true : false;
    }

    // 댓글 삭제
    public void removeComment(int id){
        homeMapper.removeComment(id);
    }

    // 댓글 리스트 가져오기
    public List<Map<String,Object>> getCommenList(int id){
        List<Map<String,Object>> list = new ArrayList<>();
        List<KiloTalkCommentDto> comments = homeMapper.getCommentList(id);

        for(KiloTalkCommentDto comment : comments){
            Map<String,Object> map = new HashMap<>();
            int user_id = comment.getUser_id();
            UserDto userDto = homeMapper.findById(user_id);
            map.put("comment", comment);
            map.put("userDto",userDto);

            list.add(map);
        }

        return list;
    }
    // 내가 작성한 글 보기
    public List<Map<String,Object>> getMyKiloTalks(int userId){
        List<Map<String,Object>> list = new ArrayList<>();

        List<UserKiloTalkDto> kiloTalks = homeMapper.getKiloTalkListUserId(userId);


        if(!kiloTalks.isEmpty()){
            for(UserKiloTalkDto kiloTalk : kiloTalks){
                Map<String,Object> map = new HashMap<>();
                int commentCount = homeMapper.commentCount(kiloTalk.getId());
    
                map.put("kiloTalk", kiloTalk);
                map.put("commentCount", commentCount);
                map.put("userDto",homeMapper.findById(kiloTalk.getUser_id()));
                list.add(map);
            }
        }
            
        return list; 

    }

    // 내가 댓글 단 글 보기
    public List<Map<String,Object>> getMyCommentKiloTalks(int userId){
        List<Map<String,Object>> list = new ArrayList<>();

        List<UserKiloTalkDto> kiloTalks = homeMapper.getMyCommentKiloTalkList(userId);


        if(!kiloTalks.isEmpty()){
            for(UserKiloTalkDto kiloTalk : kiloTalks){
                Map<String,Object> map = new HashMap<>();
                int commentCount = homeMapper.commentCount(kiloTalk.getId());
    
                map.put("kiloTalk", kiloTalk);
                map.put("commentCount", commentCount);
                map.put("userDto",homeMapper.findById(kiloTalk.getUser_id()));
                list.add(map);
            }
        }
            
        return list; 

    }

    public int likePorcess(KiloTalkLikeDto params){
        KiloTalkLikeDto kiloTalkLike = homeMapper.getKiloTalkIsLike(params);

        if(kiloTalkLike == null){
           return homeMapper.createKiloTalkLike(params);
        }

        if(kiloTalkLike.getTalk_like() != params.getTalk_like()){
            return homeMapper.updateKiloTalkLike(params);
        }

        if(kiloTalkLike.getTalk_like() == params.getTalk_like()){
            return homeMapper.deleteKiloTalkLike(params);
        }

        return 0;
    }

    public Map<String, Integer> getKiloTalkLikeCount(int id){
        return homeMapper.getKiloTalkLikeCount(id);
    }

    public Integer getKiloTalkTotalLikeCount(int id){
        return homeMapper.getKiloTalkLikeTotalCount(id);
    }

    public KiloTalkLikeDto getKiloTalkIsLike(KiloTalkLikeDto params){
        return homeMapper.getKiloTalkIsLike(params);
    }
}
