package com.hotelinformation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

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
@TableName("room_type")
public class RoomType implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "roomTypeId", type = IdType.AUTO)
    private Integer roomTypeId;

    /**
     * 房间类型名称
     */
    private String typeName;


}
