<template>
    <div>
        <!-- 面包屑 -->
        <el-breadcrumb separator="/" style="height: 35px;" separator-class="el-icon-arrow-right">
            <el-breadcrumb-item :to="'/adminHome'">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ this.$route.meta.title }}</el-breadcrumb-item>
        </el-breadcrumb>

        <!-- 搜索内容 -->
        <el-input placeholder="地区名称" prefix-icon="el-icon-search" v-model.trim="name" clearable
            style="width: 200px;"></el-input>
        <el-button type="primary" icon="el-icon-search" @click="search" style="margin-left: 10px;">搜索</el-button>

        <!-- 添加按钮 -->
        <el-button type="primary" icon="el-icon-plus" @click="addNotice()" style="margin-left: 10px;">添加分类</el-button>

        <!-- excel导出 -->
        <el-button type="primary" style="margin-left: 20px;" @click="exportExcelSelect"
            icon="el-icon-folder-add">导出Excel文件</el-button>
        <!--excel导出预览弹窗表格-->
        <el-dialog title="表格保存预览" width="70%" :visible.sync="selectWindow">
            <el-table :data="selectData" id="selectTable" height="380px">
                <el-table-column prop="regionId" label="地区编号">
                </el-table-column>
                <el-table-column prop="name" label="地区名称">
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
            <el-table-column prop="regionId" label="地区编号">
                </el-table-column>
                <el-table-column prop="name" label="地区名称">
                </el-table-column>
            <!-- 操作 -->
            <el-table-column label="操作" width="300">
                <template slot-scope="scope">

                    <!-- 删除信息按钮 -->
                    <el-popconfirm v-model="visible" title="确定要删除此地区吗？" @confirm='handleConfirm(scope.row)'
                        @cancel='visible = false'>
                        <el-button type="danger" size="mini" slot="reference" style="margin-left: 10px;"
                            icon="el-icon-delete-solid">删除地区</el-button>
                    </el-popconfirm>

                </template>
            </el-table-column>
        </el-table>

        <!-- 添加弹窗 -->
        <el-dialog title="添加地区" :visible.sync="addFormVisible" :show-close="false">
            <el-form :model="addform">
                <el-form-item label="类型名称" :label-width="formLabelWidth">
                    <el-input v-model="addform.name" autocomplete="off" required maxlength="15"
                        show-word-limit></el-input>
                </el-form-item>
            </el-form>
            <div slot="footer" class="dialog-footer">
                <el-button @click="quxiao()">取 消</el-button>
                <el-button type="primary" @click="addSubmit()">确 定</el-button>
            </div>
        </el-dialog>

    </div>
</template>

<script>
import { getAllRegion, deleteRegion, addRegion, updateRegion, searchRegion } from '@/api/RegionAPI.js'
import htmlToExcel from '@/utils/htmlToExcel.js'
export default {
    name: 'InnovationSystemRegion',

    data() {
        return {
            //表格中选中的数据
            selectData: [],
            selectWindow: false,
            tableData: [],
            name: '',
            addFormVisible: false,
            visible: false,
            dialogFormVisible: false,
            formLabelWidth: '120px',
            dialogVisible: false,
            dialogVisible2: false,
            form: {
                regionId: '',
                name: ''
            },
            addform: {
                name:''
            },
            updateVisible: false,
        };
    },

    mounted() {

    },

    methods: {
        quxiao() {
            this.addFormVisible = false
        },
        //导出
        exportExcel() {
            htmlToExcel.getExcel('#selectTable', '地区信息')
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
        async handleConfirm(row) {
            let { data: res } = await deleteRegion(row.regionId)
            if (res.success) {
                this.$message.success("删除地区" + row.name + "成功")
                this.tableData = res.result
                this.visible = false
            } else {
                this.$message.error(res.msg)
            }
        },
        async addSubmit() {
            if (this.addform.name == '') {
                this.$message.error("请填写地区名称!")
                return;
            }
            let { data: res } = await addRegion(this.addform.name)
            if (res.success) {
                this.$message.success("添加成功!")
                this.tableData = res.result
                this.addFormVisible = false
            } else {
                this.$message.error(res.msg)
            }
        },
        addNotice() {
            this.addform.name = ''
            this.addFormVisible = true
        },
        async search() {
            if (this.name == '') {
                let { data: res } = await getAllRegion()
                this.tableData = res.result
            } else {
                let { data: res } = await searchRegion(this.name)
                if (res.success) {
                    this.tableData = res.result
                    this.$message.success("搜索成功!")
                } else {
                    this.$message.error(res.msg)
                }
            }
        }
    },
    async created() {
        let { data: res } = await getAllRegion()
        this.tableData = res.result
    }
};
</script>

<style lang="less" scoped></style>