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
 * @since 2025-03-14
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("worker")
public class Worker implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "workerId", type = IdType.AUTO)
    private Integer workerId;

    /**
     * 姓名
     */
    private String name;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 所属酒店
     */
    private Integer hotelId;

    /**
     * 电话
     */
    private String phone;

}
