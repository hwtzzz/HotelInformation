<template>
    <div class="hotel-management">

        <el-breadcrumb separator="/" style="height: 35px;" separator-class="el-icon-arrow-right">
            <el-breadcrumb-item :to="'/adminHome'">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ this.$route.meta.title }}</el-breadcrumb-item>
        </el-breadcrumb>

        <!-- 搜索栏和操作按钮 -->
        <div class="operation-bar">
            <el-input v-model="searchKey" placeholder="输入酒店名称搜索" style="width: 300px" clearable @clear="handleSearch" />
            <!-- <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button> -->
            <el-button type="success" icon="el-icon-plus" @click="handleAdd">新增酒店</el-button>
        </div>

        <!-- 数据表格 -->
        <el-table :data="filteredHotels" border style="width: 100%">
            <el-table-column prop="hotelImage" label="酒店图片" width="120">
                <template slot-scope="scope">
                    <img :src="scope.row.hotelImage" alt="" srcset="" width="90px" height="90px">
                </template>
            </el-table-column>
            <el-table-column prop="hotelName" label="酒店名称" width="180" />
            <el-table-column prop="hotelDesc" label="酒店描述" />
            <el-table-column prop="address" label="地址" width="250" />
            <el-table-column prop="phone" label="联系电话" width="130" />
            <el-table-column prop="star" label="星级" width="150">
                <template slot-scope="scope">
                    <el-rate v-model="scope.row.star" :max="5" disabled />
                </template>
            </el-table-column>
            <el-table-column prop="regionId" label="所属地区" width="80">
                <template slot-scope="scope">
                    {{ getRegion(scope.row.regionId) }}
                </template>
            </el-table-column>
            <el-table-column prop="totalRooms" label="房间数" width="100" />
            <el-table-column label="操作" width="300" fixed="right">
                <template slot-scope="scope">
                    <el-button size="mini" @click="handleEdit(scope.row)"
                        v-if="scope.row.applyStatus == 2">编辑</el-button>
                    <el-button size="mini" type="danger" @click="handleDelete(scope.row.hotelId)">删除</el-button>
                    <!-- <el-button size="mini" type="success" v-if="scope.row.applyStatus == 1"
                        @click="updateHotelStatus(scope.row, 2)">通过申请</el-button>
                    <el-button size="mini" type="danger" v-if="scope.row.applyStatus == 1"
                        @click="updateHotelStatus(scope.row, 3)">申请不通过</el-button> -->
                    <!-- <el-tag v-if="scope.row.applyStatus == 2" type="success" style="margin-left: 10px;">申请已通过</el-tag>
                    <el-tag v-if="scope.row.applyStatus == 3" type="danger" style="margin-left: 10px;">申请未通过</el-tag> -->
                </template>
            </el-table-column>
        </el-table>

        <!-- 新增/编辑对话框 -->
        <el-dialog :title="dialogType === 'add' ? '新增酒店' : '编辑酒店'" :visible.sync="dialogVisible" width="600px">
            <el-form ref="form" :model="currentHotel" :rules="rules" label-width="100px">
                <el-form-item label="酒店名称" prop="hotelName">
                    <el-input v-model="currentHotel.hotelName" />
                </el-form-item>
                <el-form-item label="酒店描述" prop="hotelDesc">
                    <el-input v-model="currentHotel.hotelDesc" type="textarea" rows="3" />
                </el-form-item>
                <el-form-item label="地址" prop="address">
                    <el-input v-model="currentHotel.address" />
                </el-form-item>
                <el-form-item label="联系电话" prop="phone">
                    <el-input v-model="currentHotel.phone" />
                </el-form-item>
                <el-form-item label="开放时间" prop="hotelTime">
                    <el-input v-model="currentHotel.hotelTime" />
                </el-form-item>
                <el-form-item label="星级" prop="star">
                    <el-rate v-model="currentHotel.star" :max="5" />
                </el-form-item>
                <el-form-item label="总房间数" prop="totalRooms">
                    <el-input-number v-model="currentHotel.totalRooms" :min="1" />
                </el-form-item>
                <el-form-item label="所属地区">
                    <el-select v-model="currentHotel.regionId" placeholder="请选择地区" required>
                        <el-option v-for="item in regionList" :key="item.regionId" :label="item.name"
                            :value="item.regionId">
                        </el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="申请状态">
                    <el-select v-model="currentHotel.applyStatus" placeholder="请选择地区" required>
                        <el-option v-for="item in status" :key="item.value" :label="item.label" :value="item.value">
                        </el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="酒店图片">
                    <el-upload action="http://127.0.0.1:8888/upload" list-type="picture-card"
                        :on-preview="handlePictureCardPreview" :on-remove="handleRemove" :on-success="setUrl" :limit="1"
                        ref='upload1'>
                        <i class="el-icon-plus"></i>
                    </el-upload>
                    <el-dialog :visible.sync="dialogVisible2">
                        <img width="100%" :src="currentHotel.hotelImage" alt="">
                    </el-dialog>
                </el-form-item>
            </el-form>
            <span slot="footer">
                <el-button @click="dialogVisible2 = false">取消</el-button>
                <el-button type="primary" @click="submitForm">确认</el-button>
            </span>
        </el-dialog>
    </div>
