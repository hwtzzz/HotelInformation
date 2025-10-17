<template>
    <div class="service-management">
        <!-- 搜索栏 -->
        <div class="search-bar">
            <el-input v-model="searchParams.customerName" placeholder="顾客名称"
                style="width: 200px; margin-right: 10px"></el-input>
            <el-input v-model="searchParams.phone" placeholder="联系电话"
                style="width: 200px; margin-right: 10px"></el-input>
            <el-input v-model="searchParams.roomNumber" placeholder="房间号"
                style="width: 200px; margin-right: 10px"></el-input>
        </div>

        <!-- 数据表格 -->
        <el-table :data="filteredServices" style="width: 100%; margin-top: 20px">
            <el-table-column prop="orderId" label="订单编号" width="100"></el-table-column>
            <el-table-column prop="name" label="客户姓名" width="200"></el-table-column>
            <el-table-column prop="phone" label="联系电话"></el-table-column>
            <el-table-column prop="roomNumber" label="房间号" width="200"></el-table-column>
            <el-table-column prop="serviceName" label="服务名称" width="200"></el-table-column>
            <el-table-column label="入住/退房日期">
                <template slot-scope="{ row }">
                    {{ row.checkinDate }} ~ {{ row.checkoutDate }}
                </template>
            </el-table-column>
            <el-table-column label="服务状态" width="200">
                <template slot-scope="{ row }">
                    <el-tag :type="row.serviceStatus === 1 ? 'warning' : 'success'">
                        {{ row.serviceStatus | statusText }}
                    </el-tag>
                </template>
            </el-table-column>
            <el-table-column label="操作">
                <template slot-scope="{ row }">
                    <el-button v-if="row.serviceStatus === 1" size="mini" type="success" @click="handleComplete(row)"
                        icon="el-icon-check">
                        完成服务
                    </el-button>
                    <el-tag v-if="row.serviceStatus === 2" type="success">
                        服务结束
                    </el-tag>
                </template>
            </el-table-column>
        </el-table>
    </div>
</template>

<script>
import { getAllServiceOrder, updateServiceOrderStatus } from '@/api/OrderServiceAPI'

export default {
    filters: {
        statusText(status) {
            return status === 1 ? '服务中' : '已结束'
        }
    },

    data() {
        return {
            searchParams: {
                customerName: '',
                phone: '',
                roomNumber: ''
            },
            serviceList: []
        }
    },

    computed: {
        filteredServices() {
            return this.serviceList.filter(item => {
                return (
                    item.name.includes(this.searchParams.customerName) &&
                    item.phone.includes(this.searchParams.phone) &&
                    item.roomNumber.includes(this.searchParams.roomNumber)
                )
            })
        }
    },

    methods: {
        async handleComplete(row) {
            let { data: res } = await updateServiceOrderStatus(row.orderServiceId)
            if (res.success) {
                this.$message.success("已完成服务" + row.serviceName)
                this.serviceList = res.result
            } else {
                this.$message.error(res.msg)
            }
        }
    },
    async created() {
        let hotelId = JSON.parse(localStorage.getItem("worker")).hotelId
        let { data: res } = await getAllServiceOrder(hotelId)
        this.serviceList = res.result
    }
}
</script>

<style scoped>
.service-management {
    padding: 20px;
}

.search-bar {
    display: flex;
    align-items: center;
    margin-bottom: 20px;
}
</style>