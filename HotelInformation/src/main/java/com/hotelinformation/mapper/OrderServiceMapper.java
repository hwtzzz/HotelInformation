package com.hotelinformation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotelinformation.dto.OrderServiceListDto;
import com.hotelinformation.entity.OrderServe;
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
public interface OrderServiceMapper extends BaseMapper<OrderServe> {

    @Select("" +
            "SELECT\n" +
            "\tos.*,\n" +
            "\tr.checkinDate,\n" +
            "\tr.checkoutDate,\n" +
            "\troom.roomNumber,\n" +
            "\tu.NAME,\n" +
            "\tu.phone,\n" +
            "\ts.serviceName \n" +
            "FROM\n" +
            "\torder_service os\n" +
            "\tLEFT JOIN order_room r ON os.orderId = r.orderId\n" +
            "\tLEFT JOIN room ON r.roomId = room.roomId\n" +
            "\tLEFT JOIN `user` u ON r.userId = u.userId\n" +
            "\tLEFT JOIN service s ON os.serviceId = s.serviceId \n" +
            "WHERE\n" +
            "\tr.hotelId = #{hotelId}" +
            "")
    List<OrderServiceListDto> getAllServiceOrder(@Param("hotelId") Integer hotelId);

    @Select("" +
            "SELECT\n" +
            "\ts.price \n" +
            "FROM\n" +
            "\torder_service os\n" +
            "\tLEFT JOIN order_room r ON os.orderId = r.orderId\n" +
            "\tLEFT JOIN service s ON os.serviceId = s.serviceId \n" +
            "WHERE\n" +
            "\tr.hotelId = #{hotelId}" +
            "")
    List<String> selectOrderServicePrice(@Param("hotelId") Integer hotelId);
}