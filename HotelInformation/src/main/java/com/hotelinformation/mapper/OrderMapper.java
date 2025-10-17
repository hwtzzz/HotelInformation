package com.hotelinformation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelinformation.dto.OrderListDto;
import com.hotelinformation.dto.OrderPriceCharts;
import com.hotelinformation.dto.UserOrderDto;
import com.hotelinformation.entity.OrderRoom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author ${author}
 * @since 2025-03-21
 */
@Mapper
public interface OrderMapper extends BaseMapper<OrderRoom> {

    @Select("" +
            "SELECT\n" +
            "\to.*,\n" +
            "\tu.NAME,\n" +
            "\tr.roomNumber \n" +
            "FROM\n" +
            "\torder_room o\n" +
            "\tLEFT JOIN USER u ON o.userId = u.userId\n" +
            "\tLEFT JOIN room r ON o.roomId = r.roomId \n" +
            "WHERE\n" +
            "\t1 = 1 \n" +
            "\tAND o.hotelId = #{hotelId}" +
            "")
    List<OrderListDto> getAllOrder(@Param("hotelId") Integer hotelId);

    @Select("" +
            "SELECT\n" +
            "\tdates.DATE AS sale_date,\n" +
            "\tIFNULL( SUM( CAST( o.totalPrice AS DECIMAL ( 10, 2 ))), 0 ) AS total_sales \n" +
            "FROM\n" +
            "\t(\n" +
            "\tSELECT\n" +
            "\t\tDATE_SUB( CURDATE(), INTERVAL n DAY ) AS DATE \n" +
            "\tFROM\n" +
            "\t\t(\n" +
            "\t\tSELECT\n" +
            "\t\t\t0 AS n UNION ALL\n" +
            "\t\tSELECT\n" +
            "\t\t\t1 UNION ALL\n" +
            "\t\tSELECT\n" +
            "\t\t\t2 UNION ALL\n" +
            "\t\tSELECT\n" +
            "\t\t\t3 UNION ALL\n" +
            "\t\tSELECT\n" +
            "\t\t\t4 UNION ALL\n" +
            "\t\tSELECT\n" +
            "\t\t\t5 UNION ALL\n" +
            "\t\tSELECT\n" +
            "\t\t\t6 UNION ALL\n" +
            "\t\tSELECT\n" +
            "\t\t\t7 UNION ALL\n" +
            "\t\tSELECT\n" +
            "\t\t\t8 UNION ALL\n" +
            "\t\tSELECT\n" +
            "\t\t\t9 UNION ALL\n" +
            "\t\tSELECT\n" +
            "\t\t\t10 UNION ALL\n" +
            "\t\tSELECT\n" +
            "\t\t\t11 UNION ALL\n" +
            "\t\tSELECT\n" +
            "\t\t\t12 UNION ALL\n" +
            "\t\tSELECT\n" +
            "\t\t\t13 UNION ALL\n" +
            "\t\tSELECT\n" +
            "\t\t\t14 \n" +
            "\t\t) AS numbers \n" +
            "\t) AS dates\n" +
            "\tLEFT JOIN order_room o ON DATE ( o.createdAt ) = dates.DATE \n" +
            "\tAND o.orderStatus IN ( 2, 3, 4 ) \n" +
            "\tAND o.hotelId = #{hotelId} \n" +
            "WHERE\n" +
            "\tdates.DATE >= DATE_SUB( CURDATE(), INTERVAL 14 DAY ) \n" +
            "GROUP BY\n" +
            "\tdates.DATE \n" +
            "ORDER BY\n" +
            "\tdates.DATE;" +
            "")
    List<OrderPriceCharts> getPriceSelfMonth(@Param("hotelId") Integer hotelId);

    @Select("" +
            "SELECT\n" +
            "\tom.*,\n" +
            "\tr.size,\n" +
            "\trt.typeName,\n" +
            "\th.hotelName \n" +
            "FROM\n" +
            "\torder_room om\n" +
            "\tLEFT JOIN room r ON om.roomId = r.roomId\n" +
            "\tLEFT JOIN room_type rt ON r.roomTypeId = rt.roomTypeId\n" +
            "\tLEFT JOIN hotel h ON om.hotelId = h.hotelId \n" +
            "WHERE\n" +
            "\tom.userId = 1" +
            "")
    List<UserOrderDto> selectOrderList(Integer userId);
}
