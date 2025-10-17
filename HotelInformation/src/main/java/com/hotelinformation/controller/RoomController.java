package com.hotelinformation.controller;


import com.hotelinformation.entity.Room;
import com.hotelinformation.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author ${author}
 * @since 2025-03-21
 */
@RestController
@RequestMapping("/room")
public class RoomController {

    @Autowired
    RoomService roomService;

    @GetMapping("getRoomByHotelId/{hotelId}")
    public List<Room> getRoomByHotelId(@PathVariable Integer hotelId) {
        return roomService.getRoomByHotelId(hotelId);
    }

    @PostMapping("addRoom")
    public List<Room> addRoom(@RequestBody Room room) {
        return roomService.addRoom(room);
    }

    @PostMapping("updateRoom")
    public List<Room> updateRoom(@RequestBody Room room) {
        return roomService.updateRoom(room);
    }

    @GetMapping("deleteRoom/{roomId}")
    public List<Room> deleteRoom(@PathVariable Integer roomId) {
        return roomService.deleteRoom(roomId);
    }

    @PostMapping("searchRoom")
    public List<Room> searchRoom(@RequestBody Room room) {
        return roomService.searchRoom(room);
    }

    @GetMapping("getRoomType/{hotelId}")
    public List<Room> getRoomType(@PathVariable Integer hotelId) {
        return roomService.getRoomType(hotelId);
    }

}

