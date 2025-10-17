<template>
    <div class="room-management">
        <!-- 搜索和操作栏 -->
        <div class="operation-bar">
            <el-input v-model.trim="searchInfo.roomNumber" placeholder="请输入房号" style="width: 200px" clearable>
            </el-input>

            <el-select v-model="searchInfo.roomStatus" placeholder="房间状态" clearable>
                <el-option v-for="status in roomStatusList" :key="status.value" :label="status.label"
                    :value="status.value" />
            </el-select>

            <el-button type="primary" @click="searchRoom">
                <i class="el-icon-search" /> 搜索
            </el-button>

            <el-button type="primary" @click="showEditDialog(1)">
                <i class="el-icon-plus" /> 新增客房
            </el-button>
        </div>

        <!-- 客房数据表格 -->
        <el-table :data="currentRoom" style="width: 100%" border stripe>
            <el-table-column prop="roomNumber" label="房号" width="120" fixed />
            <el-table-column label="房型" width="180">
                <template slot-scope="{row}">
                    {{ getRoomTypeName(row.roomTypeId) }}
                </template>
            </el-table-column>
            <el-table-column prop="floor" label="楼层" width="100" />
            <el-table-column prop="roomStatus" label="房间状态" width="100">
                <template slot-scope="{row}">
                    <el-tag type="success" size="samll" v-if="row.roomStatus == 1">空闲中</el-tag>
                    <el-tag type="warning" size="samll" v-if="row.roomStatus == 2">预约中</el-tag>
                    <el-tag type="danger" size="samll" v-if="row.roomStatus == 3">已入住</el-tag>
                </template>
            </el-table-column>
            <el-table-column prop="maxPeople" label="最大人数" width="100" />
            <el-table-column prop="facilities" label="房间设施" />
            <el-table-column prop="size" label="房间面积" width="100" suffix="㎡" />
            <el-table-column label="价格" width="150">
                <template slot-scope="{row}">
                    ¥{{ row.price.toFixed(2) }}
                </template>
            </el-table-column>
            <el-table-column label="操作" width="400" fixed="right">
                <template slot-scope="{row}">
                    <el-button size="mini" @click="showEditDialog(2, row)" icon="el-icon-edit"
                        type="primary">编辑</el-button>

                    <el-button size="mini" v-if="row.roomStatus == 1" style="margin-left: 10px;"
                        @click="bookingRoom(row)" icon="el-icon-s-platform" type="success">添加预定</el-button>

                    <el-button size="mini" v-if="row.roomStatus == 1" style="margin-left: 10px;" @click="initRoom(row)"
                        icon="el-icon-check" type="success">办理入住</el-button>

                    <el-tag size="samll" v-if="row.roomStatus == 2" style="margin-left: 10px;"
                        type="warning">已预定</el-tag>

                    <el-tag size="samll" v-if="row.roomStatus == 3" type="danger"
                        style="margin-left: 10px;">已入住</el-tag>

                    <el-popconfirm v-model="visible" title="确定要删除此房间吗？" @confirm='handleConfirm(row)'
                        @cancel='visible = false'>
                        <el-button size="mini" type="danger" icon="el-icon-delete" slot="reference"
                            style="margin-left: 10px;">删除</el-button>
                    </el-popconfirm>

                </template>
            </el-table-column>
        </el-table>

        <!-- 客房编辑对话框 -->
        <el-dialog :title="isEditMode ? '编辑客房' : '新增客房'" :visible.sync="editDialogVisible" width="600px">
            <el-form :model="room" :rules="rules" ref="roomForm" label-width="100px">
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="房号" prop="roomNumber">
                            <el-input v-model.trim="room.roomNumber" placeholder="如301A" />
                        </el-form-item>

                        <el-form-item label="房型" prop="roomTypeId">
                            <el-select v-model="room.roomTypeId" placeholder="选择房型" clearable>
                                <el-option v-for="type in roomTypes" :key="type.roomTypeId" :label="type.typeName"
                                    :value="type.roomTypeId" />
                            </el-select>
                        </el-form-item>

                        <el-form-item label="楼层" prop="floor">
                            <el-input-number v-model="room.floor" :min="1" :max="99" controls-position="right" />
                        </el-form-item>
                    </el-col>

                    <el-col :span="12">
                        <el-form-item label="价格" prop="price">
                            <el-input-number v-model="room.price" :precision="2" :min="0" :controls="false"
                                style="width: 100%" />
                        </el-form-item>

                        <el-form-item label="最大人数" prop="maxPeople">
                            <el-input-number v-model="room.maxPeople" :min="1" :max="10" />
                        </el-form-item>

                        <el-form-item label="面积" prop="size">
                            <el-input v-model.trim="room.size" placeholder="如32㎡" suffix="㎡" />
                        </el-form-item>
                    </el-col>
                </el-row>

                <el-form-item label="设施" prop="facilities">
                    <el-input v-model.trim="room.facilities" type="textarea" :rows="3" placeholder="设施设备描述" />
                </el-form-item>
            </el-form>

            <div slot="footer" class="dialog-footer">
                <el-button @click="editDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="handleSubmit">{{ isEditMode ? '保存修改' : '确认新增' }}</el-button>
            </div>
        </el-dialog>

        <!-- 预约弹窗 -->
        <el-dialog title="添加预约" :visible.sync="showDialog" width="600px" @closed="handleClose">
            <el-form :model="orderInfo" label-width="100px">
                <!-- 带建议的用户搜索框 -->
                <el-form-item label="用户搜索">
                    <el-autocomplete v-model="searchUser" :fetch-suggestions="querySearch" placeholder="输入姓名"
                        @select="handleSelectUser" :trigger-on-focus="false" value-key="name" class="full-width">
                        <template slot-scope="{ item }">
                            <div class="user-item">
                                <span>{{ item.name }}</span>
                                <span style="margin-left:15px;color:#909399">{{ item.phone }}</span>
                            </div>
                        </template>
                    </el-autocomplete>
                </el-form-item>
                <el-form-item label="入住日期">
                    <el-date-picker v-model="orderInfo.checkinDate" type="date" placeholder="选择日期"
                        value-format="yyyy-MM-dd" :picker-options="checkinOptions"></el-date-picker>
                </el-form-item>
                <el-form-item label="离店日期">
                    <el-date-picker v-model="orderInfo.checkoutDate" type="date" placeholder="选择日期"
                        value-format="yyyy-MM-dd" :picker-options="checkinOptions"></el-date-picker>
                </el-form-item>
            </el-form>

            <div slot="footer">
                <el-button @click="showDialog = false">取消</el-button>
                <el-button type="primary" @click="submitOrder">立即预约</el-button>
            </div>
        </el-dialog>

    </div>
