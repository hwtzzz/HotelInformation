<template>
  <div>
    <!-- 头部搜索框 -->
    <div>
      <el-input v-model="searchKeyword" placeholder="服务名称" clearable @keyup.enter="handleSearch" style="width: 300px;">
        <el-button slot="append" icon="el-icon-search" @click="handleSearch" />
      </el-input>
      <el-button type="primary" size="samll" @click="showDialog" style="margin-left: 10px;">
        <i class="el-icon-plus" /> 新增服务
      </el-button>
    </div>

    <el-table :data="filteredOrders" border stripe style="margin-top: 10px;">
      <el-table-column prop="serviceId" label="服务编号" width="100"></el-table-column>
      <el-table-column prop="serviceName" label="服务名称" width="100"></el-table-column>
      <el-table-column prop="description" label="服务描述"></el-table-column>
      <el-table-column prop="price" label="服务价格" width="150">
        <template slot-scope="{row}">
          {{ row.price + '￥' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="300" fixed="right">
        <template slot-scope="{row}">
          <!-- 修改信息按钮 -->
          <el-button type="primary" size="mini" @click="updateOpen(row)" icon="el-icon-edit">修改服务信息</el-button>
          <!-- 删除信息按钮 -->
          <el-popconfirm v-model="visible" title="确定要删除此服务吗？" @confirm='handleConfirm(row)' @cancel='visible = false'>
            <el-button type="danger" size="mini" slot="reference" style="margin-left: 10px;"
              icon="el-icon-delete-solid">删除服务</el-button>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="添加服务" :visible.sync="addVisible">
      <el-form :model="addform">
        <el-form-item label="服务名称" :label-width="formLabelWidth">
          <el-input v-model="addform.serviceName" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="服务描述" :label-width="formLabelWidth">
          <el-input v-model="addform.description" autocomplete="off" type="textarea" :row="3" maxlength="200"
            show-word-limit></el-input>
        </el-form-item>
        <el-form-item label="价格" :label-width="formLabelWidth">
          <el-input v-model="addform.price" autocomplete="off"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="addVisible = false">取 消</el-button>
        <el-button type="primary" @click="addServiceSubmit">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="修改服务" :visible.sync="updateVisible">
      <el-form :model="form">
        <el-form-item label="服务名称" :label-width="formLabelWidth">
          <el-input v-model="form.serviceName" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="服务描述" :label-width="formLabelWidth">
          <el-input v-model="form.description" autocomplete="off" type="textarea" :row="3" maxlength="200"
            show-word-limit></el-input>
        </el-form-item>
        <el-form-item label="价格" :label-width="formLabelWidth">
          <el-input v-model="form.price" autocomplete="off"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="updateVisible = false">取 消</el-button>
        <el-button type="primary" @click="updateServiceSubmit">确 定</el-button>
      </div>
    </el-dialog>


  </div>
</template>

<script>
import { addService, deleteService, getServiceList, updateService } from '@/api/ServiceAPI';
export default {
  name: 'HotelInformationService',

  data() {
    return {
      updateVisible: false,
      visible: false,
      formLabelWidth: '120px',
      worker: '',
      serviceList: [],
      searchKeyword: '',
      addVisible: false,
      addform: {
        serviceName: '',
        description: '',
        price: '',
        hotelId: ''
      },
      form: {
        serviceId: '',
        serviceName: '',
        description: '',
        price: '',
        hotelId: ''
      }
    };
  },
  computed: {
    filteredOrders() {
      if (!this.searchKeyword) return this.serviceList;
      const keyword = this.searchKeyword.toLowerCase();
      return this.serviceList.filter(service =>
        String(service.serviceName).includes(keyword)
      );
    },

  },
  mounted() {

  },

  methods: {
    async updateServiceSubmit() {
      let a = this.form
      let isEmpty = this.$infoRule(a)
      if (isEmpty == true) {
        this.$message.error("服务信息不完整!")
        return;
      }
      let { data: res } = await updateService(a)
      if (res.success) {
        this.serviceList = res.result
        this.$message.success("更新成功!")
        this.updateVisible = false
      } else {
        this.$message.error(res.msg)
      }
    },
    updateOpen(row) {
      this.form = row
      this.updateVisible = true
    },
    async handleConfirm(row) {
      let { data: res } = await deleteService(row.serviceId)
      if (res.success) {
        this.$message.success(row.serviceName + "删除成功!")
        this.serviceList = res.result
      } else {
        this.$message.error(res.msg)
      }
    },
    showDialog() {
      this.addVisible = true
    },
    async addServiceSubmit() {
      let a = this.addform
      a.hotelId = this.worker.hotelId
      let isEmpty = this.$infoRule(a)
      if (isEmpty == true) {
        this.$message.error("服务信息不完整!")
        return;
      }
      let { data: res } = await addService(a)
      if (res.success) {
        this.$message.success("服务添加成功")
        this.serviceList = res.result
        this.addVisible = false
      } else {
        this.$message.error(res.msg)
      }
    }
  },
  async created() {
    let worker = JSON.parse(localStorage.getItem("worker"))
    let { data: res } = await getServiceList(worker.hotelId)
    this.serviceList = res.result
    this.worker = JSON.parse(localStorage.getItem("worker"))
  }
};
</script>