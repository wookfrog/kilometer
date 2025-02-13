package com.ja.kilometer.jwm.momsservice;

import java.sql.Time;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.jwm.dto.MomChanceDto;
import com.ja.kilometer.jwm.dto.ParentChildrenDto;
import com.ja.kilometer.jwm.dto.ParentUserDto;
import com.ja.kilometer.jwm.dto.WalletDto;
import com.ja.kilometer.jwm.dto.WalletRechargeDto;
import com.ja.kilometer.jwm.dto.parentAlramDto;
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
        momsSqlMapper.createParentWallet(parentUserDto.getId());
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
        // System.out.println(user_id);
        // System.out.println("=================================================================");
        Map<String,Object> map = new HashMap<>();
        if(user_id == null){
            map.put("userDto", null);
            return map;
        }
        map.put("userDto", momsSqlMapper.findUserById(user_id)) ;
        map.put("todayUserInfo", momsSqlMapper.todayUserInfo(parent_id));
        Double totalduration = momsSqlMapper.userTotalDuration(user_id);
        // System.out.println(totalduration);
        int hour = (int)Math.floor(totalduration) ;
        Long minute =Math.round((totalduration - hour)* 60);
        // System.out.println(minute);
        // System.out.println(momsSqlMapper.findUserById(user_id).getCreated_at());
        // System.out.println(totalduration);
     
        
        map.put("totalHour", String.format("%02d", hour));
        map.put("totalMinute", String.format("%02d", minute));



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

        Integer firstUserId = momsSqlMapper.findParentChildrenFirstUserId(parent_id);
        if(firstUserId == null){
            return null;
        }
        ParentChildrenDto parentChildrenDto = new ParentChildrenDto();
        parentChildrenDto.setParent_id(parent_id);
        parentChildrenDto.setUser_id(firstUserId);
        int parent_children_id = momsSqlMapper.findParentChildrenIdByParentIdAndUserId(parentChildrenDto);

        return momsSqlMapper.notReceivedMomChance(parent_children_id);
   }

   public MomChanceDto findUnderwayMomchanceByParentId(int parent_id){
        Integer firstUserId = momsSqlMapper.findParentChildrenFirstUserId(parent_id);
        if(firstUserId == null){
            return null;
        }
        ParentChildrenDto parentChildrenDto = new ParentChildrenDto();
        parentChildrenDto.setParent_id(parent_id);
        parentChildrenDto.setUser_id(firstUserId);
        int parent_children_id = momsSqlMapper.findParentChildrenIdByParentIdAndUserId(parentChildrenDto);

        return momsSqlMapper.findUnderwayMomchanceByParentChildrenId(parent_children_id);
   }



   public void deleteMomChance(int id){
        momsSqlMapper.deleteMomChance(id);
   }
   public void updateMomChanceReadStateN(int id){
        momsSqlMapper.updateMomChanceReadStateN(id);
   }




   public List<Map<String,Object>> AttendanceLog(int parent_id,String weeknum){
       List<Map<String,Object>> list  = new ArrayList<>();
       

        for (Map<String, Object> map : momsSqlMapper.weekAttendanceLog(momsSqlMapper.findParentChildrenFirstUserId(parent_id),weeknum)) {

            
            String entryHourMinuite =(String) map.get("first_entry_time");

            map.put("entrytime_hourMin", entryHourMinuite.substring(0, 5));

            String exitHourMinuite =(String) map.get("last_exit_time");
            map.put("exittime_hourMin", exitHourMinuite.substring(0, 5));

            list.add(map);
        }

        



        return list;
   }







   public List<Map<String,Object>> monthAttendanceLog(int parent_id , String year , String month){

        List<Map<String,Object>> list  = new ArrayList<>();

        
        for (Map<String, Object> map : momsSqlMapper.monthAttendanceLog(momsSqlMapper.findParentChildrenFirstUserId(parent_id),year, month)) {
            if (map.get("avg_entrytime") == null) {
                map.put("avg_entrytime_hourMin", "00:00");
            }else{
                Time entryHourMinuite =(Time) map.get("avg_entrytime");
                map.put("avg_entrytime_hourMin", entryHourMinuite.toString().substring(0, 5));
                
            }
            
            if(map.get("avg_exittime") == null){
                map.put("avg_exittime_hourMin", "00:00");
            }else{

                Time exitHourMinuite =(Time) map.get("avg_exittime");
                map.put("avg_exittime_hourMin", exitHourMinuite.toString().substring(0, 5));
            }
            list.add(map);

        }


        return list;
   }


   public List<Map<String,Object>> yearAttendanceLog(int parent_id ,String year){
        List<Map<String,Object>> list  = new ArrayList<>();

        for (Map<String, Object> map : momsSqlMapper.yearAttendanceLog(momsSqlMapper.findParentChildrenFirstUserId(parent_id),year)) {
            if (map.get("avg_entrytime") == null) {
                map.put("avg_entrytime_hourMin", "00:00");
            }else{
                Time entryHourMinuite =(Time) map.get("avg_entrytime");
                map.put("avg_entrytime_hourMin", entryHourMinuite.toString().substring(0, 5));
                
            }
            
            if(map.get("avg_exittime") == null){
                map.put("avg_exittime_hourMin", "00:00");
            }else{

                Time exitHourMinuite =(Time) map.get("avg_exittime");
                map.put("avg_exittime_hourMin", exitHourMinuite.toString().substring(0, 5));
            }
            list.add(map);

        }

        return list;
   }

   public List<Map<String, Object>> findAlramByParentId(int parent_user_id){
        List<Map<String,Object>> result = new ArrayList<>();

        for(parentAlramDto parentAlramDto : momsSqlMapper.findAlramByParentId(parent_user_id)){
            Map<String,Object> map = new HashMap<>();
            Date send_at = parentAlramDto.getCreated_at();
            


            // System.out.println(send_at);
            map.put("parentAlramDto", parentAlramDto);
            map.put("send_at", send_at);

            result.add(map);
        }
        


        return result;  
   }

    public List<MomChanceDto> selectMomChanceHistory(int parent_id , int intervalMonth , int orderBy){
        int firstUserId = momsSqlMapper.findParentChildrenFirstUserId(parent_id);
        ParentChildrenDto parentChildrenDto = new ParentChildrenDto();
        parentChildrenDto.setParent_id(parent_id);
        parentChildrenDto.setUser_id(firstUserId);
        int parent_children_id = momsSqlMapper.findParentChildrenIdByParentIdAndUserId(parentChildrenDto);

        // System.out.println(parent_children_id);
        // System.out.println(intervalMonth);
        // System.out.println(orderBy);


        return momsSqlMapper.selectMomChanceHistory(parent_children_id , intervalMonth , orderBy);

   }

   public AttendanceLogDto isCheckInByUserId(int user_id){

        return momsSqlMapper.isCheckInByUserId(user_id) ;
   }


   public void changeFirstChild(int parent_id , int user_id){
        int firstUserId = momsSqlMapper.findParentChildrenFirstUserId(parent_id);
        int changeUserId = user_id;
        ParentChildrenDto firstParentChildrenDto = momsSqlMapper.getParentChildrenDtoByParentIdandUserId(parent_id, firstUserId);
        ParentChildrenDto otherParentChildrenDto = momsSqlMapper.getParentChildrenDtoByParentIdandUserId(parent_id, user_id);
        int firstId = firstParentChildrenDto.getId();
        int chageId = otherParentChildrenDto.getId();
        momsSqlMapper.deleteParentChildrenById(firstId);
        momsSqlMapper.changeFirstChild(firstId, chageId);
        firstParentChildrenDto.setId(chageId);
        momsSqlMapper.deleteUpdateAfterInsert(firstParentChildrenDto);



   }

   public List<Map<String,Object>> getAllRechargePoint(){

        return momsSqlMapper.getAllRechargePoint();
   }

   public void rechargePoint(int parent_user_id , int rechargeticket_id,int cost){
        WalletDto wallet = momsSqlMapper.findParentWallet(parent_user_id);
        WalletRechargeDto walletRechargeDto = new WalletRechargeDto();
        walletRechargeDto.setRecharge_id(rechargeticket_id);
        walletRechargeDto.setWallet_id(wallet.getId());
        momsSqlMapper.insertRechargeHistory(walletRechargeDto);
        momsSqlMapper.rechargeWallet(cost, wallet.getId());

   }

   public WalletDto getMyWallet(int parent_user_id){
    WalletDto wallet = momsSqlMapper.findParentWallet(parent_user_id);
    return wallet;
   }



}
