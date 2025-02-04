package com.ja.kilometer.jwm.userservice;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.jwm.usermapper.JWMUserSqlMapper;

@Service
public class JWMUserService {

    @Autowired
    private JWMUserSqlMapper jwmUserSqlMapper;
    
    public List<Map<String,Object>> getParentConnectionList(int user_id){

        return jwmUserSqlMapper.getParentConnectionList(user_id);
    }

    public void connnectionYes(int parent_children_id){
        jwmUserSqlMapper.acceptConnection(parent_children_id);

    }
    public void connnectionNo(int parent_children_id){
        jwmUserSqlMapper.rejectConnection(parent_children_id);
    }




}
