<template>
    <div class="order-management">
        <!-- 搜索框 -->
        <div>
            <el-input v-model="searchKeyword" placeholder="搜索订单号/客户名/房间号" clearable @keyup.enter="handleSearch"
                style="width: 300px;">
                <el-button slot="append" icon="el-icon-search" @click="handleSearch" />
            </el-input>
        </div>

        <!-- 订单列表 -->
        <el-table :data="filteredOrders" border stripe style="margin-top: 10px;">
            <el-table-column prop="orderId" label="订单号" width="100"></el-table-column>
            <el-table-column prop="name" label="客户" width="100"></el-table-column>
            <el-table-column prop="roomNumber" label="房间号" width="100"></el-table-column>
            <el-table-column prop="checkinDate" label="入住日期" width="150"></el-table-column>
            <el-table-column prop="checkoutDate" label="退房日期" width="150"></el-table-column>
            <el-table-column prop="totalPrice" label="总金额" width="150">
                <template slot-scope="{row}">
                    {{ row.totalPrice + '￥' }}
                </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" width="200"></el-table-column>
            <el-table-column prop="star" label="订单评分" width="190">
                <template slot-scope="{row}">
                    <span v-if="row.star == null">未评分</span>
                    <el-rate v-else v-model="row.star" show-text disabled></el-rate>
                </template>
            </el-table-column>
            <el-table-column prop="appraise" label="订单评价">
                <template slot-scope="{row}">
                    <span v-if="row.appraise == '' || row.appraise == null">未评价</span>
                    <span v-else>{{ row.appraise }}</span>
                </template>
            </el-table-column>
            <el-table-column label="操作" width="300" fixed="right">
                <template slot-scope="{row}">
                    <!-- 预约中 办理入住 -->
                    <el-button size="mini" v-if="row.orderStatus == 1" @click="initRoom(row)" icon="el-icon-check"
                        type="success">办理入住</el-button>
                    <!-- 入住中 办理退房 -->
                    <el-button size="mini" v-if="row.orderStatus == 2" @click="outRoom(row)" icon="el-icon-circle-close"
                        type="warning">退房</el-button>
                    <!-- 已退房 待评价 -->
                    <el-tag v-if="row.orderStatus == 3" icon="el-icon-chat-line-square"
                        type="danger">待评价</el-tag>
                    <!-- 已评价 订单结束 -->
                    <el-tag v-if="row.orderStatus == 4" icon="el-icon-check" type="success" style="margin-left: 10px;">订单结束</el-tag>
                </template>
            </el-table-column>
        </el-table>
    </div>
</template>
<script>
import { getAllOrder } from '@/api/OrderAPI';
import { updateOrderStatus, addInit } from '@/api/OrderAPI';
export default {
    data() {
        return {
            searchKeyword: '',       // 搜索关键词
            allOrders: [],           // 原始订单数据
            worker: ''
        };
    },
    computed: {
        // 动态过滤订单（网页7的computed实现方式）
        filteredOrders() {
            if (!this.searchKeyword) return this.allOrders;
            const keyword = this.searchKeyword.toLowerCase();
            return this.allOrders.filter(order =>
                String(order.orderId).includes(keyword) ||
                order.name.toLowerCase().includes(keyword) ||
                String(order.roomNumber).includes(keyword)
            );
        }
    },
    methods: {
        async initRoom(row) {
            let { data: res } = await addInit(row.orderId)
            if (res.success) {
                this.allOrders = res.result
                this.$message.success("已办理入住!")
            } else {
                this.$message.error(res.msg)
            }
        },
        async outRoom(row) {
            let { data: res } = await updateOrderStatus(row.orderId, 3)
            if (res.success) {
                this.allOrders = res.result
                this.$message.success(row.roomNumber + "已办理退房")
            } else {
                this.$message.error(res.msg)
            }
        },
        // 手动触发搜索（网页6的防抖优化思路）
        handleSearch() {
            // 可在此处添加防抖逻辑（如lodash.debounce）
            console.log('当前搜索词:', this.searchKeyword);
        }
    },
    async mounted() {
        this.worker = JSON.parse(localStorage.getItem("worker"))
        let { data: res } = await getAllOrder(this.worker.hotelId)
        this.allOrders = res.result
    }
};
</script>