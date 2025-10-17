<template>
    <div class="home-container">

        <!-- 推荐轮播区 -->
        <div class="banner-section">
            <el-carousel height="480px" :interval="5000">
                <el-carousel-item v-for="(hotel, index) in featuredHotels" :key="index">
                    <div class="banner-item">
                        <img :src="hotel.hotelImage" class="banner-image">
                        <div class="banner-overlay">
                            <h2 class="hotel-name">{{ hotel.hotelName }}</h2>
                            <div class="hotel-info">
                                <el-rate v-model="hotel.star" disabled :colors="['#99A9BF', '#F7BA2A', '#FF9900']" />
                                <p class="address">
                                    <i class="el-icon-location"></i>
                                    {{ hotel.address }}
                                </p>
                            </div>
                        </div>
                    </div>
                </el-carousel-item>
            </el-carousel>
        </div>

        <!-- 搜索筛选区 -->
        <div class="search-section">
            <div class="search-card">
                <el-input v-model="searchKeyword" placeholder="输入酒店名称" prefix-icon="el-icon-search" clearable
                    @input="handleSearch" />
                <el-select v-model="selectedArea" placeholder="全部地区" @change="handleSearch">
                    <el-option label="全部" value="all" />
                    <el-option v-for="area in areaOptions" :key="area.regionId" :label="area.name"
                        :value="area.regionId" />
                </el-select>
            </div>
        </div>



        <!-- 酒店列表区 -->
        <div class="hotel-list">
            <div class="filter-bar">
                <el-radio-group v-model="sortType" @change="handleSortChange">
                    <el-radio-button label="default">推荐排序</el-radio-button>
                    <el-radio-button label="star">星级排序</el-radio-button>
                    <el-radio-button label="rooms">房间数排序</el-radio-button>
                </el-radio-group>
            </div>

            <div class="hotel-grid">
                <el-row :gutter="30">
                    <el-col v-for="hotel in filteredHotels" :key="hotel.hotelId" :xs="24" :sm="12" :md="8" :lg="8"
                        :xl="6">
                        <div class="hotel-card">
                            <div class="card-image">
                                <img :src="hotel.hotelImage" @click="viewDetail(hotel)">
                                <div class="image-badge">
                                    <span class="star-badge">{{ hotel.star }}星酒店</span>
                                    <span class="time-badge">{{ hotel.hotelTime }}</span>
                                </div>
                            </div>
                            <div class="card-content">
                                <h3 class="title">{{ hotel.hotelName }}</h3>
                                <p class="desc">{{ hotel.hotelDesc }}</p>
                                <div class="card-footer">
                                    <span class="price">¥ 588<span>起</span></span>
                                    <el-button type="primary" @click="bookNow(hotel.hotelId)"
                                        size="small">预订</el-button>
                                </div>
                            </div>
                        </div>
                    </el-col>
                </el-row>
            </div>
        </div>

        <el-dialog :visible.sync="dialogVisible" :title="hotel.hotelName" width="60%" custom-class="hotel-detail-dialog"
            @close="dialogVisible = false">

            <div class="dialog-content">
                <!-- 左侧图片区 -->
                <div class="image-section">
                    <img :src="hotel.hotelImage" class="hotel-image" alt="酒店图片">
                    <div class="image-tags">
                        <el-tag type="warning" effect="dark">{{ hotel.star }}星级酒店</el-tag>
                        <el-tag class="time-tag">{{ hotel.hotelTime }}</el-tag>
                    </div>
                </div>

                <!-- 右侧信息区 -->
                <div class="info-section">
                    <div class="info-block">
                        <h3 class="info-title"><i class="el-icon-office-building"></i> 酒店简介</h3>
                        <p class="desc-text">{{ hotel.hotelDesc }}</p>
                    </div>

                    <el-divider></el-divider>

                    <div class="info-grid">
                        <div class="grid-item">
                            <i class="el-icon-location-outline"></i>
                            <div>
                                <label>地址</label>
                                <p>{{ hotel.address }}</p>
                            </div>
                        </div>
                        <div class="grid-item">
                            <i class="el-icon-phone-outline"></i>
                            <div>
                                <label>电话</label>
                                <p>{{ hotel.phone }}</p>
                            </div>
                        </div>
                        <div class="grid-item">
                            <i class="el-icon-alarm-clock"></i>
                            <div>
                                <label>入住时间</label>
                                <p>{{ hotel.hotelTime }}</p>
                            </div>
                        </div>
                        <div class="grid-item">
                            <i class="el-icon-document"></i>
                            <div>
                                <label>房间总数</label>
                                <p>{{ hotel.totalRooms }}间</p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </el-dialog>

        <!-- 预订弹窗 -->
        <el-dialog title="选择入住时间" :visible.sync="bookingDialogVisible" width="600px" custom-class="booking-dialog">

            <el-form :model="bookingForm" :rules="rules" ref="bookingForm">
                <!-- 入住/离店时间 -->
                <el-form-item label="入住日期" prop="checkInDate">
                    <el-date-picker v-model="bookingForm.checkinDate" type="date" placeholder="选择日期"
                        :picker-options="checkInOptions" value-format="yyyy-MM-dd">
                    </el-date-picker>
                </el-form-item>

                <el-form-item label="离店日期" prop="checkOutDate">
                    <el-date-picker v-model="bookingForm.checkoutDate" type="date" placeholder="选择日期"
                        :picker-options="checkOutOptions" value-format="yyyy-MM-dd">
                    </el-date-picker>
                </el-form-item>

                <!-- 房型选择 -->
                <el-form-item label="房型" prop="roomType">
                    <el-select v-model="bookingForm.roomTypeId">
                        <el-option v-for="(room, index) in roomTypeList" :key="index"
                            :label="getType(room.roomTypeId) + ' (¥' + room.price + ')'" :value="room.roomTypeId">
                        </el-option>
                    </el-select>
                </el-form-item>

            </el-form>

            <template #footer>
                <el-button @click="bookingDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="submitBooking">立即预约</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script>