</template>

<script>
import { getAllHotel, addHotel, updateHotel, deleteHotel, searchHotel } from '@/api/HotelAPI'
import { getAllRegion } from '@/api/RegionAPI'
export default {
    data() {
        return {
            status: [
                {
                    value: 1,
                    label: '申请中'
                },
                {
                    value: 2,
                    label: '申请成功'
                },
                {
                    value: 3,
                    label: '申请失败'
                }],
            regionList: [],
            dialogVisible: false,
            formLabelWidth: '120px',
            searchKey: '',
            dialogVisible2: false,
            dialogType: 'add',
            currentHotel: this.emptyHotel(),
            regionMap: new Map(),
            hotels: [],
            rules: {
                hotelName: [{ required: true, message: '请输入酒店名称', trigger: 'blur' }],
                address: [{ required: true, message: '请输入地址', trigger: 'blur' }],
                phone: [
                    { required: true, message: '请输入联系电话', trigger: 'blur' },
                    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确' }
                ]
            }
        }
    },
    computed: {
        filteredHotels() {
            return this.hotels.filter(item =>
                item.hotelName.toLowerCase().includes(this.searchKey.toLowerCase())
            )
        }
    },
    methods: {
        async updateHotelStatus(row, status) {
            row.applyStatus = status
            let { data: res } = await updateHotel(row)
            if (res.success) {
                this.$message.success("修改成功!")
                this.hotels = res.result
            } else {
                this.$message.error(res.msg)
            }
        },
        getRegion(regionId) {
            return this.regionMap.get(regionId)?.name || '未知地区'
        },
        emptyHotel() {
            return {
                hotelName: '',
                hotelDesc: '',
                address: '',
                phone: '',
                star: 3,
                totalRooms: 50,
                hotelTime: '',
                hotelImage: '',
                region: '',
                applyStatus: 1
            }
        },
        async handleSearch() {
            if (this.searchKey == '') {
                let { data: res } = await getAllHotel()
                this.hotels = res.result
            } else {
                let { data: res } = await searchHotel(this.searchKey)
                this.hotels = res.result
            }
        },
        handleAdd() {
            this.dialogType = 'add'
            this.currentHotel = this.emptyHotel()
            this.dialogVisible = true
        },
        handleEdit(row) {
            this.dialogType = 'edit'
            this.currentHotel = { ...row }
            this.dialogVisible = true
        },
        handleDelete(id) {
            this.$confirm('确认删除该酒店？', '提示', {
                type: 'warning'
            }).then(async () => {
                let { data: res } = await deleteHotel(id)
                if (res.success) {
                    this.$message.success("删除酒店成功")
                } else {
                    this.$message.error(res.msg)
                }
            }).catch(() => { })
        },
        submitForm() {
            this.$refs.form.validate(valid => {
                if (valid) {
                    if (this.dialogType === 'add') {
                        const newId = this.hotels.length ? Math.max(...this.hotels.map(h => h.hotelId)) + 1 : 1
                        this.hotels.push({ ...this.currentHotel, hotelId: newId })
                    } else {
                        const index = this.hotels.findIndex(h => h.hotelId === this.currentHotel.hotelId)
                        this.hotels.splice(index, 1, this.currentHotel)
                    }
                    this.dialogVisible = false
                    this.$message.success('操作成功')
                }
            })
        },
        handleRemove(file, fileList) {
            this.currentHotel.hotelImage = ''
        },
        setUrl(response, file, fileList) {
            this.currentHotel.hotelImage = response
        },
        handlePictureCardPreview(file) {
            this.currentHotel.hotelImage = file;
            this.dialogVisible2 = true;
        },
    },
    async created() {
        let { data: res } = await getAllRegion()
        this.regionList = res.result
        this.regionMap = new Map(
            this.regionList.map(item => [item.regionId, item])
        )
        let { data: r } = await getAllHotel()
        this.hotels = r.result
    }
}
</script>

<style scoped>
.operation-bar {
    margin-bottom: 20px;
    display: flex;
    gap: 10px;
}
</style>