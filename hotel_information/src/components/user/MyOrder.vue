<template>
    <div class="order-container">
        <!-- 骨架屏加载状态 -->
        <div v-if="loading" class="skeleton-loader">
            <div v-for="n in 3" :key="n" class="skeleton-card"></div>
        </div>

        <!-- 订单列表 -->
        <transition-group name="staggered-fade" tag="div" class="order-list">
            <div v-for="order in orders" :key="order.orderId" class="order-card">
                <!-- 订单头部 -->
                <div class="order-header">
                    <div class="header-left">
                        <h3 class="order-id">订单号：#{{ order.orderId }}</h3>
                        <span class="hotel-name">酒店名：{{ order.hotelName }}</span>
                    </div>
                    <span :class="['status-tag', statusClass(order.orderStatus)]">
                        <span class="status-pulse"></span>
                        {{ statusText(order.orderStatus) }}
                    </span>
                </div>

                <!-- 订单主体 -->
                <div class="order-body">
                    <div class="info-grid">
                        <div class="info-item">
                            <span class="label">入住日期</span>
                            <span class="value highlight">{{ order.checkinDate }}</span>
                        </div>
                        <div class="info-item">
                            <span class="label">退房日期</span>
                            <span class="value highlight">{{ order.checkoutDate }}</span>
                        </div>
                        <div class="info-item">
                            <span class="label">房型信息</span>
                            <span class="value">{{ order.typeName }} ({{ order.size }})</span>
                        </div>
                        <div class="info-item">
                            <span class="label">订单创建</span>
                            <span class="value">{{ formatDate(order.createdAt) }}</span>
                        </div>
                    </div>

                    <div class="price-section">
                        <span class="total-label">房间价格</span>
                        <span class="total-price">¥{{ order.totalPrice }}</span>
                    </div>
                    <div class="price-section">
                        <span class="total-label">服务：{{ order.orderServiceList }}</span>
                        <span class="total-price">¥{{ order.orderServicePrice }}</span>
                    </div>
                </div>

                <!-- 交互功能区 -->
                <div class="action-area">


                    <el-button v-if="order.orderStatus === 1 || order.orderStatus === 2" class="rate-btn glow-effect"
                        @click="openBookingService(order)" type="primary" size="small"
                        style="margin-top: 10px;float:right;margin-left: 10px;">
                        服务预约
                    </el-button>

                    <el-button v-if="order.orderStatus === 1" class="rate-btn glow-effect"
                        @click="cancel(order)" type="danger" size="small"
                        style="margin-top: 10px;float:right;">
                        取消预约
                    </el-button>

                    <el-button v-if="order.orderStatus === 3" class="rate-btn glow-effect"
                        @click="openRatingModal(order)" type="success" size="small"
                        style="margin-top: 10px;float:right;">
                        立即评价
                    </el-button>

                    <div v-if="order.orderStatus === 4" class="rating-display">
                        <div class="star-wrapper">
                            订单评分：<span v-for="n in 5" :key="n" class="star"
                                :class="{ filled: n <= order.star }">★</span>
                        </div>
                        <p class="comment">订单评价：{{ order.appraise }}</p>
                    </div>
                </div>
            </div>
        </transition-group>


        <el-dialog title="订单评价" :visible.sync="showApprise">
            <el-form :model="form">
                <el-form-item label="评价内容" :label-width="formLabelWidth">
                    <el-input v-model="form.appraise" autocomplete="off" type="textarea" :row="3" maxlength="200"
                        show-word-limit></el-input>
                </el-form-item>
                <el-form-item label="评分" :label-width="formLabelWidth">
                    <el-rate v-model="form.star" show-text style="margin-top: 10px;"></el-rate>
                </el-form-item>
            </el-form>
            <div slot="footer" class="dialog-footer">
                <el-button @click="showApprise = false">取 消</el-button>
                <el-button type="primary" @click="submitRating()">确 定</el-button>
            </div>
        </el-dialog>

        <el-dialog title="服务预约" :visible.sync="bookingServiceVisible">
            <el-form :model="bookingForm">
                <el-form-item label="选择服务" :label-width="formLabelWidth">
                    <el-select v-model="bookingForm.serviceId" placeholder="请选择服务">
                        <el-option :label="item.serviceName + ':' + item.price + '￥'" :key="item.serviceId"
                            :value="item.serviceId" v-for="item in serviceList"></el-option>
                    </el-select>
                </el-form-item>
            </el-form>
            <div slot="footer" class="dialog-footer">
                <el-button @click="bookingServiceVisible = false">取 消</el-button>
                <el-button type="primary" @click="bookingServiceSubmit">确 定</el-button>
            </div>
        </el-dialog>

    </div>
</template>