import { getAllHotel } from '@/api/HotelAPI'
import { getAllRegion } from '@/api/RegionAPI'
import { getRoomType } from '@/api/RoomAPI'
import { getAllType } from '@/api/HotelAPI'
import { userAddBooking } from '@/api/OrderAPI'
import _ from 'lodash'

export default {
    data() {
        return {

            bookingForm: {
                checkinDate: '',
                checkoutDate: '',
                roomTypeId: '',
                hotelId: '',
                userId: '',
                roomId: '',
                totealPrice: '',
                orderStatus: 1,
                days: ''
            },
            hotels: [],          // 原始酒店数据
            featuredHotels: [],  // 轮播推荐数据
            areaOptions: [],     // 地区选项
            searchKeyword: '',   // 搜索关键词
            selectedArea: 'all', // 选中地区
            sortType: 'default', // 当前排序类型
            dialogVisible: false,
            bookingDialogVisible: false,
            hotel: {},            // 当前选中酒店
            rules: {
                checkinDate: [{ required: true, message: '请选择入住日期', trigger: 'blur' }],
                checkoutDate: [{ required: true, message: '请选择离店日期', trigger: 'blur' }],
                roomTypeId: [{ required: true, message: '请选择房型', trigger: 'change' }]
            },
            checkInOptions: {
                disabledDate: time => {
                    return time < Date.now() - 8.64e7 // 禁止选择今天之前的日期
                }
            },
            checkOutOptions: {
                disabledDate: time => {
                    if (this.bookingForm.checkInDate) {
                        return time < new Date(this.bookingForm.checkInDate)
                    }
                    return time < Date.now()
                }
            },
            roomTypeList: [],
            typeList: []
        }
    },
    computed: {
        // 综合过滤与排序后的酒店列表[6,8](@ref)
        filteredHotels() {
            let filtered = this.hotels

            // 1. 关键词过滤
            if (this.searchKeyword) {
                const keyword = this.searchKeyword.toLowerCase()
                filtered = filtered.filter(h =>
                    h.hotelName.toLowerCase().includes(keyword)
                )
            }

            // 2. 地区过滤
            if (this.selectedArea !== 'all') {
                filtered = filtered.filter(h =>
                    h.regionId === this.selectedArea
                )
            }

            // 3. 排序处理[9,11](@ref)
            return this.sortHotels(filtered)
        }
    },
    methods: {
        getType(roomTypeId) {
            return this.typeList.get(roomTypeId)?.typeName || '未知地区'
        },
        // 加载酒店数据
        async loadHotels() {
            const { data: res } = await getAllHotel()
            this.hotels = res.result
            this.featuredHotels = res.result.slice(0, 5)
            this.totalHotels = res.result.length
            let { data: r } = await getAllRegion()
            this.areaOptions = r.result
        },

        // 处理排序逻辑[9,11](@ref)
        sortHotels(list) {
            return [...list].sort((a, b) => {
                switch (this.sortType) {
                    case 'star':
                        return b.star - a.star
                    case 'rooms':
                        return b.totalRooms - a.totalRooms
                    default:
                        return a.hotelId - b.hotelId
                }
            })
        },

        // 搜索防抖处理[6,8](@ref)
        handleSearch: _.debounce(function () {
            this.$forceUpdate()
        }, 300),

        // 排序类型变更处理
        handleSortChange() {
            this.filteredHotels = this.sortHotels([...this.filteredHotels])
        },

        // 查看详情
        viewDetail(hotel) {
            this.hotel = hotel
            this.dialogVisible = true
        },

        // 预订逻辑保持不变
        async bookNow(hotelId) {
            let user = JSON.parse(localStorage.getItem("user"))
            this.bookingDialogVisible = true
            this.bookingForm = {
                checkinDate: '',
                checkoutDate: '',
                roomTypeId: '',
                hotelId: hotelId,
                userId: user.userId,
                roomId: '',
                totealPrice: '',
                orderStatus: 1,
                days: ''
            }
            let { data: res } = await getRoomType(hotelId)
            this.roomTypeList = res.result
        },
        getDaysBetweenDates(date1, date2) {
            // 确保传入的是 Date 对象
            const d1 = new Date(date1);
            const d2 = new Date(date2);
            // 计算毫秒差并转换为天数
            const timeDiff = Math.abs(d2.getTime() - d1.getTime());
            const daysDiff = Math.ceil(timeDiff / (1000 * 60 * 60 * 24));
            return daysDiff;
        },
        async submitBooking() {
            this.$refs.bookingForm.validate(async valid => {
                if (valid) {
                    this.bookingForm.days = this.getDaysBetweenDates(this.bookingForm.checkinDate, this.bookingForm.checkoutDate)
                    const params = {
                        ...this.bookingForm
                    }
                    let { data: res } = await userAddBooking(params)
                    if (res.success) {
                        this.$message.success("预约成功!")
                    } else {
                        this.$message.error(res.msg)
                    }
                }
            })
        }
    },
    async created() {
        await this.loadHotels()
        const { data: res } = await getAllRegion()
        this.areaOptions = res.result
        let { data: r } = await getAllType()
        this.typeList = new Map(
            r.result.map(item => [item.roomTypeId, item])
        )
    }
}
</script>
<style lang="less" scoped>
.filter-bar {
    width: 95%;
    margin: 10px auto;
}

