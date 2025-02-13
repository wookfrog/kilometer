package com.ja.kilometer.jwm.momsmapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ja.kilometer.jwm.dto.MomChanceDto;
import com.ja.kilometer.jwm.dto.ParentChildrenDto;
import com.ja.kilometer.jwm.dto.ParentUserDto;
import com.ja.kilometer.jwm.dto.WalletDto;
import com.ja.kilometer.jwm.dto.WalletRechargeDto;
import com.ja.kilometer.jwm.dto.parentAlramDto;
import com.ja.kilometer.kdy.dto.AttendanceLogDto;
import com.ja.kilometer.kdy.dto.UserDto;

@Mapper
public interface MomsSqlMapper {

    public void insertParentUser(ParentUserDto parentUserDto);
    public ParentUserDto findParentUserByEmail(String email);
    public Integer confirmnickname(String nickname);
    public Integer findUserByPhoneNum(String phone);

    public List<ParentChildrenDto> findParentChildByParentId(int parent_id);

    public void applicationParentChild(ParentChildrenDto pc);

    //자식리스트중 첫번째 자식
    public Integer findParentChildrenFirstUserId(int parent_id);


    public UserDto findUserById(int id);

    public AttendanceLogDto todayUserInfo(int user_id);
    public Double userTotalDuration(int user_id);
    public List<UserDto> parentChildrenInfoList(int parent_id);

    public void deleteChild(ParentChildrenDto parentChildrenDto);
    public void deleteParentUser(int id);


    public void insertMomChance(MomChanceDto momChanceDto);
    public Integer findParentChildrenIdByParentIdAndUserId(ParentChildrenDto parentChildrenDto);

    public MomChanceDto notReceivedMomChance(int parent_children_id);
    public void deleteMomChance(int id);
    public void updateMomChanceReadStateN(int id);


    public List<Map<String,Object>> weekAttendanceLog( @Param("user_id") int user_id , @Param("date") String date );

    public  List<Map<String,Object>> monthAttendanceLog(@Param("user_id") int user_id , @Param("year") String year , @Param("month") String month);

    public List<Map<String,Object>> yearAttendanceLog(@Param("user_id") int user_id , @Param("year") String year);

    public List<parentAlramDto> findAlramByParentId(int parent_user_id);

    public void insertParentAlram(parentAlramDto parentAlramDto);

    public List<MomChanceDto> selectMomChanceHistory(@Param("parent_children_id") int parent_children_id , @Param("intervalMonth") int intervalMonth,@Param("orderBy") int orderBy);

    public AttendanceLogDto isCheckInByUserId(int user_id);

    public ParentChildrenDto getParentChildrenDtoByParentIdandUserId(@Param("parent_id") int parent_id, @Param("user_id") int user_id);

    public void deleteParentChildrenById(@Param("firstId")int firstId);
    public void changeFirstChild(@Param("firstId") int firstId , @Param("id") int id);
    public void deleteUpdateAfterInsert(ParentChildrenDto parentChildrenDto);

    public MomChanceDto findUnderwayMomchanceByParentChildrenId(int parent_children_id);

    public List<Map<String,Object>> getAllRechargePoint();
    public void createParentWallet(int parent_user_id);

    public void  insertRechargeHistory(WalletRechargeDto walletRechargeDto);
    public void rechargeWallet(@Param("cost") int cost , @Param("id") int id);
    public WalletDto findParentWallet(int parent_user_id);

}
