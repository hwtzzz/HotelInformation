package com.hotelinformation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.hotelinformation.entity.OrderRoom;
import com.hotelinformation.entity.Room;
import com.hotelinformation.mapper.OrderMapper;
import com.hotelinformation.mapper.RoomMapper;
import com.hotelinformation.utils.UserFriendlyException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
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
public class RoomService {

    @Autowired
    RoomMapper roomMapper;
    @Autowired
    OrderMapper orderMapper;

    public List<Room> getRoomByHotelId(Integer hotelId) {
        return roomMapper.selectList(new LambdaQueryWrapper<Room>().eq(Room::getHotelId, hotelId));
    }

    public List<Room> addRoom(Room room) {
        roomMapper.insert(room);
        return getRoomByHotelId(room.getHotelId());
    }

    public List<Room> updateRoom(Room room) {
        roomMapper.updateById(room);
        return getRoomByHotelId(room.getHotelId());
    }

    //删除客房
    public List<Room> deleteRoom(Integer roomId) {
        Room room = roomMapper.selectById(roomId);
        Integer count = orderMapper.selectCount(new LambdaQueryWrapper<OrderRoom>()
                .eq(OrderRoom::getRoomId, roomId));
        UserFriendlyException.throwException(count > 0, "请先删除对应的酒店订单信息！");
        roomMapper.deleteById(roomId);
        return getRoomByHotelId(room.getHotelId());
    }

    public List<Room> searchRoom(Room room) {
        QueryWrapper<Room> w = new QueryWrapper<>();
        if (StringUtils.isNotBlank(room.getRoomNumber())) {
            w.like("roomNumber", room.getRoomNumber());
        }
        if (room.getRoomStatus() != null) {
            w.eq("roomStatus", room.getRoomStatus());
        }
        w.eq("hotelId", room.getHotelId());
        return roomMapper.selectList(w);
    }

    public List<Room> getRoomType(Integer hotelId) {
        List<Room> rooms = roomMapper.selectList(new LambdaQueryWrapper<Room>()
                .eq(Room::getHotelId, hotelId));
        return rooms.stream().collect(Collectors.collectingAndThen(
                Collectors.toCollection(() ->
                        new TreeSet<>(Comparator.comparing(Room::getRoomTypeId))),
                ArrayList::new
        ));
    }
}
