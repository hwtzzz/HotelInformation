package com.hotelinformation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotelinformation.entity.Serve;
import com.hotelinformation.mapper.ServeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
public class ServeService {

    @Autowired
    ServeMapper serveMapper;


    public List<Serve> getServiceList(Integer hotelId) {
        return serveMapper.selectList(new LambdaQueryWrapper<Serve>()
                .eq(Serve::getHotelId, hotelId));
    }

    public List<Serve> addService(Serve serve) {
        serveMapper.insert(serve);
        return serveMapper.selectList(new LambdaQueryWrapper<Serve>().eq(Serve::getHotelId , serve.getHotelId()));
    }

    public List<Serve> deleteService(Integer serviceId) {
        Serve serve = serveMapper.selectById(serviceId);
        serveMapper.deleteById(serviceId);
        return getServiceList(serve.getHotelId());
    }

    public List<Serve> updateService(Serve serve) {
        serveMapper.updateById(serve);
        return getServiceList(serve.getHotelId());
    }
}
