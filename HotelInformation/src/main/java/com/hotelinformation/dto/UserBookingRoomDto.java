package com.hotelinformation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hotelinformation.config.AppConsts;
import com.hotelinformation.entity.OrderRoom;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 创建于  2025-04-17
 *
 * @Version: 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserBookingRoomDto{


    /**
     * 关联客户表（Customer）
     */
    private Integer userId;

    /**
     * 关联客房表（Room）
     */
    private Integer roomId;

    /**
     * 入住日期
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = AppConsts.dateFormatPattern, timezone = "GMT+8")
    @DateTimeFormat(pattern = AppConsts.dateFormatPattern)
    private Date checkinDate;

    /**
     * 退房日期
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = AppConsts.dateFormatPattern, timezone = "GMT+8")
    @DateTimeFormat(pattern = AppConsts.dateFormatPattern)
    private Date checkoutDate;

    /**
     * 订单总金额
     */
    private String totalPrice;

    /**
     * 押金金额
     */
    private Integer hotelId;

    /**
     * 订单状态 1预定中 2已入住 3已退房 4已评价
     */
    private Integer orderStatus;

    /**
     * 创建时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = AppConsts.dateTimeFormatPattern, timezone = "GMT+8")
    @DateTimeFormat(pattern = AppConsts.dateTimeFormatPattern)
    private Date createdAt;

    /**
     * 订单评分
     */
    private Integer star;

    /**
     * 订单评价
     */
    private String appraise;

    private Integer roomTypeId;
    private Integer days;
}
