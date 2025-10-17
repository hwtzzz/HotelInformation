package com.hotelinformation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 创建于  2025-04-09
 *
 * @Version: 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChartsInfo {

    private Integer totalPeople;

    private Integer roomTotal;

    private Integer orderTotal;

    private String priceTotal;

    private List<RoomTypeChartsDto> roomTypeList;

    private List<OrderPriceCharts> list;

}
