package com.ja.kilometer.jwm.userservice;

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

//     public List<MomChanceDto> selectMomChanceHistory(int user_id , int intervalMonth , int orderBy){
//         ParentChildrenDto parentChildrenDto = new ParentChildrenDto();
//         parentChildrenDto.setParent_id(parent_id);
//         parentChildrenDto.setUser_id(firstUserId);
//         int parent_children_id = momsSqlMapper.findParentChildrenIdByParentIdAndUserId(parentChildrenDto);

//         return momsSqlMapper.selectMomChanceHistory(parent_children_id , intervalMonth , orderBy);

//    }




}
