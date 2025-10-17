package com.hotelinformation.dto;

import com.hotelinformation.entity.OrderRoom;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 创建于  2025-04-03
 *
 * @Version: 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderListDto extends OrderRoom {

    private String name;

    private String roomNumber;

}
