<template>
  <div id="box">
    <div class="card">

      <div class="title">
        酒店客房管理系统
      </div>

      <div class="wave-group" id="input1">
        <input required type="text" class="input" v-model="loginForm.username">
        <span class="bar"></span>
        <label class="label">
          <span class="label-char" style="--index: 0">用</span>
          <span class="label-char" style="--index: 1">户</span>
          <span class="label-char" style="--index: 2">名</span>
        </label>
      </div>

      <div class="wave-group" id="input2">
        <input required type="password" class="input" v-model="loginForm.password">
        <span class="bar"></span>
        <label class="label">
          <span class="label-char" style="--index: 0">密</span>
          <span class="label-char" style="--index: 1">码</span>
        </label>
      </div>

      <div class="radio-button-container">
        <div class="radio-button">
          <input type="radio" class="radio-button__input" v-model="loginForm.role" id="radio1" name="radio-group"
            value="user">
          <label class="radio-button__label" for="radio1">
            <span class="radio-button__custom"></span>
            用户
          </label>
        </div>
        <div class="radio-button">
          <input type="radio" class="radio-button__input" v-model="loginForm.role" id="radio2" name="radio-group"
            value="admin">
          <label class="radio-button__label" for="radio2">
            <span class="radio-button__custom"></span>
            管理员
          </label>
        </div>
        <div class="radio-button">
          <input type="radio" class="radio-button__input" v-model="loginForm.role" id="radio3" name="radio-group"
            value="worker">
          <label class="radio-button__label" for="radio3">
            <span class="radio-button__custom"></span>
            工作人员
          </label>
        </div>
      </div>


      <button class="login" @click="login">登录</button>
      <div class="toRegister" @click="toRegister">没有账号？去注册</div>
      <div class="applicationHotel" @click="openDialog">酒店入驻</div>
    </div>
    <!-- 酒店入驻申请弹窗 -->
    <el-dialog title="酒店入驻申请" :visible.sync="dialogVisible" width="700px" @close="handleClose">
      <el-form :model="formData" :rules="rules" ref="applyForm" label-width="120px" label-position="right">

        <!-- 酒店基础信息 -->
        <el-form-item label="酒店名称" prop="hotelName">
          <el-input v-model="formData.hotelName" placeholder="请输入营业执照登记名称" maxlength="50" show-word-limit></el-input>
        </el-form-item>

        <el-form-item label="酒店描述" prop="hotelDesc">
          <el-input type="textarea" :rows="3" v-model="formData.hotelDesc" placeholder="请输入200字以内的酒店特色描述"
            maxlength="300" show-word-limit></el-input>
        </el-form-item>

        <!-- 联系信息 -->
        <el-form-item label="酒店地址" prop="address">
          <el-input v-model="formData.address" placeholder="请填写详细地址（包含区/县）" class="address-input"></el-input>
        </el-form-item>

        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="formData.phone" placeholder="11位手机号码" maxlength="11"></el-input>
        </el-form-item>

        <!-- 经营信息 -->
        <el-form-item label="酒店星级" prop="star">
          <el-rate v-model="formData.star" :max="5" :colors="['#99A9BF', '#F7BA2A', '#FF9900']"></el-rate>
        </el-form-item>

        <el-form-item label="入住时间" prop="hotelTime">
          <el-input v-model="formData.hotelTime" placeholder="例如：入住14:00后，退房12:00前"></el-input>
        </el-form-item>

        <el-form-item label="总房间数" prop="totalRooms">
          <el-input-number v-model="formData.totalRooms" :min="1" :max="1000"
            controls-position="right"></el-input-number>
        </el-form-item>

        <!-- 地区选择 -->
        <el-form-item label="所在地区" prop="regionId">
          <el-select v-model="formData.regionId" placeholder="请选择">
            <el-option v-for="item in areaOptions" :key="item.regionId" :label="item.name" :value="item.regionId">
            </el-option>
          </el-select>
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">立即申请</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { userLogin } from '@/api/UserAPI';
import { adminLogin } from '@/api/AdminAPI';
import { workerLogin } from '@/api/WorkerAPI';
import { getAllRegion } from '@/api/RegionAPI';
import { applicationHotel } from '@/api/HotelAPI';
export default {
  name: 'CampusRecruitmentLogin',

  data() {
    return {
      imageVisible: false,
      dialogVisible: false,
      areaOptions: [],
      loginForm: {
        username: '',
        password: '',
        role: ''
      },
      formData: {
        hotelName: '',
        hotelDesc: '',
        address: '',
        phone: '',
        star: 3,
        hotelTime: '',
        totalRooms: 10,
        hotelImage: '',
        regionId: null
      },
      rules: {
        hotelName: [
          { required: true, message: '酒店名称不能为空', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在2到50个字符', trigger: 'blur' }
        ],
        phone: [
          { required: true, message: '联系电话不能为空', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
        ],
        address: [
          { required: true, message: '详细地址不能为空', trigger: 'blur' }
        ],
        hotelDesc: [
          { required: true, message: '酒店描述不能为空', trigger: 'blur' }
        ],
        hotelTime: [
          { required: true, message: '酒店时间不能为空', trigger: 'blur' }
        ],
        regionId: [
          { required: true, message: '请选择所在地区', trigger: 'change' }
        ]
      },
    };
  },

  mounted() {

  },

  methods: {
    // 提交申请
    async handleSubmit() {
      this.$refs.applyForm.validate(async valid => {
        if (valid) {
          let { data: res } = await applicationHotel(this.formData)
          if (res.success) {
            this.$message.success("申请成功!")
            this.dialogVisible = false
          } else {
            this.$message.error(res.msg)
          }
        }
      })
    },
    // 打开弹窗
    openDialog() {
      this.dialogVisible = true
    },
    // 关闭重置
    handleClose() {
      this.$refs.applyForm.resetFields()
    },
    toRegister() {
      this.$router.push('/register')
    },
    async login() {
      let a = this.loginForm
      if (a.username == '') {
        this.$message.error("请输入用户名")
        return;
      }
      if (a.password == '') {
        this.$message.error("请输入密码")
        return;
      }
      if (a.role == '') {
        this.$message.error("请选择角色")
        return;
      }
      //用户登录
      if (a.role == 'user') {
        let { data: res } = await userLogin(this.loginForm.username, this.loginForm.password)
        if (res.success) {
          this.$router.push('/userHome')
          localStorage.setItem("user", JSON.stringify(res.result));
          localStorage.setItem("usertype", a.role);
          return;
        } else {
          this.$message.error(res.msg)
        }
      }
      //管理员
      if (a.role == 'admin') {
        let { data: res } = await adminLogin(this.loginForm.username, this.loginForm.password)
        if (res.success) {
          localStorage.setItem("admin", JSON.stringify(res.result));
          localStorage.setItem("usertype", a.role);
          this.$router.push('/adminHome/user')
          return;
        } else {
          this.$message.error(res.msg)
          return;
        }
      }
      //酒店管理员
      if (a.role == 'worker') {
        let { data: res } = await workerLogin(this.loginForm.username, this.loginForm.password)
        if (res.success) {
          localStorage.setItem("worker", JSON.stringify(res.result));
          localStorage.setItem("usertype", a.role);
          this.$router.push('/adminHome/workerManager')
          return;
        } else {
          this.$message.error(res.msg)
          return;
        }
      }
    }
  },
  async created() {
    const { data: res } = await getAllRegion()
    this.areaOptions = res.result
  }
};
</script>
<style scoped>
.address-input {
  width: 400px;
}

.el-rate {
  margin-top: 8px;
}

#box {
  background: url("@/assets/bg.jpg") no-repeat center center fixed;
  width: 100%;
  height: 100%;
  position: fixed;
  background-size: 100% 100%;
}

.card {
  width: 650px;
  height: 550px;
  border-radius: 30px;
  background: rgba(224, 224, 224, 0.4);
  /* box-shadow: -5px -5px 10px #4e2e8c; */
  margin: 180px auto;
  position: relative;
}

.title {
  position: absolute;
  top: 80px;
  font-size: 35px;
  font-weight: 900;
  left: 155px;
  letter-spacing: 10px;
  color: white;
}

#input1,
#input2 {
  left: 175px;
}

