package com.hotelinformation.controller;


import com.hotelinformation.dto.OrderServiceListDto;
import com.hotelinformation.entity.OrderServe;
import com.hotelinformation.service.OrderServeService;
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
@RequestMapping("/orderServe")
public class OrderServeController {


    @Autowired
    OrderServeService orderServeService;

    @PostMapping("addServiceOrder")
    public void addServiceOrder(@RequestBody OrderServe orderServe){
        orderServeService.addServiceOrder(orderServe);
    }

    @GetMapping("/getAllServiceOrder/{hotelId}")
    public List<OrderServiceListDto> getAllServiceOrder(@PathVariable Integer hotelId){
        return orderServeService.getAllServiceOrder(hotelId);
    }

    @GetMapping("/updateServiceOrderStatus/{orderServiceId}")
    public List<OrderServiceListDto> updateServiceOrderStatus(@PathVariable Integer orderServiceId){
        return orderServeService.updateServiceOrderStatus(orderServiceId);
    }

}

