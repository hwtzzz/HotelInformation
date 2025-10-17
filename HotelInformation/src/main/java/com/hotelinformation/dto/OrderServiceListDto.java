package com.hotelinformation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hotelinformation.config.AppConsts;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 创建于  2025-04-23
 *
 * @Version: 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderServiceListDto {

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

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = AppConsts.dateFormatPattern, timezone = "GMT+8")
    @DateTimeFormat(pattern = AppConsts.dateFormatPattern)
    private Date checkinDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = AppConsts.dateFormatPattern, timezone = "GMT+8")
    @DateTimeFormat(pattern = AppConsts.dateFormatPattern)
    private Date checkoutDate;

    private String roomNumber;

    private String name;

    private String phone;

    private String serviceName;

}
