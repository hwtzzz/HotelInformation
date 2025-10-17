package com.hotelinformation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hotelinformation.config.AppConsts;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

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
@TableName("order_room")
public class OrderRoom implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "orderId", type = IdType.AUTO)
    private Integer orderId;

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


}
