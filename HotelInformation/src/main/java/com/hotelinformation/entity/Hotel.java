package com.hotelinformation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.Version;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 
 * </p>
 *
 * @author ${author}
 * @since 2025-03-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("hotel")
public class Hotel implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "hotelId", type = IdType.AUTO)
    private Integer hotelId;

    /**
     * 酒店名称
     */
    private String hotelName;

    /**
     * 酒店描述
     */
    private String hotelDesc;

    /**
     * 酒店地址
     */
    private String address;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 星级
     */
    private Integer star;

    /**
     * 入住退房时间描述
     */
    private String hotelTime;

    /**
     * 总房间
     */
    private Integer totalRooms;

    /**
     * 酒店图片
     */
    private String hotelImage;

    /**
     * 地区
     */
    private Integer regionId;

    /**
     * 申请状态 1申请中 2申请成功 3申请失败
     */
    private Integer applyStatus;


}