#input1 {
  top: 180px;
}

#input2 {
  top: 250px;
}

.wave-group {
  position: absolute;
}

.wave-group .input {
  font-size: 16px;
  padding: 10px 10px 10px 5px;
  display: block;
  width: 300px;
  border: none;
  border-bottom: 1px solid #515151;
  background: transparent;
}

.wave-group .input:focus {
  outline: none;
}

.wave-group .label {
  color: #424040;
  font-size: 18px;
  font-weight: normal;
  position: absolute;
  pointer-events: none;
  left: 5px;
  top: 10px;
  display: flex;
}

.wave-group .label-char {
  transition: 0.2s ease all;
  transition-delay: calc(var(--index) * .05s);
}

.wave-group .input:focus~label .label-char,
.wave-group .input:valid~label .label-char {
  transform: translateY(-20px);
  font-size: 14px;
  color: white;
}

.wave-group .bar {
  position: relative;
  display: block;
  width: 300px;
}

.wave-group .bar:before,
.wave-group .bar:after {
  content: '';
  height: 2px;
  width: 0;
  bottom: 1px;
  position: absolute;
  background: white;
  transition: 0.2s ease all;
  -moz-transition: 0.2s ease all;
  -webkit-transition: 0.2s ease all;
}

.wave-group .bar:before {
  left: 50%;
}

