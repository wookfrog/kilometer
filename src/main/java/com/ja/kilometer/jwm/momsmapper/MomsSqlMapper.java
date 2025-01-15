package com.ja.kilometer.jwm.momsmapper;

import org.apache.ibatis.annotations.Mapper;

import com.ja.kilometer.jwm.dto.ParentUserDto;

@Mapper
public interface MomsSqlMapper {

    public void insertParentUser(ParentUserDto parentUserDto);
    public ParentUserDto findParentUserByEmail(String email);
    public Integer confirmnickname(String nickname);

}
