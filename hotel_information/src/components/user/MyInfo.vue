<template>
    <div class="form-container">
        <el-card class="form-card" shadow="hover">
            <div slot="header" class="card-header">
                <span class="title">个人信息修改</span>
                <el-button type="primary" size="small" @click="submitForm" :loading="submitting">
                    保存修改
                </el-button>
            </div>

            <el-form :model="form" :rules="rules" ref="userForm" label-position="top">

                <!-- 真实姓名 -->
                <el-form-item label="姓名" prop="name">
                    <el-input v-model="form.name" placeholder="请输入姓名" maxlength="10" show-word-limit>
                        <template slot="prefix">
                            <i class="el-icon-edit"></i>
                        </template>
                    </el-input>
                </el-form-item>

                <el-form-item label="年龄" prop="age">
                    <el-input type="number" v-model="form.age" placeholder="请输入年龄" maxlength="3">
                        <template slot="prefix">
                            <i class="el-icon-message"></i>
                        </template>
                    </el-input>
                </el-form-item>

                <!-- 联系电话 -->
                <el-form-item label="联系电话" prop="phone">
                    <el-input v-model="form.phone" placeholder="请输入联系电话" maxlength="20">
                        <template slot="prefix">
                            <i class="el-icon-mobile-phone"></i>
                        </template>
                    </el-input>
                </el-form-item>

                <el-form-item label="身份证" prop="cardId">
                    <el-input v-model="form.cardId" placeholder="请输入身份证" maxlength="18">
                        <template slot="prefix">
                            <i class="el-icon-message"></i>
                        </template>
                    </el-input>
                </el-form-item>

                <el-form-item label="邮件" prop="email">
                    <el-input v-model="form.email" placeholder="邮件地址" maxlength="30">
                        <template slot="prefix">
                            <i class="el-icon-message"></i>
                        </template>
                    </el-input>
                </el-form-item>

                <el-form-item label="性别" prop="sex">
                    <el-select v-model="form.sex" placeholder="请选择性别" required>
                        <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value">
                        </el-option>
                    </el-select>
                </el-form-item>

            </el-form>
        </el-card>
        <!-- 修改个人信息改为用户个人 -->
        <el-card class="updateMyAvatar">
            <el-upload action="http://127.0.0.1:8888/user/updateMyAvatar" list-type="picture-card" :on-success="setUrl"
                :limit="1" :data="uploadAvatarData" ref='upload' :before-upload="beforeUpload">
                <i class="el-icon-plus"></i>
            </el-upload>
            <el-dialog :visible.sync="dialogVisible">
                <img width="100%" :src="form.avatar" alt="">
            </el-dialog>
        </el-card>

    </div>
</template>

