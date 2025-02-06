package com.ja.kilometer.jwm.usermapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

import com.ja.kilometer.jwm.dto.ParentChildrenDto;


@Mapper
public interface JWMUserSqlMapper {

    public List<Map<String, Object>> getParentConnectionList(int user_id);

    public void acceptConnection(int id);
    public void rejectConnection(int id);

    public List<ParentChildrenDto> getConnectedParentChildrenIdList(int user_id);
    public Map<String,Object> findReceivedMomchance(int parent_children_id);

    public Map<String,Object> getParentInfoByParentUserId(int parent_children_id);

    public Double getPreviousDuration(int user_id);

    public void acceptMomchance(int momchanceId);
    public void rejectMomchance(int momchanceId);
    
    public Map<String,Object> findAcceptMomchance(int parent_children_id);



}
