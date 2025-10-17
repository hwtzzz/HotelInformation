<template>
    <div>
        <!-- 面包屑 -->
        <el-breadcrumb separator="/" style="height: 35px;" separator-class="el-icon-arrow-right">
            <el-breadcrumb-item :to="'/home'">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ this.$route.meta.title }}</el-breadcrumb-item>
        </el-breadcrumb>

        <!-- 搜索内容 -->
        <el-input placeholder="姓名" prefix-icon="el-icon-search" v-model.trim="searchInfo.name" clearable
            style="width: 200px;"></el-input>
        <el-input placeholder="所属酒店" prefix-icon="el-icon-search" v-model.trim="searchInfo.hotelId" clearable
            style="width: 200px;margin-left: 10px;"></el-input>
        <el-button type="primary" icon="el-icon-search" @click="search" style="margin-left: 10px;">搜索</el-button>

        <!-- 添加按钮 -->
        <el-button type="primary" icon="el-icon-plus" @click="addNotice()" style="margin-left: 10px;">添加工作人员</el-button>

        <!-- excel导出 -->
        <el-button type="primary" style="margin-left: 20px;" @click="exportExcelSelect"
            icon="el-icon-folder-add">导出Excel文件</el-button>
        <!--excel导出预览弹窗表格-->
        <el-dialog title="表格保存预览" width="70%" :visible.sync="selectWindow">
            <el-table :data="selectData" id="selectTable" height="380px">
                <el-table-column prop="username" label="用户名">
                </el-table-column>
                <el-table-column prop="name" label="姓名">
                </el-table-column>
                <el-table-column prop="phone" label="电话号码">
                </el-table-column>
                <el-table-column prop="hotelId" label="所属酒店">
                    <template slot-scope="scope">
                        {{ getName(scope.row.hotelId) }}
                    </template>
                </el-table-column>
            </el-table>
            <div slot="footer" class="dialog-footer">
                <el-button type="primary" @click="exportExcel">确定保存</el-button>
            </div>
        </el-dialog>

        <!-- 数据列表 -->
        <el-table :data="tableData" style="width: 100%;margin-top: 10px" border :row-class-name="tableRowClassName"
            stripe @selection-change="handleSelectionChange">
            <el-table-column type="selection">
            </el-table-column>
            <el-table-column prop="avatar" label="头像" width="200">
                <template slot-scope="scope">
                    <img :src="scope.row.avatar" alt="" srcset="" width="90px" height="90px">
                </template>
            </el-table-column>
            <el-table-column prop="username" label="用户名">
            </el-table-column>
            <el-table-column prop="name" label="姓名">
            </el-table-column>
            <el-table-column prop="phone" label="电话号码">
            </el-table-column>
            <el-table-column prop="hotelId" label="所属酒店">
                <template slot-scope="scope">
                    {{ getName(scope.row.hotelId) }}
                </template>
            </el-table-column>
            <!-- 操作 -->
            <el-table-column label="操作" width="380">
                <template slot-scope="scope">
                    <!-- 修改信息按钮 -->
                    <el-button type="primary" size="mini" @click="updateOpen(scope.row)"
                        icon="el-icon-edit">修改工作人员信息</el-button>

                    <!-- 重置密码 -->
                    <el-button type="primary" size="mini" @click="resetPassword(scope.row)" style="margin-left: 10px;"
                        icon="el-icon-refresh-right">重置密码</el-button>

                    <!-- 删除信息按钮 -->
                    <el-popconfirm v-model="visible" title="确定要删除此工作人员吗？" @confirm='handleConfirm(scope.row)'
                        @cancel='visible = false'>
                        <el-button type="danger" size="mini" slot="reference" style="margin-left: 10px;"
                            icon="el-icon-delete-solid">删除人员</el-button>
                    </el-popconfirm>

                </template>
            </el-table-column>
        </el-table>

        <!-- 添加弹窗 -->
        <el-dialog title="添加工作人员" :visible.sync="addFormVisible" :show-close="false">
            <el-form :model="addform">
                <el-form-item label="用户名" :label-width="formLabelWidth">
                    <el-input v-model="addform.username" autocomplete="off" required maxlength="15"></el-input>
                </el-form-item>
                <el-form-item label="姓名" :label-width="formLabelWidth">
                    <el-input v-model="addform.name" autocomplete="off" required maxlength="10"></el-input>
                </el-form-item>
                <el-form-item label="电话" :label-width="formLabelWidth">
                    <el-input v-model="addform.phone" autocomplete="off" type="text" required maxlength="11"></el-input>
                </el-form-item>
                <el-form-item label="所属酒店" :label-width="formLabelWidth">
                    <el-select v-model="addform.hotelId" placeholder="请选择酒店" required>
                        <el-option v-for="item in hotelList" :key="item.hotelId" :label="item.hotelName"
                            :value="item.hotelId">
                        </el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="头像" :label-width="formLabelWidth">
                    <el-upload action="http://127.0.0.1:8888/upload" list-type="picture-card"
                        :on-preview="handlePictureCardPreview" :on-remove="handleRemove" :on-success="setUrl" :limit="1"
                        ref='upload1'>
                        <i class="el-icon-plus"></i>
                    </el-upload>
                    <el-dialog :visible.sync="dialogVisible">
                        <img width="100%" :src="addform.avatar" alt="">
                    </el-dialog>
                </el-form-item>
            </el-form>
            <div slot="footer" class="dialog-footer">
                <el-button @click="quxiao()">取 消</el-button>
                <el-button type="primary" @click="addSubmit()">确 定</el-button>
            </div>
        </el-dialog>

        <!-- 修改弹窗 -->
        <el-dialog title="修改工作人员信息" :visible.sync="updateVisible" :show-close="false">
            <el-form :model="form">
                <el-form-item label="姓名" :label-width="formLabelWidth">
                    <el-input v-model="form.name" autocomplete="off" required maxlength="10"></el-input>
                </el-form-item>
                <el-form-item label="电话" :label-width="formLabelWidth">
                    <el-input v-model="form.phone" autocomplete="off" type="text" required maxlength="11"></el-input>
                </el-form-item>
                <el-form-item label="所属酒店" :label-width="formLabelWidth">
                    <el-select v-model="form.hotelId" placeholder="请选择酒店" required>
                        <el-option v-for="item in hotelList" :key="item.hotelId" :label="item.hotelName"
                            :value="item.hotelId">
                        </el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="修改头像" :label-width="formLabelWidth">
                    <el-upload action="http://127.0.0.1:8888/upload" list-type="picture-card"
                        :on-preview="handlePictureCardPreview2" :on-remove="handleRemove2" :on-success="setUrl2"
                        :limit="1" ref='upload2'>
                        <i class="el-icon-plus"></i>
                    </el-upload>
                    <el-dialog :visible.sync="dialogVisible2">
                        <img width="100%" :src="form.avatar" alt="">
                    </el-dialog>
                </el-form-item>
            </el-form>
            <div slot="footer" class="dialog-footer">
                <el-button @click="quxiao()">取 消</el-button>
                <el-button type="primary" @click="updateSubmit()">确 定</el-button>
            </div>
        </el-dialog>

        <!-- 分页 -->
        <el-row>
            <el-col style="text-align:left;margin-top: 10px;">
                <el-pagination @current-change="handleCurrentChange" :current-page="currentpage" :page-size="pagesize"
                    layout="total, prev, pager, next" :total="total">
                </el-pagination>
            </el-col>
        </el-row>

    </div>
