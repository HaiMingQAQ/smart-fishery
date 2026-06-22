<template>
  <div class="users-page">
    <div class="users-toolbar">
      <div class="toolbar-left">
        <span class="toolbar-title">用户管理</span>
        <el-tag type="warning" size="small">仅管理员可见</el-tag>
      </div>
      <el-button type="primary" size="small" @click="openCreate">+ 新建用户</el-button>
    </div>

    <div class="users-card">
      <el-table :data="users" v-loading="loading" stripe class="users-table">
        <el-table-column prop="account" label="账号" width="130" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="scope">
            <el-tag
              :type="roleTagType(scope.row.role)"
              size="small"
              effect="light"
            >{{ scope.row.role }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="boxId" label="负责网箱" width="160">
          <template #default="scope">
            <span v-if="scope.row.boxId" class="box-id-cell">{{ getBoxName(scope.row.boxId) }}</span>
            <span v-else class="text-gray">—（全局）</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="scope">
            <el-tag
              :type="scope.row.status === '正常' ? 'success' : 'danger'"
              size="small"
              effect="plain"
            >{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" plain @click="openEdit(scope.row)">编辑</el-button>
            <el-button
              size="small"
              :type="scope.row.status === '正常' ? 'warning' : 'success'"
              plain
              @click="toggleStatus(scope.row)"
            >{{ scope.row.status === '正常' ? '禁用' : '启用' }}</el-button>
            <el-button
              size="small"
              type="danger"
              plain
              :disabled="scope.row.account === 'admin'"
              @click="deleteUser(scope.row)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新建/编辑弹窗 -->
    <el-dialog
      v-model="showDialog"
      :title="editingUser ? '编辑用户' : '新建用户'"
      width="460px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" label-width="90px" class="user-form">
        <el-form-item label="账号">
          <el-input v-model="form.account" :disabled="!!editingUser" placeholder="登录账号" />
        </el-form-item>
        <el-form-item v-if="!editingUser" label="初始密码">
          <el-input v-model="form.password" placeholder="默认 123456" show-password />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width:100%" @change="onRoleChange">
            <el-option label="👑 管理员" value="管理员" />
            <el-option label="🏭 场长"   value="场长" />
            <el-option label="🐠 养殖员" value="养殖员" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责网箱" v-if="form.role === '养殖员'">
          <el-select v-model="form.boxId" placeholder="请选择网箱" style="width:100%" clearable>
            <el-option
              v-for="box in boxOptions"
              :key="box.boxId"
              :label="`${box.boxName}（${box.boxId}）`"
              :value="box.boxId"
            />
          </el-select>
          <div class="field-tip">养殖员登录后仅能查看该网箱数据</div>
        </el-form-item>
        <el-form-item label="账号状态">
          <el-switch
            v-model="formStatusBool"
            active-text="正常"
            inactive-text="禁用"
            active-color="#52c41a"
            inactive-color="#ff4d4f"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">
          {{ editingUser ? '保存修改' : '创建用户' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive, computed } from 'vue'
import request from '../api/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const users = ref<any[]>([])
const loading = ref(false)
const saving = ref(false)
const showDialog = ref(false)
const editingUser = ref<any>(null)
const boxOptions = ref<any[]>([])

const form = reactive({
  account: '',
  password: '',
  role: '养殖员',
  boxId: '',
  status: '正常',
})

const formStatusBool = computed({
  get: () => form.status === '正常',
  set: (v) => { form.status = v ? '正常' : '禁用' },
})

const roleTagType = (role: string) => {
  if (role === '管理员') return 'danger'
  if (role === '场长') return 'warning'
  return 'success'
}

const getBoxName = (boxId: string) => {
  const box = boxOptions.value.find((b) => b.boxId === boxId)
  return box ? `${box.boxName}（${boxId}）` : boxId
}

const onRoleChange = (role: string) => {
  if (role !== '养殖员') form.boxId = ''
}

const fetchUsers = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/admin/users')
    users.value = res
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const fetchBoxOptions = async () => {
  try {
    const res: any = await request.get('/monitor/boxes')
    boxOptions.value = res.map((item: any) => item.box)
  } catch (e) { console.error(e) }
}

const openCreate = () => {
  editingUser.value = null
  form.account = ''
  form.password = ''
  form.role = '养殖员'
  form.boxId = ''
  form.status = '正常'
  showDialog.value = true
}

const openEdit = (row: any) => {
  editingUser.value = row
  form.account = row.account
  form.password = '******'
  form.role = row.role
  form.boxId = row.boxId ?? ''
  form.status = row.status
  showDialog.value = true
}

const handleSave = async () => {
  if (!form.account) { ElMessage.warning('请填写账号'); return }
  saving.value = true
  try {
    if (editingUser.value) {
      await request.put(`/admin/users/${editingUser.value.userId}`, form)
      ElMessage.success('用户信息已更新')
    } else {
      await request.post('/admin/users', form)
      ElMessage.success('用户创建成功')
    }
    showDialog.value = false
    fetchUsers()
  } catch (e) { console.error(e) }
  finally { saving.value = false }
}

const toggleStatus = async (row: any) => {
  const next = row.status === '正常' ? '禁用' : '正常'
  try {
    await request.put(`/admin/users/${row.userId}/status`, { status: next })
    ElMessage.success(`已${next === '禁用' ? '禁用' : '启用'}账号`)
    fetchUsers()
  } catch (e) { console.error(e) }
}

const deleteUser = (row: any) => {
  ElMessageBox.confirm(`确定要删除用户 [${row.account}] 吗？`, '删除确认', {
    type: 'warning', confirmButtonText: '确定删除', cancelButtonText: '取消',
  }).then(async () => {
    try {
      await request.delete(`/admin/users/${row.userId}`)
      ElMessage.success('用户已删除')
      fetchUsers()
    } catch (e) { console.error(e) }
  })
}

onMounted(() => { fetchUsers(); fetchBoxOptions() })
</script>

<style scoped>
.users-page { display: flex; flex-direction: column; gap: 20px; }

.users-toolbar {
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 18px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
}
.toolbar-title {
  font-size: 18px;
  font-weight: 800;
  color: var(--text-primary);
  margin-right: 12px;
  letter-spacing: -0.3px;
}

.users-card {
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
  overflow: hidden;
}

.box-id-cell {
  font-family: 'SF Mono', 'Monaco', monospace;
  font-size: 14px;
  color: var(--brand-primary);
  font-weight: 700;
}
.text-gray { color: var(--text-tertiary); font-size: 14px; font-weight: 500; }

.user-form { padding: 12px 0; }
.field-tip {
  font-size: 13px;
  color: var(--text-secondary);
  margin-top: 6px;
  font-weight: 500;
}

@media (max-width: 768px) {
  .users-toolbar {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
    padding: 14px 16px;
  }
  .users-card {
    overflow-x: auto;
  }
  .users-table {
    min-width: 600px;
  }
}

@media (max-width: 576px) {
  .users-card {
    border-radius: 8px;
  }
}
</style>