.hotel-grid {
    width: 95%;
    margin: 10px auto;
}

/* 轮播容器基础样式 */
.banner-item {
    position: relative;
    height: 100%;
    overflow: hidden;
    border-radius: 12px;
    /* 添加圆角 */
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
    /* 增加立体感 */
}

/* 图片样式优化 */
.banner-image {
    width: 100%;
    height: 480px;
    object-fit: cover;
    transition: transform 0.5s cubic-bezier(0.4, 0, 0.2, 1);
    /* 平滑缩放动画 */
}

/* 悬停动效 */
.banner-item:hover .banner-image {
    transform: scale(1.03);
}

/* 覆盖层渐变背景 */
.banner-overlay {
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    padding: 32px;
    background: linear-gradient(0deg, rgba(0, 0, 0, 0.7) 20%, transparent 100%);
}

/* 酒店名称样式 */
.hotel-name {
    color: #fff;
    font-size: 2.2rem;
    margin-bottom: 12px;
    text-shadow: 0 2px 4px rgba(0, 0, 0, 0.5);
    /* 文字阴影增强可读性 */
}

/* 地址信息样式 */
.address {
    color: rgba(255, 255, 255, 0.9);
    font-size: 1.1rem;
    margin: 8px 0;
    display: flex;
    align-items: center;
    gap: 8px;
}

/* 星级评分组件调整 */
.el-rate {
    --el-rate-height: 28px;
}

.el-rate__item {
    font-size: 24px;
}

