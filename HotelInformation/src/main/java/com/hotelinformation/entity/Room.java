package com.hotelinformation.entity;

import java.math.BigDecimal;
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
@TableName("room")
public class Room implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "roomId", type = IdType.AUTO)
    private Integer roomId;

    /**
     * 物理房间号（如301A）
     */
    private String roomNumber;

    /**
     * 关联客房类型表（RoomType）
     */
    private Integer roomTypeId;

    /**
     * 所在楼层
     */
    private Integer floor;

    /**
     * 房间价格
     */
    private BigDecimal price;

    /**
     * 实时状态
     */
    private Integer roomStatus;

    /**
     * 最大入住人数
     */
    private Integer maxPeople;

    /**
     * 设施描述（空调/WiFi等）
     */
    private String facilities;

    /**
     * 房间面积
     */
    private String size;

    private Integer hotelId;


}