</template>

<script>
import { getAllType } from '@/api/HotelAPI';
import { addBooking, updateOrderStatus } from '@/api/OrderAPI';
import { addRoom, deleteRoom, getRoomByHotelId, searchRoom, updateRoom } from '@/api/RoomAPI';
import { getUsers } from '@/api/UserAPI';
import _ from 'lodash';
export default {
    data() {
        return {
            searchUser: '',
            // 模拟用户数据（实际应从接口获取）
            userList: [],
            showDialog: false,
            formLabelWidth: '120px',
            bookingDialog: false,
            orderInfo: {
                orderId: '',
                userId: '',
                roomId: '',
                checkinDate: '',
                checkoutDate: '',
                totalPrice: '',
                orderStatus: '',
                createdAt: '',
                star: '',
                appraise: '',
                hotelId: ''
            },
            visible: false,
            roomStatusList: [
                {
                    value: 1,
                    label: '空闲中'
                },
                {
                    value: 2,
                    label: '预约中'
                },
                {
                    value: 3,
                    label: '已入住'
                }
            ],
            roomList: '',
            status: '',
            //搜索内容
            searchInfo: {
                roomNumber: '',
                roomStatus: ''
            },
            editDialogVisible: false,
            isEditMode: false,
            currentRoom: [],
            room: '',
            roomTypes: [],
            worker: '',
            statusMap: {
                1: { text: '空闲中', type: 'success' },
                2: { text: '预约中', type: 'warning' },
                3: { text: '已入住', type: 'danger' }
            },
            rules: {
                roomNumber: [
                    { required: true, message: '房号不能为空', trigger: 'blur' },
                    { pattern: /^[\dA-Za-z]+$/, message: '仅支持字母数字组合' }
                ],
                roomTypeId: [
                    { required: true, message: '请选择房型', trigger: 'change' }
                ],
                price: [
                    { required: true, message: '请输入价格', trigger: 'blur' },
                    { type: 'number', min: 0, message: '价格不能为负数' }
                ],
                facilities: [
                    { required: true, message: '设施不能为空', trigger: 'blur' }
                ],
                size: [
                    { required: true, message: '面积不能为空', trigger: 'blur' }
                ]
            },
            // 入住日期限制配置
            checkinOptions: {
                disabledDate: time => {
                    return time.getTime() < this.todayStartTime
                }
            },
            // 获取今日零点时间戳
            todayStartTime: new Date().setHours(0, 0, 0, 0)
        };
    },
    methods: {
        initRoom(row) {
            this.showDialog = true
            this.room = row
            this.status = 2
        },
        async submitInit() {
            if (!this.orderInfo.userId) {
                this.$message.error('请先选择用户');
                return;
            }
            if (!this.orderInfo.checkinDate) {
                this.$message.error('请选择日期');
                return;
            }
            if (!this.orderInfo.checkoutDate) {
                this.$message.error('请选择离店日期');
                return;
            }
            if (new Date(this.orderInfo.checkinDate) > new Date(this.orderInfo.checkoutDate)) {
                this.$message.error('离店日期不能小于入住时间');
                return;
            }
            this.orderInfo.orderStatus = this.status
            if (this.orderInfo.checkoutDate == this.orderInfo.checkinDate) {
                this.orderInfo.totalPrice = this.room.price
            } else {
                this.orderInfo.totalPrice = (new Date(this.orderInfo.checkoutDate) - new Date(this.orderInfo.checkinDate)) / 1000 / 60 / 60 / 24 * this.room.price
            }
            this.orderInfo.hotelId = this.worker.hotelId
            this.orderInfo.roomId = this.room.roomId
            let { data: res } = await addBooking(this.orderInfo)
            if (res.success) {
                this.currentRoom = res.result
                this.$message.success("已办理入住!")
                this.showDialog = false;
            } else {
                this.$message.error(res.msg)
            }
        },
        // 带防抖的搜索建议查询
        querySearch: _.debounce(function (queryString, cb) {
            const results = queryString
                ? this.userList.filter(this.createFilter(queryString))
                : this.userList;
            cb(results);
        }, 300),

        // 创建筛选条件
        createFilter(queryString) {
            return (user) => {
                return (
                    (user.name.toLowerCase().indexOf(queryString.toLowerCase()) === 0) ||
                    (user.phone.indexOf(queryString) !== -1)
                );
            };
        },

        // 用户选择处理
        handleSelectUser(item) {
            this.orderInfo.userId = item.userId;
            this.searchUser = item.name; // 显示选中的用户名
        },

        // 提交预约
        async submitOrder() {
            if (!this.orderInfo.userId) {
                this.$message.error('请先选择用户');
                return;
            }
            if (!this.orderInfo.checkinDate) {
                this.$message.error('请选择日期');
                return;
            }
            if (!this.orderInfo.checkoutDate) {
                this.$message.error('请选择离店日期');
                return;
            }
            if (new Date(this.orderInfo.checkinDate) > new Date(this.orderInfo.checkoutDate)) {
                this.$message.error('离店日期不能小于入住时间');
                return;
            }
            this.orderInfo.orderStatus = this.status
            if (this.orderInfo.checkoutDate == this.orderInfo.checkinDate) {
                this.orderInfo.totalPrice = this.room.price
            } else {
                this.orderInfo.totalPrice = (new Date(this.orderInfo.checkoutDate) - new Date(this.orderInfo.checkinDate)) / 1000 / 60 / 60 / 24 * this.room.price
            }
            this.orderInfo.roomId = this.room.roomId
            this.orderInfo.hotelId = this.worker.hotelId
            //todo 实现预约接口
            let { data: res } = await addBooking(this.orderInfo)
            if (res.success) {
                console.log(res.result);
                this.currentRoom = res.result
                this.$message.success("预约成功!")
                this.showDialog = false;
            } else {
                this.$message.error("预约失败，请稍后再试!")
            }
        },

        // 弹窗关闭处理
        handleClose() {
            this.searchUser = '';
            this.orderInfo = { ...this.$options.data().orderInfo };
        },
        bookingRoom(row) {
            this.showDialog = true
            this.room = row
            this.status = 1
        },
        async searchRoom() {
            if (this.searchInfo.searchKey == '' && this.searchInfo.roomStatus == '') {
                let { data: res } = await getRoomByHotelId(this.worker.hotelId)
                this.currentRoom = res.result
                return
            } else {
                this.searchInfo.hotelId = this.worker.hotelId
                let { data: res } = await searchRoom(this.searchInfo)
                this.currentRoom = res.result
            }
        },
        async handleConfirm(row) {
            let { data: res } = await deleteRoom(row.roomId)
            if (res.success) {
                this.$message.success("删除房间" + row.roomNumber + "成功")
                this.currentRoom = res.result
                this.visible = false
            } else {
                this.$message.error(res.msg)
            }
        },
        // 显示编辑弹窗
        showEditDialog(a, row) {
            if (a == 2) {
                this.room = row
                this.isEditMode = true
            } else {
                this.room = {
                    roomId: null,
                    roomNumber: '',
                    roomTypeId: null,
                    floor: 1,
                    price: 0,
                    roomStatus: 1,
                    maxPeople: 2,
                    facilities: '',
                    size: '',
                    hotelId: this.worker.hotelId
                }
                this.isEditMode = false
            }
            this.editDialogVisible = true;
            this.$nextTick(() => {
                this.$refs.roomForm.clearValidate();
            });
        },
        // 提交表单
        handleSubmit() {
            this.$refs.roomForm.validate(async valid => {
                if (valid) {
                    // 模拟接口请求
                    const method = this.isEditMode ? 'update' : 'add';
                    if (method == 'update') {
                        let { data: res } = await updateRoom(this.room)
                        if (res.success) {
                            this.editDialogVisible = false;
                            this.$message.success("客房修改成功!")
                            return
                        } else {
                            this.$message.error(res.msg)
                        }
                    }
                    if (method == 'add') {
                        if (this.room.price <= 0) {
                            this.$message.error("请设置金额!")
                            return
                        }
                        let { data: res } = await addRoom(this.room)
                        if (res.success) {
                            this.editDialogVisible = false;
                            this.$message.success("客房添加成功!")
                        } else {
                            this.$message.error(res.msg)
                        }
                    }
                }
            });
        },
        // 获取房型名称
        getRoomTypeName(typeId) {
            const type = this.roomTypes.find(t => t.roomTypeId === typeId);
            return type ? type.typeName : '未知房型';
        },
    },
    async mounted() {
        this.worker = JSON.parse(localStorage.getItem("worker"))
        let { data: res } = await getRoomByHotelId(this.worker.hotelId)
        this.currentRoom = res.result
        // 模拟获取房型数据
        let { data: types } = await getAllType()
        this.roomTypes = types.result
        //获取用户列表
        let { data: r } = await getUsers()
        this.userList = r.result
    }
};
</script>

<style scoped>
.full-width {
    width: 100%;
}

.user-item {
    display: flex;
    justify-content: space-between;
    padding: 8px 0;
}

.room-management {
    padding: 20px;
}

.operation-bar {
    margin-bottom: 20px;
    display: flex;
    gap: 15px;
}

.el-tag {
    cursor: pointer;
    transition: opacity 0.3s;
}

.el-tag:hover {
    opacity: 0.8;
}
</style>