</template>

<script>
import { getAllHotel } from '@/api/HotelAPI';
import { getWorkerList, deleteWorker, addWorker, updateWorker, searchWorker } from '@/api/WorkerAPI.js'
import htmlToExcel from '@/utils/htmlToExcel.js'
export default {
    name: 'InnovationSystemWorker',

    data() {
        return {
            //表格中选中的数据
            selectData: [],
            selectWindow: false,
            tableData: [],
            searchInfo: {
                name: '',
                hotelId: ''
            },
            total: 0,  //总数据条数
            currentpage: 1,  //当前所在页默认是第一页
            pagesize: 5,  //每页显示多少行数据 默认设置为10
            addFormVisible: false,
            visible: false,
            dialogFormVisible: false,
            formLabelWidth: '120px',
            dialogVisible: false,
            dialogVisible2: false,
            form: {
                adminId: '',
                username: '',
                password: '',
                avatar: '',
                phone: '',
                name: '',
                hotelId: ''
            },
            addform: {
                username: '',
                avatar: '',
                phone: '',
                name: '',
                hotelId: ''
            },
            updateVisible: false,
            hotelList: [],
            hotelMap: new Map()
        };
    },

    mounted() {

    },

    methods: {
        getName(hotelId) {
            return this.hotelMap.get(hotelId)?.hotelName || '未知酒店'
        },
        quxiao() {
            this.addFormVisible = false
            this.updateVisible = false
            this.$refs.upload1.clearFiles();
            this.$refs.upload2.clearFiles();
        },
        //导出
        exportExcel() {
            htmlToExcel.getExcel('#selectTable', '工作人员信息')
        },
        //显示预览弹窗
        exportExcelSelect() {
            if (this.selectData.length < 1) {
                this.$message.error('请选择要导出的内容！');
                return false;
            }
            this.selectWindow = true;
        },
        //选中数据
        handleSelectionChange(val) {
            this.selectData = val;
        },
        tableRowClassName({ row, rowIndex }) {
            if (rowIndex === 1) {
                return 'warning-row';
            } else if (rowIndex === 3) {
                return 'success-row';
            }
            return '';
        },
        async handleCurrentChange(currentPage) {
            let { data: res } = await getWorkerList(currentPage, 5)
            this.tableData = res.result.records
            this.total = res.result.total
        },
        async resetPassword(row) {
            let { data: res } = await resetPassword(row.adminId)
            if (res.success) {
                this.$message.success("工作人员" + row.name + "密码重置成功")
                this.tableData = res.result.records
                this.total = res.result.total
            } else {
                this.$message.error(res.msg)
            }
        },
        async updateSubmit() {
            let isEmpty = this.$infoRule(this.form)
            if (isEmpty == true) {
                this.$message.error("工作人员信息不完整!")
                return;
            }
            let { data: res } = await updateWorker(this.form)
            if (res.success) {
                this.$refs.upload2.clearFiles();
                this.$message.success("工作人员信息更新成功")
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
            let { data: res } = await deleteWorker(row.workerId)
            if (res.success) {
                this.$message.success("删除工作人员" + row.name + "成功")
                this.tableData = res.result.records
                this.total = res.result.total
                this.visible = false
            } else {
                this.$message.error(res.msg)
            }
        },
        async addSubmit() {
            let isEmpty = this.$infoRule(this.addform)
            if (isEmpty == true) {
                this.$message.error("工作人员信息不完整!")
                return;
            }
            let { data: res } = await addWorker(this.addform)
            if (res.success) {
                this.$message.success("添加成功!")
                this.tableData = res.result.records
                this.total = res.result.total
                this.$refs.upload1.clearFiles();
                this.addFormVisible = false
            } else {
                this.$message.error(res.msg)
            }
        },
        addNotice() {
            this.addform.username = ''
            this.addform.avatar = ''
            this.addform.name = ''
            this.addform.phone = ''
            this.addform.hotelId = ''
            this.addFormVisible = true
        },
        async search() {
            let a = this.searchInfo
            if (a.name == '' && a.hotelId == '') {
                let { data: res } = await getWorkerList(1, 5)
                this.tableData = res.result.records
                this.total = res.result.total
            } else {
                let { data: res } = await searchWorker(a.name, a.phone)
                if (res.success) {
                    this.tableData = res.result
                    this.total = res.result.length
                    this.$message.success("搜索成功!")
                } else {
                    this.$message.error(res.msg)
                }
            }
        },
        handleRemove(file, fileList) {
            this.addform.avatar = ''
        },
        setUrl(response, file, fileList) {
            this.addform.avatar = response
        },
        handlePictureCardPreview(file) {
            this.addform.avatar = file;
            this.dialogVisible = true;
        },
        handleRemove2(file, fileList) {
            this.form.avatar = ''
        },
        setUrl2(response, file, fileList) {
            this.form.avatar = response
        },
        handlePictureCardPreview2(file) {
            this.form.avatar = file;
            this.dialogVisible2 = true;
        }
    },
    async created() {
        let { data: res } = await getWorkerList(1, 5)
        this.tableData = res.result.records
        this.total = res.result.total
        let { data: r } = await getAllHotel()
        this.hotelList = r.result
        this.hotelMap = new Map(
            this.hotelList.map(item => [item.hotelId, item])
        )
    }
};
</script>

<style lang="less" scoped></style>