package com.hotelinformation.controller;


import com.hotelinformation.entity.RoomType;
import com.hotelinformation.service.RoomTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
@RequestMapping("/roomType")
public class RoomTypeController {

    @Autowired
    RoomTypeService roomTypeService;

    @GetMapping("/getAllType")
    public List<RoomType> getAllType(){
        return roomTypeService.getAllType();
    }

}

