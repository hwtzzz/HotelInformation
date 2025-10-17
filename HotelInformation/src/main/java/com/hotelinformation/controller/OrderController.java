package com.hotelinformation.controller;


import com.hotelinformation.dto.OrderListDto;
import com.hotelinformation.dto.UserBookingRoomDto;
import com.hotelinformation.dto.UserOrderDto;
import com.hotelinformation.entity.OrderRoom;
import com.hotelinformation.entity.Room;
import com.hotelinformation.service.OrderService;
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
@RequestMapping("/order")
public class OrderController {

    @Autowired
    OrderService orderService;

    @PostMapping("/addBooking")
    public List<Room> addBooking(@RequestBody OrderRoom orderRoom) {
        return orderService.addBooking(orderRoom);
    }

    @GetMapping("/getAllOrder/{hotelId}")
    public List<OrderListDto> getAllOrder(@PathVariable Integer hotelId) {
        return orderService.getAllOrder(hotelId);
    }

    @GetMapping("/updateOrderStatus/{orderId}/{orderStatus}")
    public List<OrderListDto> updateOrderStatus(@PathVariable Integer orderId, @PathVariable Integer orderStatus) {
        return orderService.updateOrderStatus(orderId, orderStatus);
    }

    @GetMapping("/addInit/{orderId}")
    public List<OrderListDto> addInit(@PathVariable Integer orderId) {
        return orderService.addInit(orderId);
    }

    @PostMapping("/userAddBooking")
    public List<OrderListDto> userAddBooking(@RequestBody UserBookingRoomDto dto) {
        return orderService.userAddBooking(dto);
    }

    @GetMapping("/getMyOrder/{userId}")
    public List<UserOrderDto> getMyOrder(@PathVariable Integer userId) {
        return orderService.getMyOrder(userId);
    }

    @GetMapping("/updateOrderAppraise/{star}/{appraise}/{orderId}")
    public void updateOrderAppraise(@PathVariable Integer star , @PathVariable String appraise , @PathVariable Integer orderId) {
        orderService.updateOrderAppraise(star , appraise , orderId);
    }

    @GetMapping("/cancelOrder/{orderId}")
    public List<UserOrderDto> cancelOrder(@PathVariable Integer orderId) {
        return orderService.cancelOrder(orderId);
    }

}