<script>
import { updateMyInfo } from '@/api/UserAPI';
export default {
    name: 'InnovationSystemUpdateMyInfo',
    data() {
        // 自定义验证规则
        const validatePhone = (rule, value, callback) => {
            if (value && !/^1[3-9]\d{9}$/.test(value)) {
                callback(new Error('请输入有效的手机号码'))
            } else {
                callback()
            }
        }
        return {
            options: [
                {
                    value: 1,
                    label: '男'
                },
                {
                    value: 2,
                    label: '女'
                }],
            submitting: false,
            form: {
                userId: '',
                username: '',
                password: '',
                name: '',
                phone: '',
                cardId: '',
                avatar: '',
                email: '',
                age: '',
                sex: ''
            },
            dialogVisible: false,
            rules: {
                name: [
                    { required: true, message: '真实姓名不能为空', trigger: 'blur' },
                    { min: 2, max: 10, message: '长度在2到10个字符', trigger: 'blur' }
                ],
                age: [
                    { required: true, message: '年龄不能为空', trigger: 'blur' },
                ],
                email: [
                    { required: true, message: '邮件地址不能为空', trigger: 'blur' },
                ],
                phone: [
                    { validator: validatePhone, trigger: 'blur' }
                ],
                cardId: [
                    { required: true, message: '身份证不能为空', trigger: 'blur' },
                    { min: 18, max: 18, message: '身份证格式错误', trigger: 'blur' }
                ],
                sex: [
                    { required: true, message: '性别不能为空', trigger: 'blur' },
                ],
            }
        }
    },

    mounted() {

    },
    computed: {
        uploadAvatarData() {
            return {
                userId: this.form.userId
            }
        }
    },
    methods: {
        // 提交表单
        submitForm() {
            this.$refs.userForm.validate(async valid => {
                if (valid) {
                    this.submitting = true
                    let isEmpty = this.$infoRule(this.form)
                    if (isEmpty == true) {
                        this.$message.error("信息不完整!")
                        this.submitting = false
                        return;
                    }
                    if (this.form.age < 0 || this.form.age > 100) {
                        this.$message.error("年龄不符合!")
                        this.submitting = false
                        return;
                    }
                    let { data: res } = await updateMyInfo(this.form)
                    if (res.success) {
                        localStorage.setItem("user", JSON.stringify(this.form));
                        this.$message.success("信息修改成功!")
                        this.submitting = false
                    } else {
                        this.submitting = false
                        this.$message.error(res.msg)
                    }
                }
            })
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
        handleRemove(file, fileList) {
            this.form.avatar = ''
        },
        setUrl(response, file, fileList) {
            this.form.avatar = response
            this.$message.success("头像已修改!")
            localStorage.setItem("user", JSON.stringify(this.form));
        },
        handlePictureCardPreview(file) {
            this.form.avatar = file;
        },
    },
    created() {
        this.form = JSON.parse(localStorage.getItem("user"))
    }
};
</script>
<style lang="less" scoped>
.form-card {
    background: linear-gradient(145deg, #ffffff 0%, #f8f9fa 100%);
    animation: cardBorder 6s ease infinite;

    @keyframes cardBorder {
        0% {
            border-image-slice: 1;
        }

        50% {
            border-image-slice: 30;
        }

        100% {
            border-image-slice: 1;
        }
    }
}

.el-input {
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);

    &:hover {
        box-shadow: 0 2px 8px rgba(64, 201, 255, 0.15);
    }

    &__inner {
        border-radius: 8px;
        border: 1px solid #e4e7ed;

        &:focus {
            border-color: #40c9ff;
            box-shadow: 0 0 0 2px rgba(64, 201, 255, 0.2);
        }
    }

    &__prefix i {
        color: #40c9ff;
        transition: color 0.3s;
    }
}

.el-form-item__label {
    font-weight: 600;
    color: #606266;
    letter-spacing: 0.5px;

    &::after {
        content: "*";
        color: #ff4d4f;
        margin-left: 4px;
    }
}

.el-button--primary {
    // background: linear-gradient(45deg, #40c9ff, #e81cff);
    background-image: linear-gradient(120deg, #89f7fe 0%, #66a6ff 100%);
    border: none;
    position: relative;
    overflow: hidden;

    &::after {
        content: "";
        position: absolute;
        top: -50%;
        left: -50%;
        width: 200%;
        height: 200%;
        background: linear-gradient(45deg,
                transparent 35%,
                rgba(255, 255, 255, 0.3) 50%,
                transparent 65%);
        animation: buttonShine 2s infinite;
    }

    &:hover {
        transform: translateY(-2px);
        box-shadow: 0 8px 15px rgba(64, 201, 255, 0.3);
    }
}

@keyframes buttonShine {
    100% {
        transform: translate(50%, 50%);
    }
}

.updateMyAvatar {
    .el-upload {
        border: 2px dashed #40c9ff;
        background: rgba(64, 201, 255, 0.05);

        &:hover {
            border-color: #e81cff;
            background: rgba(232, 28, 255, 0.05);
        }

        i.el-icon-plus {
            color: #40c9ff;
            font-size: 24px;
            transition: all 0.3s;
        }
    }

    .el-upload-list__item {
        border-radius: 8px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }
}

.form-container {
    max-width: 800px;
    margin: 0 auto;
    padding: 20px;

    .form-card {
        border-radius: 8px;

        .card-header {
            display: flex;
            justify-content: space-between;
            align-items: center;

            .title {
                font-size: 18px;
                font-weight: 500;
                color: #303133;
            }
        }

        .el-form-item {
            margin-bottom: 22px;

            &::v-deep .el-form-item__label {
                padding-bottom: 8px;
                font-weight: 500;
                color: #606266;
            }
        }

        .el-input__prefix {
            display: flex;
            align-items: center;
            padding: 0 8px;

            i {
                font-size: 16px;
                color: #c0c4cc;
            }
        }
    }
}

.updateAvatar {
    margin: 10px auto;
    width: 800px;
    height: 200px;
}
</style>