/* 剩余房间标签样式 */
.room-status {
    position: absolute;
    top: 24px;
    right: 24px;
    font-size: 14px;
    padding: 8px 16px;
    background: rgba(0, 0, 0, 0.7);
    border: 1px solid rgba(255, 255, 255, 0.2);
}

/* 响应式适配 */
@media (max-width: 768px) {
    .banner-image {
        height: 360px;
    }

    .hotel-name {
        font-size: 1.8rem;
    }

    .banner-overlay {
        padding: 20px;
    }
}

.hotel-detail-dialog {
    border-radius: 12px;
    overflow: hidden;

    .dialog-content {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 30px;
        max-height: 70vh;
        overflow-y: auto;

        @media (max-width: 768px) {
            grid-template-columns: 1fr;
        }
    }

    .image-section {
        position: relative;

        .hotel-image {
            width: 100%;
            height: 350px;
            object-fit: cover;
            border-radius: 8px;
            transition: transform 0.3s;

            &:hover {
                transform: scale(1.02);
            }
        }

        .image-tags {
            position: absolute;
            bottom: 15px;
            left: 15px;
            display: flex;
            gap: 10px;

            .time-tag {
                background: rgba(255, 255, 255, 0.9);
                border: 1px solid #eee;
            }
        }
    }

    .info-section {
        .info-block {
            margin-bottom: 20px;

            .info-title {
                color: #2d8cf0;
                margin: 0 0 15px;

                i {
                    margin-right: 8px;
                }
            }

            .desc-text {
                line-height: 1.8;
                color: #666;
            }
        }

        .info-grid {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 20px;

            .grid-item {
                display: flex;
                align-items: center;
                padding: 15px;
                background: #f8f9fa;
                border-radius: 6px;
                transition: all 0.3s;

                &:hover {
                    transform: translateY(-3px);
                    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
                }

                i {
                    font-size: 24px;
                    color: #2d8cf0;
                    margin-right: 15px;
                }

                label {
                    display: block;
                    color: #999;
                    font-size: 12px;
                    margin-bottom: 5px;
                }

                p {
                    margin: 0;
                    color: #333;
                    font-weight: 500;
                }
            }
        }
    }

    ::v-deep .el-dialog__header {
        background: linear-gradient(135deg, #2d8cf0 0%, #1b65b9 100%);

        .el-dialog__title {
            color: white;
            letter-spacing: 1px;
        }

        .el-dialog__headerbtn {
            top: 15px;

            .el-dialog__close {
                color: white;
            }
        }
    }

    ::v-deep .el-dialog__footer {
        border-top: 1px solid #eee;
        padding: 15px 20px;
        text-align: right;
    }
}

.search-section {
    padding: 40px 0;

    .search-card {
        display: flex;
        // @include flex-center;
        max-width: 1200px;
        margin: 0 auto;
        border-radius: 8px;
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);

        .region-select {
            width: 220px;
        }

        .search-input {
            flex: 1;

            /deep/ .el-input-group__prepend {
                background: #fff;
            }
        }
    }
}

.hotel-card {
    transition: transform 0.3s;
    background: #fff;
    border-radius: 12px;
    overflow: hidden;
    margin-bottom: 30px;
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);

    &:hover {
        transform: translateY(-5px);

        .card-image img {
            transform: scale(1.05);
        }
    }

    .card-image {
        height: 240px;
        overflow: hidden;
        position: relative;

        img {
            width: 100%;
            height: 100%;
            object-fit: cover;
            transition: transform 0.3s;
        }

        .image-badge {
            position: absolute;
            bottom: 10px;
            left: 10px;

            span {
                display: block;
                padding: 4px 12px;
                margin: 4px 0;
                border-radius: 20px;
                background: rgba(0, 0, 0, 0.6);
                color: #fff;
                font-size: 12px;
            }
        }
    }

    .card-content {
        padding: 20px;

        .title {
            color: #2d3436;
            margin: 0 0 12px;
            font-size: 18px;
            @include text-ellipsis;
        }

        .desc {
            color: #636e72;
            height: 40px;
            line-height: 20px;
            @include multi-ellipsis(2);
        }

        .card-footer {
            @include flex-between;
            margin-top: 15px;
            display: flex;
            justify-content: space-between;

            .price {
                color: #ff6b6b;
                font-size: 20px;

                span {
                    font-size: 12px;
                    color: #999;
                }
            }
        }
    }
}
</style>