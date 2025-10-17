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
@TableName("region")
public class Region implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "regionId", type = IdType.AUTO)
    private Integer regionId;

    /**
     * 地区名称
     */
    private String name;


}
