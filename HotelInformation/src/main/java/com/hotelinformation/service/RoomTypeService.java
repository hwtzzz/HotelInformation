package com.hotelinformation.service;

import com.hotelinformation.entity.RoomType;
import com.hotelinformation.mapper.RoomTypeMapper;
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
public class RoomTypeService {

    @Autowired
    RoomTypeMapper roomTypeMapper;

    public List<RoomType> getAllType() {
        return roomTypeMapper.selectList(null);
    }
}
