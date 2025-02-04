package com.ja.kilometer.jwm.usermapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;


@Mapper
public interface JWMUserSqlMapper {

    public List<Map<String, Object>> getParentConnectionList(int user_id);

    public void acceptConnection(int id);
    public void rejectConnection(int id);

    



}