.wave-group .bar:after {
  right: 50%;
}

.wave-group .input:focus~.bar:before,
.wave-group .input:focus~.bar:after {
  width: 50%;
}

.radio-button-container {
  width: 45%;
  display: flex;
  align-items: center;
  justify-content: space-around;
  gap: 24px;
  position: absolute;
  top: 340px;
  left: 180px;
}

.radio-button {
  display: inline-block;
  position: relative;
  cursor: pointer;
}

.radio-button__input {
  position: absolute;
  opacity: 0;
  width: 0;
  height: 0;
}

.radio-button__label {
  display: inline-block;
  padding-left: 30px;
  margin-bottom: 10px;
  position: relative;
  font-size: 15px;
  color: #201e1e;
  font-weight: 600;
  cursor: pointer;
  text-transform: uppercase;
  transition: all 0.3s ease;
  color: white;
}

.radio-button__custom {
  position: absolute;
  top: 0;
  left: 0;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  border: 2px solid #555;
  transition: all 0.3s ease;
}

.radio-button__input:checked+.radio-button__label .radio-button__custom {
  background-color: white;
  border-color: transparent;
  transform: scale(0.8);
  box-shadow: 0 0 20px white;
}

.radio-button__label:hover .radio-button__custom {
  transform: scale(1.2);
  border-color: white;
  box-shadow: 0 0 20px white;
}

.login {
  width: 200px;
  height: 50px;
  border-radius: 50px;
  cursor: pointer;
  border: 0;
  background-color: white;
  box-shadow: rgb(0 0 0 / 5%) 0 0 8px;
  letter-spacing: 1.5px;
  text-transform: uppercase;
  font-size: 15px;
  transition: all 0.5s ease;
  position: absolute;
  top: 420px;
  left: 225px;
  font-weight: 600;
  font-size: 17px;
  letter-spacing: 15px;
  text-align: center;
}

.toRegister {
  position: absolute;
  top: 490px;
  left: 180px;
  font-weight: 600;
  font-size: 17px;
  cursor: pointer;
  color: white;
}

.applicationHotel {
  position: absolute;
  top: 490px;
  left: 400px;
  font-weight: 600;
  font-size: 17px;
  cursor: pointer;
  color: white;
}

.login:hover {
  background-color: #845ec2;
  color: hsl(0, 0%, 100%);
  box-shadow: rgb(132, 94, 194) 0px 7px 29px 0px;
}

.login:active {
  background-color: #845ec2;
  color: hsl(0, 0%, 100%);
  box-shadow: rgb(132, 94, 194) 0px 0px 0px 0px;
  transition: 100ms;
}
</style>