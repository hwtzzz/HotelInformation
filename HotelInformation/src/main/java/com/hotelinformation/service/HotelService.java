package com.hotelinformation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotelinformation.config.AppConsts;
import com.hotelinformation.entity.Hotel;
import com.hotelinformation.mapper.HotelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author ${author}
 * @since 2025-03-21
 */
@Service
public class HotelService {

    @Autowired
    HotelMapper hotelMapper;

    public List<Hotel> addHotel(Hotel hotel) {
        hotelMapper.insert(hotel);
        return getHotelList();
    }

    public List<Hotel> getHotelList() {
        return hotelMapper.selectList(new LambdaQueryWrapper<Hotel>().eq(Hotel::getApplyStatus , 2));
    }

    public List<Hotel> updateHotel(Hotel hotel) {
        hotelMapper.updateById(hotel);
        return getHotelList();
    }

    public List<Hotel> searchHotel(Integer applyStatus) {
        return hotelMapper.selectList(new LambdaQueryWrapper<Hotel>().eq(Hotel::getApplyStatus , applyStatus)
        .ne(Hotel::getApplyStatus , 2));
    }

    public List<Hotel> getApplyList() {
        return hotelMapper.selectList(new LambdaQueryWrapper<Hotel>().ne(Hotel::getApplyStatus , 2));
    }

    public Hotel getHotelById(Integer hotelId) {
        return hotelMapper.selectById(hotelId);
    }

    public Hotel updateMyHotel(Hotel hotel) {
        hotelMapper.updateById(hotel);
        return hotel;
    }

    public String uploadImage(MultipartFile file) {
        File fileDir = new File(AppConsts.IMAGE_PATH);
        if (!fileDir.exists()) {
            //如果没有目录应该创建目录
            fileDir.mkdirs();
        }
        //获取图片后缀
        String fileSuffix = Objects.requireNonNull(file.getOriginalFilename()).substring(file.getOriginalFilename().lastIndexOf("."));
        //生成随机的文件名称 防止重复
        String uuid = UUID.randomUUID().toString().replace("-", "");
        //生成文件保存位置名称
        String path = AppConsts.IMAGE_PATH + uuid + fileSuffix;
        //文件实现上传
        try {
            file.transferTo(new File(path));
        } catch (IOException e) {
            e.printStackTrace();
        }
        //返回文件访问地址
        return AppConsts.ACCESS_PATH + uuid + fileSuffix;
    }

    public String updateHotelImage(MultipartFile file, Integer hotelId) {
        String imagePath = uploadImage(file);
        Hotel hotel = hotelMapper.selectById(hotelId);
        hotel.setHotelImage(imagePath);
        hotelMapper.updateById(hotel);
        return imagePath;
    }

    public void applicationHotel(Hotel hotel) {
        hotel.setHotelImage("http://localhost:8888/image/base.png");
        hotel.setApplyStatus(1);
        hotelMapper.insert(hotel);
    }
}
