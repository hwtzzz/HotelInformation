<template>
    <div class="hotel-maintenance">
        <!-- 表单结构参考网页4的最佳实践 -->
        <el-form :model="formData" :rules="rules" ref="hotelForm" label-width="120px" label-position="top"
            class="form-container">
            <!-- 基础信息模块 -->
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="酒店名称" prop="hotelName">
                        <el-input v-model.trim="formData.hotelName" placeholder="请输入酒店全称" clearable maxlength="50"
                            show-word-limit></el-input>
                    </el-form-item>

                    <el-form-item label="联系电话" prop="phone">
                        <el-input v-model.number="formData.phone" placeholder="11位手机号码" maxlength="11" show-word-limit>
                            <template #prepend>+86</template>
                        </el-input>
                    </el-form-item>

                    <el-form-item label="星级评定" prop="star">
                        <el-select v-model="formData.star" placeholder="请选择星级" clearable>
                            <el-option v-for="n in 5" :key="n" :label="`${n}星级`" :value="n"></el-option>
                        </el-select>
                    </el-form-item>
                </el-col>

                <el-col :span="12">
                    <el-form-item label="酒店图片" prop="hotelImage">
                        <el-upload action="http://127.0.0.1:8888/hotel/updateHotelImage" list-type="picture-card"
                            :on-success="setUrl" :limit="1" :data="uploadAvatarData" ref='upload'
                            :before-upload="beforeUpload">
                            <i class="el-icon-plus"></i>
                        </el-upload>
                        <el-dialog :visible.sync="dialogVisible">
                            <img width="100%" :src="formData.hotelImage" alt="">
                        </el-dialog>
                    </el-form-item>
                </el-col>
            </el-row>

            <!-- 详细信息模块 -->
            <el-form-item label="酒店地址" prop="address">
                <el-select v-model="formData.regionId" placeholder="请选择地区" required>
                    <el-option v-for="item in regionOptions" :key="item.regionId" :label="item.name"
                        :value="item.regionId">
                    </el-option>
                </el-select>
                <el-input v-model.trim="formData.address" placeholder="详细地址" class="address-detail" maxlength="100"
                    show-word-limit></el-input>
            </el-form-item>

            <el-form-item label="酒店描述" prop="hotelDesc">
                <el-input v-model.trim="formData.hotelDesc" type="textarea" :rows="4" placeholder="300字以内酒店特色描述"
                    maxlength="300" show-word-limit></el-input>
            </el-form-item>

            <el-row :gutter="20">
                <el-col :span="8">
                    <el-form-item prop="hotelTime" label="开放时间">
                        <el-input v-model.trim="formData.hotelTime" placeholder="例：入住14:00 退房12:00" maxlength="50"
                            show-word-limit></el-input>
                    </el-form-item>
                </el-col>
                <el-col :span="8">
                    <el-form-item prop="totalRooms" label="房间总数">
                        <el-input-number v-model="formData.totalRooms" :min="1" :max="999"
                            controls-position="right"></el-input-number>
                    </el-form-item>
                </el-col>
            </el-row>

            <!-- 表单操作 -->
            <el-form-item class="form-actions">
                <el-button type="primary" @click="submitForm">提交修改</el-button>
                <el-button @click="resetForm">还原内容</el-button>
            </el-form-item>
        </el-form>
    </div>
</template>

<script>
import { getHotelById, updateMyHotel } from '@/api/HotelAPI';
import { getAllRegion } from '@/api/RegionAPI';

export default {
    data() {
        // 自定义验证规则（参考网页4的验证实践）
        const validatePhone = (rule, value, callback) => {
            if (!/^1[3-9]\d{9}$/.test(value)) {
                callback(new Error('请输入有效的11位手机号码'));
            } else {
                callback();
            }
        };

        return {
            dialogVisible: false,
            worker: '',
            formData: {
                hotelId: null,
                hotelName: '',
                hotelDesc: '',
                address: '',
                phone: '',
                star: 3,
                hotelTime: '',
                totalRooms: 50,
                hotelImage: '',
                regionId: 0,
                applyStatus: 1
            },
            originalData: null,
            regionOptions: [], // 从接口获取地区数据
            rules: {
                hotelName: [
                    { required: true, message: '酒店名称不能为空', trigger: 'blur' },
                    { min: 2, max: 50, message: '长度在2-50个字符', trigger: 'blur' }
                ],
                phone: [
                    { required: true, message: '联系电话不能为空', trigger: 'blur' },
                    { validator: validatePhone, trigger: 'blur' }
                ],
                star: [
                    { required: true, message: '请选择星级评定', trigger: 'change' }
                ],
                address: [
                    { required: true, message: '详细地址不能为空', trigger: 'blur' }
                ],
                hotelDesc: [
                    { required: true, message: '请填写酒店描述', trigger: 'blur' },
                    { max: 300, message: '描述内容不超过300字', trigger: 'blur' }
                ]
            }
        };
    },
    computed: {
        uploadAvatarData() {
            return {
                hotelId: this.worker.hotelId
            }
        }
    },
    methods: {
        // 表单提交（参考网页4的提交验证）
        submitForm() {
            this.$refs.hotelForm.validate(async valid => {
                if (valid) {
                    let { data: res } = await updateMyHotel(this.formData)
                    if (res.success) {
                        this.originalData = JSON.parse(JSON.stringify(res.result)); // 深拷贝原始数据
                        this.$message.success("信息修改成功")
                    } else {
                        this.$message.error(res.msg)
                    }
                } else {
                    this.$message.warning('请完善表单信息');
                    return false;
                }
            });
        },
        resetForm() {
            // 还原为原始数据（带对象深拷贝）
            this.formData = JSON.parse(JSON.stringify(this.originalData));
            // 清除验证状态（参考网页7）
            this.$nextTick(() => {
                this.$refs.hotelForm.clearValidate();
            });
        },
        beforeUpload(file) {
            const isJPG = file.type === 'image/jpeg' || file.type === 'image/png';
            const isLt2M = file.size / 1024 / 1024 < 10;

            if (!isJPG) {
                this.$message.error('上传头像图片只能是 JPG或PNG 格式!');
            }
            if (!isLt2M) {
                this.$message.error('上传头像图片大小不能超过 10MB!');
            }
            return isJPG && isLt2M;
        },
        setUrl(response, file, fileList) {
            this.formData.hotelImage = response
            this.originalData.hotelImage = response;
            this.$message.success("酒店图片已修改!")
        },
        handlePictureCardPreview(file) {
            this.formData.hotelImage = file;
            this.originalData.hotelImage = file;
        },
    },
    async mounted() {
        this.worker = JSON.parse(localStorage.getItem("worker"))
        let { data: res } = await getHotelById(this.worker.hotelId)
        this.formData = res.result
        this.originalData = JSON.parse(JSON.stringify(res.result)); // 深拷贝原始数据
        // 初始化地区数据
        let { data: r } = await getAllRegion()
        this.regionOptions = r.result
    }
};
</script>

<style scoped>
.form-container {
    max-width: 1200px;
    margin: 10px auto;
    padding: 30px;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.address-detail {
    margin-top: 10px;
}

.form-actions {
    text-align: center;
}

.el-tag {
    margin-left: 15px;
}
</style>