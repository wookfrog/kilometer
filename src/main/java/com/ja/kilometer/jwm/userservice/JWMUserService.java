package com.ja.kilometer.jwm.userservice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.jwm.dto.MomChanceDto;
import com.ja.kilometer.jwm.dto.ParentChildrenDto;
import com.ja.kilometer.jwm.momsmapper.MomsSqlMapper;
import com.ja.kilometer.jwm.usermapper.JWMUserSqlMapper;

@Service
public class JWMUserService {

    @Autowired
    private JWMUserSqlMapper jwmUserSqlMapper;
    private MomsSqlMapper momsSqlMapper;

    public List<Map<String,Object>> getParentConnectionList(int user_id){

        return jwmUserSqlMapper.getParentConnectionList(user_id);
    }

    public void connnectionYes(int parent_children_id){
        jwmUserSqlMapper.acceptConnection(parent_children_id);

    }
    public void connnectionNo(int parent_children_id){
        jwmUserSqlMapper.rejectConnection(parent_children_id);
    }

    public Map<String,Object> findReceivedMomchance(int user_id){

        for(ParentChildrenDto parentChildrenDto : jwmUserSqlMapper.getConnectedParentChildrenIdList(user_id)){
            Map<String,Object> map = jwmUserSqlMapper.findReceivedMomchance(parentChildrenDto.getId()) ;
            if(map != null){
                // System.out.println(map);
                return map;
            }
        }
        
        return null;

    }

    public Map<String,Object> getParentInfoByParentUserId(int parent_children_id){
            
        return jwmUserSqlMapper.getParentInfoByParentUserId(parent_children_id);
    }

    public Double getPreviousDuration(int user_id){

        return jwmUserSqlMapper.getPreviousDuration(user_id);
    }


    public void acceptMomchance(int momchanceId){
        jwmUserSqlMapper.acceptMomchance(momchanceId);
    }


    public void rejectMomchance(int momchanceId){
        jwmUserSqlMapper.rejectMomchance(momchanceId);
    }

    public Map<String,Object> findAcceptMomchance(int user_id){
        for(ParentChildrenDto parentChildrenDto : jwmUserSqlMapper.getConnectedParentChildrenIdList(user_id)){
            // System.out.println(parentChildrenDto);
            Map<String,Object> map = jwmUserSqlMapper.findAcceptMomchance(parentChildrenDto.getId()) ;
            if(map != null){
                // System.out.println(map);
                return map;
            }
        }

        return null;
    }







//     public List<MomChanceDto> selectMomChanceHistory(int user_id , int intervalMonth , int orderBy){
//         ParentChildrenDto parentChildrenDto = new ParentChildrenDto();
//         parentChildrenDto.setParent_id(parent_id);
//         parentChildrenDto.setUser_id(firstUserId);
//         int parent_children_id = momsSqlMapper.findParentChildrenIdByParentIdAndUserId(parentChildrenDto);

//         return momsSqlMapper.selectMomChanceHistory(parent_children_id , intervalMonth , orderBy);

//    }




}
