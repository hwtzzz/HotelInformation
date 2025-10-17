package com.hotelinformation.mapper;

import com.hotelinformation.dto.RoomTypeChartsDto;
import com.hotelinformation.entity.Room;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author ${author}
 * @since 2025-03-21
 */
@Mapper
public interface RoomMapper extends BaseMapper<Room> {

    @Select("" +
            "SELECT\n" +
            "\trt.typeName AS typeName,\n" +
            "\tIFNULL( COUNT( r.roomId ), 0 ) AS count \n" +
            "FROM\n" +
            "\troom_type rt\n" +
            "\tLEFT JOIN room r ON rt.roomTypeId = r.roomTypeId \n" +
            "\tAND r.hotelId = #{hotelId} \n" +
            "GROUP BY\n" +
            "\trt.typeName \n" +
            "ORDER BY\n" +
            "\trt.typeName;" +
            "")
    List<RoomTypeChartsDto> getRoomTypeCount(@Param("hotelId") Integer hotelId);
}
