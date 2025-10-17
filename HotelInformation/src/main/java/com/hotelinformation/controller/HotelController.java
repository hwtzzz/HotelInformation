package com.hotelinformation.controller;


import com.hotelinformation.config.wrapResult.DontWrapResult;
import com.hotelinformation.entity.Hotel;
import com.hotelinformation.service.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
@RequestMapping("/hotel")
public class HotelController {

    @Autowired
    HotelService hotelService;

    @GetMapping("/getHotelList")
    public List<Hotel> getHotelList() {
        return hotelService.getHotelList();
    }

    @GetMapping("/getApplyList")
    public List<Hotel> getApplyList() {
        return hotelService.getApplyList();
    }

    @PostMapping("/addHotel")
    public List<Hotel> addHotel(@RequestBody Hotel hotel) {
        return hotelService.addHotel(hotel);
    }

    @PostMapping("/updateHotel")
    public List<Hotel> updateHotel(@RequestBody Hotel hotel) {
        return hotelService.updateHotel(hotel);
    }

    @GetMapping("/searchHotel/{applyStatus}")
    public List<Hotel> searchHotel(@PathVariable Integer applyStatus) {
        return hotelService.searchHotel(applyStatus);
    }

    @GetMapping("/getHotelById/{hotelId}")
    public Hotel getHotelById(@PathVariable Integer hotelId) {
        return hotelService.getHotelById(hotelId);
    }

    @PostMapping("/updateMyHotel")
    public Hotel updateMyHotel(@RequestBody Hotel hotel) {
        return hotelService.updateMyHotel(hotel);
    }

    @DontWrapResult
    @PostMapping("/updateHotelImage")
    public String updateHotelImage(@RequestParam("file") MultipartFile file,
                                   @RequestParam("hotelId") Integer hotelId) {
        return hotelService.updateHotelImage(file, hotelId);
    }

    @PostMapping("/applicationHotel")
    public void applicationHotel(@RequestBody Hotel hotel) {
        hotelService.applicationHotel(hotel);
    }

}

