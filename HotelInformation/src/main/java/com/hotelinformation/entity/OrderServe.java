package com.hotelinformation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.Version;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hotelinformation.config.AppConsts;
import com.hotelinformation.dto.OrderListDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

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
@TableName("order_service")
public class OrderServe implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "orderServiceId", type = IdType.AUTO)
    private Integer orderServiceId;

    /**
     * 关联订单表（Order）
     */
    private Integer orderId;

    /**
     * 关联服务表（Service）
     */
    private Integer serviceId;

    /**
     * 创建时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = AppConsts.dateTimeFormatPattern, timezone = "GMT+8")
    @DateTimeFormat(pattern = AppConsts.dateTimeFormatPattern)
    private Date createdAt;

    private Integer serviceStatus;

}
