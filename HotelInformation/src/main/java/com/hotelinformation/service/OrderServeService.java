package com.hotelinformation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotelinformation.dto.OrderServiceListDto;
import com.hotelinformation.entity.OrderRoom;
import com.hotelinformation.entity.OrderServe;
import com.hotelinformation.mapper.OrderMapper;
import com.hotelinformation.mapper.OrderServiceMapper;
import com.hotelinformation.utils.UserFriendlyException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author ${author}
 * @since 2025-03-21
 */
@Service
public class OrderServeService {

    @Autowired
    OrderServiceMapper orderServiceMapper;
    @Autowired
    OrderMapper orderMapper;

    public void addServiceOrder(OrderServe orderServe) {
        OrderServe os = orderServiceMapper.selectOne(new LambdaQueryWrapper<OrderServe>()
                .eq(OrderServe::getOrderId, orderServe.getOrderId())
                .eq(OrderServe::getServiceId, orderServe.getServiceId()));
        UserFriendlyException.throwException(os != null, "您已预约此服务!");
        orderServe.setCreatedAt(new Date());
        orderServiceMapper.insert(orderServe);
    }

    public List<OrderServiceListDto> getAllServiceOrder(Integer hotelId){
        return orderServiceMapper.getAllServiceOrder(hotelId);
    }

    public List<OrderServiceListDto> updateServiceOrderStatus(Integer orderServiceId) {
        OrderServe orderServe = orderServiceMapper.selectById(orderServiceId);
        orderServe.setServiceStatus(2);
        orderServiceMapper.updateById(orderServe);
        OrderRoom orderRoom = orderMapper.selectById(orderServe.getOrderId());
        return getAllServiceOrder(orderRoom.getHotelId());
    }
}
