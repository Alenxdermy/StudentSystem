<template>
  <div class="student-container">
    <!-- 操作栏 -->
    <el-card class="operation-card" shadow="never">
      <div class="search-bar">
        <el-input
          v-model="queryParams.query"
          placeholder="搜索姓名或学号"
          class="search-input"
          clearable
          @clear="loadData"
          @keyup.enter="loadData"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="loadData">
          <el-icon class="el-icon--left"><Search /></el-icon>查询
        </el-button>
        <el-divider direction="vertical" />
        <el-button type="success" @click="handleAdd">
          <el-icon class="el-icon--left"><Plus /></el-icon>新增学生
        </el-button>
        <el-button 
          type="danger" 
          :disabled="multipleSelection.length === 0" 
          @click="handleBatchDelete"
          plain
        >
          <el-icon class="el-icon--left"><Delete /></el-icon>批量删除
        </el-button>
      </div>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        highlight-current-row
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column prop="studentId" label="学号" width="140" align="center">
          <template #default="scope">
            <el-tag size="small" effect="plain">{{ scope.row.studentId }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="姓名" width="120" align="center" />
        <el-table-column prop="gender" label="性别" width="80" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.gender === 1 ? 'primary' : 'danger'" size="small">
              {{ scope.row.gender === 1 ? '男' : '女' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="age" label="年龄" width="80" align="center" />
        <el-table-column prop="phone" label="电话" width="130" align="center" />
        <el-table-column prop="email" label="邮箱" width="180" align="center" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column label="操作" width="160" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="handleEdit(scope.row)">
              <el-icon class="el-icon--left"><Edit /></el-icon>编辑
            </el-button>
            <el-button link type="danger" @click="handleDelete(scope.row.id)">
              <el-icon class="el-icon--left"><Delete /></el-icon>删除
            </el-button>
          </template>
        </el-table-column>

        <!-- 空状态 -->
        <template #empty>
          <el-empty description="暂无学生数据" />
        </template>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogTitle" 
      width="500px"
      destroy-on-close
      class="student-dialog"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px" label-position="right">
        <el-form-item label="学号" prop="studentId">
          <el-input v-model="form.studentId" placeholder="请输入学号" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio-button :label="1">男</el-radio-button>
            <el-radio-button :label="0">女</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input-number v-model="form.age" :min="1" :max="120" style="width: 100%" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入电话" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" type="textarea" :rows="3" placeholder="请输入地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSave" :loading="saveLoading">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Delete, Edit } from '@element-plus/icons-vue'
import { getStudentPageApi, saveStudentApi, deleteStudentApi, batchDeleteStudentApi } from '../api'

const loading = ref(false)
const saveLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const multipleSelection = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  query: ''
})

const form = reactive({
  id: null,
  studentId: '',
  name: '',
  gender: 1,
  age: 18,
  phone: '',
  email: '',
  address: ''
})

const rules = {
  studentId: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await getStudentPageApi(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (val: number) => {
  queryParams.pageSize = val
  loadData()
}

const handleCurrentChange = (val: number) => {
  queryParams.pageNum = val
  loadData()
}

const handleSelectionChange = (val: any) => {
  multipleSelection.value = val
}

const handleAdd = () => {
  dialogTitle.value = '新增学生'
  Object.assign(form, {
    id: null,
    studentId: '',
    name: '',
    gender: 1,
    age: 18,
    phone: '',
    email: '',
    address: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  dialogTitle.value = '编辑学生'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (id: number) => {
  ElMessageBox.confirm('确定要删除该学生信息吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res: any = await deleteStudentApi(id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  }).catch(() => {})
}

const handleBatchDelete = () => {
  const ids = multipleSelection.value.map((item: any) => item.id)
  ElMessageBox.confirm(`确定要批量删除这 ${ids.length} 个学生吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'error'
  }).then(async () => {
    const res: any = await batchDeleteStudentApi(ids)
    if (res.code === 200) {
      ElMessage.success('批量删除成功')
      loadData()
    }
  }).catch(() => {})
}

const handleSave = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  
  saveLoading.value = true
  try {
    const res: any = await saveStudentApi(form)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      dialogVisible.value = false
      loadData()
    }
  } finally {
    saveLoading.value = true
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.student-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.operation-card {
  border-radius: 8px;
}

.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
}

.search-input {
  width: 240px;
}

.table-card {
  border-radius: 8px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 弹窗样式 */
:deep(.student-dialog) {
  border-radius: 12px;
}
:deep(.el-dialog__header) {
  margin-right: 0;
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 16px;
}
:deep(.el-dialog__footer) {
  border-top: 1px solid #f0f0f0;
  padding-top: 16px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
