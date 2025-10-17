package com.hotelinformation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotelinformation.dto.OrderListDto;
import com.hotelinformation.dto.UserBookingRoomDto;
import com.hotelinformation.dto.UserOrderDto;
import com.hotelinformation.entity.OrderRoom;
import com.hotelinformation.entity.OrderServe;
import com.hotelinformation.entity.Room;
import com.hotelinformation.entity.Serve;
import com.hotelinformation.mapper.OrderMapper;
import com.hotelinformation.mapper.OrderServiceMapper;
import com.hotelinformation.mapper.RoomMapper;
import com.hotelinformation.mapper.ServeMapper;
import com.hotelinformation.utils.UserFriendlyException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author ${author}
 * @since 2025-03-21
 */
@Service
public class OrderService {

    @Autowired
    OrderMapper orderMapper;
    @Autowired
    RoomMapper roomMapper;
    @Autowired
    OrderServiceMapper orderServiceMapper;
    @Autowired
    ServeMapper serveMapper;

    //添加预定
    public List<Room> addBooking(OrderRoom orderRoom) {
        //添加预定信息
        orderRoom.setCreatedAt(new Date());
        orderMapper.insert(orderRoom);
        //修改房间的状态
        Room room = roomMapper.selectById(orderRoom.getRoomId());
        //提交预约时房间状态为预约中
        if (orderRoom.getOrderStatus() == 1) {
            room.setRoomStatus(2);
        }
        //提交入住时房间状态为已入住
        if (orderRoom.getOrderStatus() == 2) {
            room.setRoomStatus(3);
        }
        //提交退房时房间状态变为空闲中
        if (orderRoom.getOrderStatus() == 3) {
            room.setRoomStatus(1);
        }
        roomMapper.updateById(room);
        return roomMapper.selectList(new LambdaQueryWrapper<Room>()
                .eq(Room::getHotelId, orderRoom.getHotelId()));
    }

    public List<OrderListDto> getAllOrder(Integer hotelId) {
        return orderMapper.getAllOrder(hotelId);
    }

    public List<OrderListDto> updateOrderStatus(Integer orderId, Integer orderStatus) {
        OrderRoom orderRoom = orderMapper.selectById(orderId);
        orderRoom.setOrderStatus(orderStatus);
        Room room = roomMapper.selectOne(new LambdaQueryWrapper<Room>().eq(Room::getRoomId, orderRoom.getRoomId()));
        if (orderStatus == 1){
            room.setRoomStatus(2);
        }
        if (orderStatus == 2){
            room.setRoomStatus(3);
        }
        if (orderStatus == 3){
            room.setRoomStatus(1);
        }
        roomMapper.updateById(room);
        orderMapper.updateById(orderRoom);
        return getAllOrder(orderRoom.getHotelId());
    }

    public List<OrderListDto> addInit(Integer orderId) {
        OrderRoom orderRoom = orderMapper.selectById(orderId);
        orderRoom.setOrderStatus(2);
        orderMapper.updateById(orderRoom);
        return getAllOrder(orderRoom.getHotelId());
    }

    @Transactional(rollbackFor = Exception.class)
    public List<OrderListDto> userAddBooking(UserBookingRoomDto dto) {
        //查找是否有空房间
        List<Room> rooms = roomMapper.selectList(new LambdaQueryWrapper<Room>().eq(Room::getRoomStatus, "1").eq(Room::getRoomTypeId, dto.getRoomTypeId()));
        UserFriendlyException.throwException(rooms.size() == 0, "此类型房间已空，请选择其他房型!");
        OrderRoom orderRoom = new OrderRoom();
        BeanUtils.copyProperties(dto, orderRoom);
        orderRoom.setOrderStatus(1);
        orderRoom.setCreatedAt(new Date());
        //设置房间的状态为预约中
        Room room = rooms.get(0);
        room.setRoomStatus(2);
        roomMapper.updateById(room);
        //设置订单房间号
        orderRoom.setRoomId(room.getRoomId());
        //设置订单总金额
        System.out.println(dto.toString());
        orderRoom.setTotalPrice(room.getPrice().multiply(new BigDecimal(dto.getDays())).toString());
        orderMapper.insert(orderRoom);
        return getAllOrder(dto.getHotelId());
    }

//    public List<UserOrderDto> getMyOrder(Integer userId) {
//        List<UserOrderDto> userOrderDtos = orderMapper.selectOrderList(userId);
//        for (UserOrderDto userOrderDto : userOrderDtos) {
//            Integer orderId = userOrderDto.getOrderId();
//            List<OrderServe> orderServes = orderServiceMapper.selectList(new LambdaQueryWrapper<OrderServe>()
//                    .eq(OrderServe::getOrderId, orderId));
//            if (orderServes.size() == 0) {
//                userOrderDto.setOrderServiceList("无服务");
//            } else {
//                for (OrderServe orderServe : orderServes) {
//                    if (orderServe.getServiceStatus() == 2) {
//                        List<Serve> ss = serveMapper.selectList(new LambdaQueryWrapper<Serve>()
//                                .eq(Serve::getServiceId, orderServe.getServiceId()));
//                        StringBuilder stringBuilder = new StringBuilder();
//                        for (Serve s : ss) {
//                            //将这个这里的最后一个服务信息改为不加、
//                            stringBuilder.append(s.getServiceName()).append(":").append(s.getPrice()).append("、");
//                        }
//                        userOrderDto.setOrderServiceList(stringBuilder.toString());
//                    }
//                }
//            }
//        }
//        return userOrderDtos;
//    }