<script>
import { cancelOrder, getMyOrder, updateOrderAppraise } from '@/api/OrderAPI'
import { addServiceOrder } from '@/api/OrderServiceAPI'
import { getServiceList } from '@/api/ServiceAPI'
export default {
    data() {
        return {
            loading: false,
            formLabelWidth: '120px',
            orders: [],
            showApprise: false,
            form: {
                star: 0,
                appraise: ''
            },
            currentOrder: null,
            bookingServiceVisible: false,
            serviceList: [],
            bookingForm: {
                orderId: '',
                serviceId: ''
            }
        }
    },
    methods: {
        async cancel(order){
            let {data:res} = await cancelOrder(order.orderId)
            if (res.success) {
                this.orders = res.result
                this.$message.success("预约已取消!")
            }else{
                this.$message.error(res.msg)
            }
        },
        async bookingServiceSubmit() {
            if (this.bookingForm.serviceId == '') {
                this.$message.error("请选择服务!")
            } else {
                let a = this.bookingForm
                let { data: res } = await addServiceOrder(a)
                if (res.success) {
                    this.$message.success("服务预约成功!")
                    this.bookingServiceVisible = false
                } else {
                    this.$message.error(res.msg)
                }
            }
        },
        async openBookingService(order) {
            this.bookingForm = {
                orderId: order.orderId,
                serviceId: ''
            }
            let { data: r } = await getServiceList(order.hotelId)
            this.serviceList = r.result
            this.bookingServiceVisible = true
            this.currentOrder = order
        },
        statusClass(status) {
            return {
                1: 'status-pending',
                2: 'status-active',
                3: 'status-completed',
                4: 'status-rated'
            }[status]
        },
        statusText(status) {
            return ['', '预定中', '已入住', '已退房', '已评价'][status]
        },
        formatDate(dateString) {
            const options = { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' }
            return new Date(dateString).toLocaleString('zh-CN', options)
        },
        openRatingModal(order) {
            this.currentOrder = order
            this.showApprise = true
        },
        async submitRating() {
            const index = this.orders.findIndex(o => o.orderId === this.currentOrder.orderId)
            this.orders.splice(index, 1, {
                ...this.currentOrder,
                orderStatus: 4,
                star: this.form.star,
                appraise: this.form.appraise
            })
            let { data: res } = await updateOrderAppraise(this.form.star, this.form.appraise, this.currentOrder.orderId)
            if (res.success) {
                this.$message.success("评价成功!")
                this.closeModal()
            } else {
                this.$message.error(res.msg)
            }
        },
        closeModal() {
            this.showApprise = false
            this.form.star = 0
            this.form.appraise = ''
        },
        handleCommentInput(e) {
            this.comment = e.target.value.slice(0, 200)
        }
    },
    async created() {
        let user = JSON.parse(localStorage.getItem("user"))
        let { data: res } = await getMyOrder(user.userId)
        this.orders = res.result
    }
}
</script>

<style scoped>
.rating-display {
    padding: 10px;
}

.order-header {
    display: flex;
    justify-content: space-between;
}

/* 新增颜色体系 */
:root {
    --primary-blue: #2a7de1;
    --status-green: #20c997;
    --warning-orange: #fd7e14;
    --rated-purple: #845ef7;
}

/* 卡片背景分层 */
.order-card {
    background: linear-gradient(145deg,
            rgba(255, 255, 255, 0.95) 0%,
            rgba(245, 247, 250, 0.95) 100%);
    border: 1px solid rgba(0, 0, 0, 0.08);
}

/* 状态标签颜色升级 */
.status-pending {
    background: linear-gradient(135deg, #e8f4ff, #c3dcff);
    color: var(--primary-blue);
}

.status-active {
    background: linear-gradient(135deg, #e6fcf5, #b2f3e1);
    color: var(--status-green);
}

.status-completed {
    background: linear-gradient(135deg, #fff3e0, #ffe0b3);
    color: var(--warning-orange);
}

.status-rated {
    background: linear-gradient(135deg, #f8f0ff, #e6d6ff);
    color: var(--rated-purple);
}

/* 价格区块突出显示 */
.price-section {
    background: linear-gradient(135deg,
            rgba(42, 125, 225, 0.05) 0%,
            rgba(255, 255, 255, 0.1) 100%);
    border: 1px solid rgba(42, 125, 225, 0.1);
}

/* 新增悬停特效 */
.order-card:hover {
    transform: translateY(-3px) rotateZ(1deg);
    box-shadow: 0 15px 30px rgba(42, 125, 225, 0.1);
}

/* 弹窗整体样式 */
.rating-modal {
    background: rgba(0, 0, 0, 0.4);
    backdrop-filter: blur(5px);
}

.modal-content {
    width: 480px;
    border-radius: 20px;
    background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
    box-shadow: 0 12px 40px rgba(0, 0, 0, 0.2);
}

/* 星级评分特效 */
.star {
    color: yellow;
}

.star-rating button {
    position: relative;
    font-size: 36px;
    margin: 0 8px;
    transition: all 0.3s ease;
}

.star-outer {
    color: #ffd700;
    position: absolute;
}

.star-inner {
    color: #ffd700;
    opacity: 0;
    transition: opacity 0.3s;
}

button.active .star-inner {
    opacity: 1;
}

button.animated {
    animation: starBounce 0.5s ease;
}

@keyframes starBounce {
    0% {
        transform: scale(1);
    }

    50% {
        transform: scale(1.3);
    }

    100% {
        transform: scale(1);
    }
}

/* 输入区域优化 */
.comment-input textarea {
    min-height: 100px;
    border: 1px solid #e0e0e0;
    border-radius: 12px;
    padding: 15px;
    transition: border-color 0.3s;
}

.input-footer {
    display: flex;
    justify-content: space-between;
    margin-top: 10px;
    color: #666;
}

/* 基础容器 */
.order-container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 2rem;
}

/* 骨架屏加载动画 */
@keyframes skeleton-loading {
    0% {
        background-position: 100% 50%;
    }

    100% {
        background-position: 0 50%;
    }
}

.skeleton-card {
    height: 180px;
    margin-bottom: 1.5rem;
    background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
    background-size: 400% 100%;
    animation: skeleton-loading 1.5s ease-in-out infinite;
    border-radius: 12px;
}

/* 订单卡片 */
.order-card {
    background: #fff;
    border-radius: 16px;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
    margin-bottom: 1.5rem;
    padding: 1.5rem;
    transition: all 0.4s cubic-bezier(0.23, 1, 0.32, 1);
    position: relative;
    overflow: hidden;
}

.order-card:hover {
    transform: translateY(-5px) rotateX(2deg);
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.12);
}

/* 状态标签 */
.status-tag {
    padding: 6px 16px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 500;
    display: inline-flex;
    align-items: center;
    position: relative;
    height: 20px;
}

.status-pulse {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    margin-right: 8px;
    animation: pulse 1.5s infinite;
}

@keyframes pulse {
    0% {
        box-shadow: 0 0 0 0 rgba(0, 0, 0, 0.2);
    }

    70% {
        box-shadow: 0 0 0 8px rgba(0, 0, 0, 0);
    }

    100% {
        box-shadow: 0 0 0 0 rgba(0, 0, 0, 0);
    }
}

/* 信息网格布局 */
.info-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
    gap: 1.2rem;
    padding: 1rem 0;
}

.info-item {
    display: flex;
    justify-content: space-between;
    padding: 0.8rem;
    background: rgba(240, 240, 240, 0.15);
    border-radius: 8px;
    transition: background 0.3s ease;
}

.info-item:hover {
    background: rgba(240, 240, 240, 0.3);
}

/* 价格区块 */
.price-section {
    margin-top: 1.5rem;
    padding: 1.2rem;
    background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
    border-radius: 12px;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.total-price {
    font-size: 1.4rem;
    color: #ff4d4d;
    font-weight: 700;
    position: relative;
}

.total-price::after {
    content: '';
    position: absolute;
    bottom: -2px;
    left: 0;
    width: 100%;
    height: 2px;
    background: linear-gradient(90deg, #ff4d4d 0%, transparent 100%);
}

/* 按钮特效 */
.glow-effect {
    position: relative;
    overflow: hidden;
    transition: all 0.3s ease;
}

.glow-effect .glow {
    position: absolute;
    top: 50%;
    left: 50%;
    width: 200%;
    height: 200%;
    background: radial-gradient(circle, rgba(255, 255, 255, 0.15) 0%, rgba(255, 255, 255, 0) 70%);
    transform: translate(-50%, -50%);
    opacity: 0;
    transition: opacity 0.3s;
}

.glow-effect:hover .glow {
    opacity: 1;
}

/* 星级评分 */
.star-btn {
    transition: all 0.3s ease;
    transform-origin: center;
}

.star-btn:hover {
    transform: scale(1.2) rotate(12deg);
}

/* 入场动画 */
.staggered-fade-enter-active {
    animation: cardEntrance 0.6s cubic-bezier(0.23, 1, 0.32, 1);
}

@keyframes cardEntrance {
    from {
        opacity: 0;
        transform: translateY(40px) scale(0.95);
    }

    to {
        opacity: 1;
        transform: translateY(0) scale(1);
    }
}

@media (max-width: 768px) {
    .order-card {
        margin: 0 12px 24px;
        border-radius: 24px;
    }

    .info-grid {
        grid-template-columns: 1fr;
    }
}
</style>