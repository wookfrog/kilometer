package com.ja.kilometer.jwm.momsservice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.jwm.dto.MomChanceDto;
import com.ja.kilometer.jwm.dto.ParentChildrenDto;
import com.ja.kilometer.jwm.dto.ParentUserDto;
import com.ja.kilometer.jwm.momsmapper.MomsSqlMapper;
import com.ja.kilometer.kdy.dto.AttendanceLogDto;
import com.ja.kilometer.kdy.dto.UserDto;

@Service
public class MomsService {

    @Autowired
    private MomsSqlMapper momsSqlMapper;

    public ParentUserDto findParentUserByEmail(String email){
        return momsSqlMapper.findParentUserByEmail(email);
    }

    public boolean confirmnickname(String nickname){
        return momsSqlMapper.confirmnickname(nickname) > 0;
    }

    public void insertParentUser(ParentUserDto parentUserDto){
        momsSqlMapper.insertParentUser(parentUserDto);
    }
    public Integer findUserByPhoneNum(String phone){
        return momsSqlMapper.findUserByPhoneNum(phone);
    }



    public List<ParentChildrenDto> parentChildrenList(int parent_id){
        
        return momsSqlMapper.findParentChildByParentId(parent_id);
    }




    public void applicationParentChild(ParentChildrenDto pc){
        momsSqlMapper.applicationParentChild(pc);
    }

    public Map<String,Object> userInfoMap(int parent_id){
        Integer user_id = momsSqlMapper.findParentChildrenFirstUserId(parent_id);
        Map<String,Object> map = new HashMap<>();
        if(user_id == null){
            map.put("userDto", null);
            return map;
        }
        map.put("userDto", momsSqlMapper.findUserById(user_id)) ;
        map.put("todayUserInfo", momsSqlMapper.todayUserInfo(parent_id));
        map.put("totalDuration", momsSqlMapper.userTotalDuration(user_id));

        return map;
    }

    public List<UserDto> parentChildrenInfoList(int parent_id){
        return momsSqlMapper.parentChildrenInfoList(parent_id);
    }
   
   public void deleteChild(ParentChildrenDto parentChildrenDto){
        momsSqlMapper.deleteChild(parentChildrenDto);
   }
    
   public void deleteParentUser(int id){
        momsSqlMapper.deleteParentUser(id);
   }
   public void insertMomChance(int parent_id, int user_id , MomChanceDto momChanceDto){
        ParentChildrenDto parentChildrenDto = new ParentChildrenDto();
        parentChildrenDto.setParent_id(parent_id);
        parentChildrenDto.setUser_id(user_id);
        int parentChildrenId= momsSqlMapper.findParentChildrenIdByParentIdAndUserId(parentChildrenDto);
        momChanceDto.setParent_children_id(parentChildrenId);

        momsSqlMapper.insertMomChance(momChanceDto);
   }

   public MomChanceDto notReceivedMomChance(int parent_id){
        int firstUserId = momsSqlMapper.findParentChildrenFirstUserId(parent_id);
        ParentChildrenDto parentChildrenDto = new ParentChildrenDto();
        parentChildrenDto.setParent_id(parent_id);
        parentChildrenDto.setUser_id(firstUserId);
        int parent_children_id = momsSqlMapper.findParentChildrenIdByParentIdAndUserId(parentChildrenDto);

        return momsSqlMapper.notReceivedMomChance(parent_children_id);
   }



   public void deleteMomChance(int id){
        momsSqlMapper.deleteMomChance(id);
   }
   public void updateMomChanceReadStateN(int id){
        momsSqlMapper.updateMomChanceReadStateN(id);
   }

   public List<Map<String,Object>> AttendanceLog(String weeknum){
        return momsSqlMapper.weekAttendanceLog(weeknum);
   }





}