    public List<UserOrderDto> getMyOrder(Integer userId) {
        // 1. 获取用户订单列表（基础信息）
        List<UserOrderDto> orders = orderMapper.selectOrderList(userId);
        if (orders.isEmpty()) return Collections.emptyList();

        // 2. 批量预加载所有订单的服务信息（避免N+1查询）
        Map<Integer, List<OrderServe>> orderIdToServices = loadOrderServices(orders);

        // 3. 批量获取所有关联的服务详情（一次性查询）
        Set<Integer> serviceIds = extractServiceIds(orderIdToServices);
        Map<Integer, Serve> serviceMap = serviceIds.isEmpty()
                ? Collections.emptyMap()
                : loadServiceDetails(serviceIds);

        // 4. 处理订单服务信息及金额计算
        orders.forEach(order ->
                processOrderServicesWithAmount(order,
                        orderIdToServices.get(order.getOrderId()),
                        serviceMap)
        );

        return orders;
    }

    // 批量加载订单服务信息
    private Map<Integer, List<OrderServe>> loadOrderServices(List<UserOrderDto> orders) {
        List<Integer> orderIds = orders.stream()
                .map(UserOrderDto::getOrderId)
                .collect(Collectors.toList());
        return orderServiceMapper.selectList(
                new LambdaQueryWrapper<OrderServe>()
                        .in(OrderServe::getOrderId, orderIds)
                        .eq(OrderServe::getServiceStatus, 2) // 提前过滤无效状态
        ).stream().collect(Collectors.groupingBy(OrderServe::getOrderId));
    }
    // 提取需要查询的服务ID
    private Set<Integer> extractServiceIds(Map<Integer, List<OrderServe>> orderServices) {
        return orderServices.values().stream()
                .flatMap(List::stream)
                .map(OrderServe::getServiceId)
                .collect(Collectors.toSet());
    }
    // 批量加载服务详情
    private Map<Integer, Serve> loadServiceDetails(Set<Integer> serviceIds) {
        return serveMapper.selectList(
                new LambdaQueryWrapper<Serve>()
                        .in(Serve::getServiceId, serviceIds)
        ).stream().collect(Collectors.toMap(Serve::getServiceId, Function.identity()));
    }
    private void processOrderServicesWithAmount(UserOrderDto order,
                                                List<OrderServe> services,
                                                Map<Integer, Serve> serviceMap) {
        if (services == null || services.isEmpty()) {
            order.setOrderServiceList("无服务");
            order.setOrderServicePrice("0");
            return;
        }

        List<Serve> validServices = services.stream()
                .map(OrderServe::getServiceId)
                .map(serviceMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 拼接服务信息
        String serviceInfo = validServices.stream()
                .map(s -> s.getServiceName() + ":" + s.getPrice())
                .collect(Collectors.joining("、"));
        order.setOrderServiceList(serviceInfo.isEmpty() ? "无有效服务" : serviceInfo);

        // 计算服务总金额
        BigDecimal totalAmount = validServices.stream()
                .map(s -> parsePrice(s.getPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setOrderServicePrice(totalAmount.toString());
    }

    // 安全转换价格方法
    private BigDecimal parsePrice(String priceStr) {
        try {
            return new BigDecimal(priceStr.replaceAll("[^\\d.]", ""));
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    public void updateOrderAppraise(Integer star, String appraise, Integer orderId) {
        OrderRoom orderRoom = orderMapper.selectById(orderId);
        orderRoom.setOrderStatus(4);
        orderRoom.setAppraise(appraise);
        orderRoom.setStar(star);
        orderMapper.updateById(orderRoom);
    }

    public List<UserOrderDto> cancelOrder(Integer orderId) {
        OrderRoom orderRoom = orderMapper.selectById(orderId);
        Room room = roomMapper.selectById(orderRoom.getRoomId());
        room.setRoomStatus(1);
        roomMapper.updateById(room);
        orderMapper.deleteById(orderId);
        return getMyOrder(orderRoom.getUserId());
    }
}
