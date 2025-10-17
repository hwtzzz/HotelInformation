package com.hotelinformation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotelinformation.entity.Hotel;
import com.hotelinformation.entity.Region;
import com.hotelinformation.mapper.HotelMapper;
import com.hotelinformation.mapper.RegionMapper;
import com.hotelinformation.utils.UserFriendlyException;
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
public class RegionService {

    @Autowired
    RegionMapper regionMapper;
    @Autowired
    HotelMapper hotelMapper;

    public List<Region> getRegionList() {
        return regionMapper.selectList(null);
    }

    public List<Region> addRegion(String name) {
        Region region = new Region();
        region.setName(name);
        regionMapper.insert(region);
        return getRegionList();
    }

    //删除地区
    public List<Region> deleteRegion(Integer regionId) {
        Integer count = hotelMapper.selectCount(new LambdaQueryWrapper<Hotel>()
                .eq(Hotel::getRegionId, regionId));
        UserFriendlyException.throwException(count > 0 , "请先删除地区对应的酒店!");
        regionMapper.deleteById(regionId);
        return getRegionList();
    }

    public List<Region> searchRegion(String name) {
        return regionMapper.selectList(new LambdaQueryWrapper<Region>().like(Region::getName, name));
    }
}
