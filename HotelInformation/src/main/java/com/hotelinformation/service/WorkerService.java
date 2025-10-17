package com.hotelinformation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotelinformation.dto.ChartsInfo;
import com.hotelinformation.dto.OrderPriceCharts;
import com.hotelinformation.dto.RoomTypeChartsDto;
import com.hotelinformation.entity.*;
import com.hotelinformation.mapper.*;
import com.hotelinformation.utils.UserFriendlyException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author ${author}
 * @since 2025-03-14
 */
@Service
@RequiredArgsConstructor
public class WorkerService {

    final WorkerMapper workerMapper;
    final RoomMapper roomMapper;
    final OrderMapper orderMapper;
    final OrderServiceMapper orderServiceMapper;
    final ServeMapper serveMapper;

    public Worker login(String username, String password) {
        Worker worker = workerMapper.selectOne(new LambdaQueryWrapper<Worker>()
                .eq(Worker::getUsername, username)
                .eq(Worker::getPassword, password));
        UserFriendlyException.throwException(worker == null, "用户名或密码错误!");
        return worker;
    }

    public Page<Worker> getWorkerList(Integer currentPage, Integer pageSize) {
        Page<Worker> userPage = new Page<>(currentPage, pageSize);
        return workerMapper.selectPage(userPage, null);
    }


    public void updateWorker(Worker worker) {
        workerMapper.updateById(worker);
    }

    public boolean ruleStr(String str) {
        return str.length() < 4;
    }

    public Page<Worker> addWorker(Worker worker) {
        //验证用户名密码
        UserFriendlyException.throwException(ruleStr(worker.getUsername()), "用户名长度不能小于4!");
        //设置初始密码
        worker.setPassword("123456");
        Worker e = workerMapper.selectOne(new LambdaQueryWrapper<Worker>()
                .eq(Worker::getUsername, worker.getUsername()));
        UserFriendlyException.throwException(e != null, "此用户名已被注册，请重新输入!");
        workerMapper.insert(worker);
        Page<Worker> userPage = new Page<>(1, 5);
        return workerMapper.selectPage(userPage, null);
    }

    @Transactional(rollbackFor = Exception.class)
    public Page<Worker> deleteWorker(Integer workerId) {
        workerMapper.deleteById(workerId);
        Page<Worker> userPage = new Page<>(1, 5);
        return workerMapper.selectPage(userPage, null);
    }

    public List<Worker> searchWorker(String name, Integer phone) {
        QueryWrapper<Worker> w = new QueryWrapper<>();
        if (StringUtils.isNotBlank(name)) {
            w.like("name", name);
        }
        if (phone != null) {
            w.eq("phone", phone);
        }
        return workerMapper.selectList(w);
    }

    public Page<Worker> resetPassword(Integer workerId) {
        Worker worker = workerMapper.selectById(workerId);
        worker.setPassword("123456");
        workerMapper.updateById(worker);
        Page<Worker> userPage = new Page<>(1, 5);
        return workerMapper.selectPage(userPage, null);
    }

    public Page<Worker> getHotelWorkerList(Integer currentPage, Integer pageSize, Integer hotelId) {
        Page<Worker> page = new Page<>(currentPage, pageSize);
        return workerMapper.selectPage(page, new LambdaQueryWrapper<Worker>()
                .eq(Worker::getHotelId, hotelId));
    }

    public ChartsInfo getDataInfo(Integer hotelId) {
        ChartsInfo chartsInfo = new ChartsInfo();
        Integer totalPeople = workerMapper.selectCount(new LambdaQueryWrapper<Worker>().eq(Worker::getHotelId, hotelId));
        Integer roomTotal = roomMapper.selectCount(new LambdaQueryWrapper<Room>().eq(Room::getHotelId, hotelId));
        Integer orderTotal = orderMapper.selectCount(new LambdaQueryWrapper<OrderRoom>().eq(OrderRoom::getHotelId, hotelId));
        List<OrderRoom> orderRooms = orderMapper.selectList(new LambdaQueryWrapper<OrderRoom>()
                .ne(OrderRoom::getOrderStatus, 1)
                .eq(OrderRoom::getHotelId, hotelId));
        BigDecimal totalPrice = new BigDecimal("0");
        if (orderRooms.size() == 0) {
            chartsInfo.setPriceTotal("0");
        } else {
            for (OrderRoom o : orderRooms) {
                totalPrice = totalPrice.add(new BigDecimal(o.getTotalPrice()));
            }
            List<String> prices = orderServiceMapper.selectOrderServicePrice(hotelId);
            for (String price : prices) {
                totalPrice = totalPrice.add(new BigDecimal(price));
            }
        }
        //酒店客房分类数量
        List<RoomTypeChartsDto> roomDtos = roomMapper.getRoomTypeCount(hotelId);
        //半月销售统计
        List<OrderPriceCharts> list = orderMapper.getPriceSelfMonth(hotelId);
        chartsInfo.setTotalPeople(totalPeople);
        chartsInfo.setRoomTotal(roomTotal);
        chartsInfo.setOrderTotal(orderTotal);
        chartsInfo.setPriceTotal(totalPrice.toString());
        chartsInfo.setRoomTypeList(roomDtos);
        chartsInfo.setList(list);
        return chartsInfo;
    }
}
