<template>
  <div class="middleware-page">
    <el-card class="console-card">
      <template #header>
        <div class="card-header">
          <div class="card-header-title">
            <span>中间件入口</span>
            <el-tag v-if="consoles.length" size="small" :type="onlineConsoleCount === consoles.length ? 'success' : 'warning'" effect="plain">
              在线 {{ onlineConsoleCount }} / {{ consoles.length }}
            </el-tag>
          </div>
          <div class="card-header-actions">
            <el-button icon="Refresh" :loading="consolesLoading" @click="loadConsoles">刷新</el-button>
          </div>
        </div>
      </template>

      <el-row :gutter="14">
        <el-col v-for="item in consoles" :key="item.type" :xs="24" :sm="12" :lg="8" :xl="6">
          <div class="console-item" :class="{ 'is-offline': item.online === false }">
            <div class="console-head">
              <el-icon class="console-icon"><component :is="consoleIconMap[item.type] || 'Monitor'" /></el-icon>
              <div class="console-meta">
                <div class="console-name-row">
                  <div class="console-name">{{ item.name }}</div>
                  <el-tooltip v-if="item.online !== undefined" :content="item.statusMessage || ''" :disabled="!item.statusMessage" placement="top">
                    <el-tag class="console-status-tag" :type="item.online ? 'success' : 'danger'" size="small" effect="light">
                      <span class="status-dot" :class="item.online ? 'is-online' : 'is-offline'" />
                      {{ item.statusText || (item.online ? '在线' : '未启动') }}
                    </el-tag>
                  </el-tooltip>
                </div>
                <div class="console-url">{{ item.url }}</div>
              </div>
            </div>
            <div class="console-account" v-if="item.username || item.password">
              <el-tag v-if="item.username" type="info">账号 {{ item.username }}</el-tag>
              <el-tag v-if="item.password" type="info">密码 {{ item.password }}</el-tag>
            </div>
            <div class="console-actions">
              <el-button
                :type="item.online === false ? 'info' : 'primary'"
                :plain="item.online === false"
                icon="TopRight"
                @click="openConsole(item)"
              >
                打开
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-row class="operation-grid" :gutter="16">
      <el-col :xs="24" :lg="12">
        <el-card class="operation-card">
          <template #header>
            <div class="card-header">
              <span>RocketMQ</span>
              <div class="card-header-actions">
                <el-button icon="Refresh" @click="loadMqMessages">刷新接收</el-button>
                <el-button icon="Delete" @click="handleClearMqMessages">清空</el-button>
              </div>
            </div>
          </template>

          <el-form ref="mqFormRef" :model="mqForm" :rules="mqRules" label-width="82px">
            <el-form-item label="Topic">
              <el-input model-value="jzone-demo-middleware" disabled />
            </el-form-item>
            <el-form-item label="消息" prop="content">
              <el-input v-model="mqForm.content" type="textarea" :rows="4" maxlength="2000" show-word-limit />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="Promotion" :loading="mqSending" @click="handleSendMq">发送</el-button>
            </el-form-item>
          </el-form>

          <el-alert v-if="mqSendResult" class="send-result" type="success" :closable="false" show-icon>
            <template #title>
              {{ mqSendResult.status }} / {{ mqSendResult.messageId }}
            </template>
          </el-alert>

          <el-table class="message-table" :data="mqMessages" border stripe height="300" empty-text="暂无接收消息">
            <el-table-column prop="receiveTime" label="接收时间" width="170" />
            <el-table-column prop="content" label="内容" min-width="220" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="110" align="center">
              <template #default="{ row }">
                <el-tag type="success">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="12">
        <el-card class="operation-card">
          <template #header>
            <div class="card-header">
              <span>MinIO</span>
            </div>
          </template>

          <div class="upload-path">
            <el-icon><FolderOpened /></el-icon>
            <div>
              <div class="upload-path-label">当前上传目录</div>
              <div class="upload-path-value">Bucket: jzone / 路径: {{ normalizePreviewPath(uploadFolderPath) }}</div>
            </div>
          </div>

          <el-form label-width="86px" class="upload-form">
            <el-form-item label="上传路径">
              <el-input v-model="uploadFolderPath" placeholder="如 demo/product 或 /demo/product/" clearable>
                <template #prepend>/</template>
              </el-input>
            </el-form-item>
          </el-form>

          <el-upload
            ref="uploadRef"
            drag
            :auto-upload="false"
            :limit="1"
            :on-change="handleFileChange"
            :on-exceed="handleFileExceed"
          >
            <el-icon class="upload-icon"><Upload /></el-icon>
            <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
          </el-upload>

          <div class="upload-actions">
            <el-button type="primary" icon="UploadFilled" :disabled="!uploadFile" :loading="uploading" @click="handleUpload">
              上传到 MinIO
            </el-button>
          </div>

          <el-descriptions v-if="uploadResult" class="result-descriptions" :column="1" border>
            <el-descriptions-item label="原始文件">{{ uploadResult.originalFilename }}</el-descriptions-item>
            <el-descriptions-item label="Bucket">{{ uploadResult.bucketName }}</el-descriptions-item>
            <el-descriptions-item label="上传目录">{{ uploadResult.folderPath }}</el-descriptions-item>
            <el-descriptions-item label="ObjectName">{{ uploadResult.objectName }}</el-descriptions-item>
            <el-descriptions-item label="完整路径">{{ uploadResult.bucketName }}/{{ uploadResult.objectName }}</el-descriptions-item>
            <el-descriptions-item label="大小">{{ formatSize(uploadResult.size) }}</el-descriptions-item>
            <el-descriptions-item label="访问地址">
              <el-link type="primary" :href="uploadResult.url" target="_blank">打开文件</el-link>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="cache-card">
      <template #header>
        <div class="card-header">
          <span>Redis + Caffeine 多级缓存</span>
          <div class="card-header-actions">
            <el-button icon="Delete" :disabled="!cacheLogs.length" @click="clearCacheLogs">清空日志</el-button>
          </div>
        </div>
      </template>

      <el-form ref="cacheFormRef" class="cache-form" :model="cacheForm" :rules="cacheRules" label-width="86px">
        <el-row :gutter="14">
          <el-col :xs="24" :md="8">
            <el-form-item label="Key" prop="cacheKey">
              <el-input v-model="cacheForm.cacheKey" maxlength="100" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="10">
            <el-form-item label="Value" prop="cacheValue">
              <el-input v-model="cacheForm.cacheValue" maxlength="1000" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="6">
            <el-form-item label="TTL" prop="ttlSeconds">
              <el-input-number v-model="cacheForm.ttlSeconds" :min="10" :max="86400" :step="30" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <div class="cache-actions">
          <el-button type="primary" icon="CirclePlus" :loading="cacheSaving" @click="handlePutCache">写入</el-button>
          <el-button icon="Search" :loading="cacheReading" @click="handleGetCache">读取</el-button>
          <el-button type="danger" icon="Delete" @click="handleEvictCache">删除</el-button>
        </div>
      </el-form>

      <el-alert
        v-if="cacheResult"
        class="cache-result"
        :type="cacheResult.hit ? 'success' : 'warning'"
        :closable="false"
        show-icon
      >
        <template #title>
          {{ cacheResult.cacheKey }}：{{ cacheResult.hit ? cacheResult.cacheValue : '未命中' }}
        </template>
      </el-alert>

      <div class="cache-read-panel" v-if="cacheResult">
        <div class="cache-read-status" :class="{ 'is-hit': cacheResult.hit }">
          <el-icon><CircleCheck v-if="cacheResult.hit" /><Warning v-else /></el-icon>
          <div>
            <div class="cache-read-title">{{ cacheResult.hit ? '缓存命中' : '缓存未命中' }}</div>
            <div class="cache-read-time">第 {{ cacheReadCount }} 次读取 / {{ cacheLastReadTime }}</div>
          </div>
        </div>
        <div class="cache-read-content">
          <div class="cache-read-key">jzone:demo:middleware:{{ cacheResult.cacheKey }}</div>
          <pre>{{ cacheResult.hit ? cacheResult.cacheValue : 'null' }}</pre>
        </div>
      </div>

      <el-timeline v-if="cacheLogs.length" class="cache-log">
        <el-timeline-item
          v-for="item in cacheLogs"
          :key="item.id"
          :timestamp="item.time"
          :type="item.type"
        >
          {{ item.text }}
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
defineOptions({ name: 'DemoMiddleware' })
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import {
  clearMqMessages,
  evictCache,
  getCache,
  listMiddlewareConsoles,
  listMqMessages,
  putCache,
  sendMqMessage,
  uploadMinioFile
} from '@/api/demo/middleware'

const consoleIconMap = {
  nacos: 'Setting',
  rocketmq: 'Connection',
  minio: 'FolderOpened',
  druid: 'DataAnalysis',
  'xxl-job': 'Timer',
  knife4j: 'Document'
}

const consoles = ref([])
const consolesLoading = ref(false)
const onlineConsoleCount = computed(() => consoles.value.filter((item) => item.online).length)

const mqFormRef = ref()
const mqSending = ref(false)
const mqSendResult = ref(null)
const mqMessages = ref([])
const mqTimer = ref(null)
const mqForm = reactive({
  content: JSON.stringify({ event: 'demo.middleware', message: 'Hello RocketMQ' }, null, 2)
})
const mqRules = {
  content: [{ required: true, message: '请输入消息内容', trigger: 'blur' }]
}

const uploadRef = ref()
const uploadFile = ref(null)
const uploadFolderPath = ref('')
const uploading = ref(false)
const uploadResult = ref(null)

const cacheFormRef = ref()
const cacheSaving = ref(false)
const cacheReading = ref(false)
const cacheResult = ref(null)
const cacheReadCount = ref(0)
const cacheLastReadTime = ref('')
const cacheLogs = ref([])
const cacheForm = reactive({
  cacheKey: 'welcome',
  cacheValue: 'JZone 多级缓存示例',
  ttlSeconds: 300
})
const cacheRules = {
  cacheKey: [{ required: true, message: '请输入缓存 Key', trigger: 'blur' }],
  cacheValue: [{ required: true, message: '请输入缓存 Value', trigger: 'blur' }],
  ttlSeconds: [{ required: true, message: '请输入 TTL', trigger: 'change' }]
}

async function loadConsoles() {
  consolesLoading.value = true
  try {
    consoles.value = await listMiddlewareConsoles()
  } finally {
    consolesLoading.value = false
  }
}

function openConsole(item) {
  window.open(item.url, '_blank', 'noopener,noreferrer')
}

async function handleSendMq() {
  await mqFormRef.value.validate()
  mqSending.value = true
  try {
    mqSendResult.value = await sendMqMessage({ content: mqForm.content })
    ElMessage.success('消息已发送')
    setTimeout(loadMqMessages, 800)
  } finally {
    mqSending.value = false
  }
}

async function loadMqMessages() {
  mqMessages.value = await listMqMessages()
}

async function handleClearMqMessages() {
  await clearMqMessages()
  mqMessages.value = []
}

function handleFileChange(file) {
  uploadFile.value = file.raw
  uploadResult.value = null
}

function handleFileExceed() {
  ElMessage.warning('只能上传一个文件，请先移除已选文件')
}

async function handleUpload() {
  if (!uploadFile.value) return
  uploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', uploadFile.value)
    formData.append('folderPath', normalizePreviewPath(uploadFolderPath.value))
    uploadResult.value = await uploadMinioFile(formData)
    ElMessage.success('上传成功')
    uploadRef.value?.clearFiles()
    uploadFile.value = null
  } finally {
    uploading.value = false
  }
}

async function handlePutCache() {
  await cacheFormRef.value.validate()
  cacheSaving.value = true
  try {
    await putCache({ ...cacheForm })
    ElMessage.success('缓存已写入')
    addCacheLog('success', `写入 ${cacheForm.cacheKey}，TTL ${cacheForm.ttlSeconds} 秒`)
    await handleGetCache()
  } finally {
    cacheSaving.value = false
  }
}

async function handleGetCache() {
  if (!cacheForm.cacheKey) return
  cacheReading.value = true
  try {
    cacheResult.value = await getCache(cacheForm.cacheKey)
    cacheReadCount.value += 1
    cacheLastReadTime.value = formatTime()
    addCacheLog(cacheResult.value.hit ? 'primary' : 'warning', `读取 ${cacheForm.cacheKey}，${cacheResult.value.hit ? '命中缓存' : '未命中'}`)
  } finally {
    cacheReading.value = false
  }
}

async function handleEvictCache() {
  if (!cacheForm.cacheKey) return
  await evictCache(cacheForm.cacheKey)
  cacheResult.value = null
  addCacheLog('danger', `删除 ${cacheForm.cacheKey}`)
  ElMessage.success('缓存已删除')
}

function addCacheLog(type, text) {
  cacheLogs.value.unshift({
    id: Date.now() + Math.random(),
    type,
    text,
    time: formatTime()
  })
  cacheLogs.value = cacheLogs.value.slice(0, 6)
}

function clearCacheLogs() {
  cacheLogs.value = []
}

function formatTime() {
  return new Date().toLocaleTimeString('zh-CN', { hour12: false })
}

function normalizePreviewPath(folderPath) {
  if (!folderPath || folderPath.trim() === '/') {
    return '/'
  }
  const normalized = folderPath.trim()
    .replace(/\\/g, '/')
    .replace(/\/+/g, '/')
    .replace(/^\/+/, '')
    .replace(/\/+$/, '')
  return normalized ? `/${normalized}/` : '/'
}

function formatSize(size) {
  const value = Number(size || 0)
  if (value < 1024) return `${value} B`
  if (value < 1024 * 1024) return `${(value / 1024).toFixed(1)} KB`
  return `${(value / 1024 / 1024).toFixed(1)} MB`
}

onMounted(() => {
  loadConsoles()
  loadMqMessages()
  mqTimer.value = window.setInterval(loadMqMessages, 3000)
})

onUnmounted(() => {
  if (mqTimer.value) {
    window.clearInterval(mqTimer.value)
  }
})
</script>

<style scoped lang="scss">
.middleware-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.console-card {
  .el-col {
    margin-bottom: 14px;
  }
}

.card-header-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.console-item {
  min-height: 158px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 12px;
  padding: 14px;
  border: 1px solid var(--jz-border);
  border-radius: 8px;
  background: #fff;

  &.is-offline {
    background: #fafafa;
    border-color: #ebeef5;

    .console-icon {
      color: var(--jz-text-muted);
      background: #f0f2f5;
    }
  }
}

.console-head {
  display: flex;
  min-width: 0;
  gap: 12px;
}

.console-icon {
  width: 38px;
  height: 38px;
  flex: 0 0 38px;
  border-radius: 8px;
  color: var(--jz-primary);
  background: var(--jz-primary-light);
  font-size: 20px;
}

.console-meta {
  flex: 1;
  min-width: 0;
}

.console-name-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.console-name {
  color: var(--jz-text);
  font-size: 15px;
  font-weight: 650;
  min-width: 0;
}

.console-status-tag {
  flex-shrink: 0;
}

.status-dot {
  display: inline-block;
  width: 6px;
  height: 6px;
  margin-right: 4px;
  border-radius: 50%;
  vertical-align: middle;

  &.is-online {
    background: var(--el-color-success);
  }

  &.is-offline {
    background: var(--el-color-danger);
  }
}

.console-url {
  margin-top: 4px;
  color: var(--jz-text-muted);
  font-size: 12px;
  line-height: 1.4;
  word-break: break-all;
}

.console-account,
.console-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.operation-grid {
  .el-col {
    margin-bottom: 16px;
  }
}

.operation-card {
  height: 100%;
}

.send-result,
.message-table,
.result-descriptions,
.cache-result {
  margin-top: 14px;
}

.upload-path {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  margin-bottom: 14px;
  border: 1px solid var(--jz-border);
  border-radius: 8px;
  color: var(--jz-text-secondary);
  background: var(--jz-surface-soft);

  .el-icon {
    color: var(--jz-primary);
    font-size: 22px;
  }
}

.upload-path-label {
  font-size: 12px;
  color: var(--jz-text-muted);
}

.upload-path-value {
  margin-top: 2px;
  color: var(--jz-text);
  font-weight: 650;
  word-break: break-all;
}

.upload-form {
  padding: 0;
  margin-bottom: 14px;
  border: none;
  background: transparent;
}

.upload-icon {
  color: var(--jz-text-muted);
  font-size: 46px;
}

.upload-actions,
.cache-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
}

.cache-form {
  padding: 16px;
  border: 1px solid var(--jz-border);
  border-radius: 8px;
  background: var(--jz-surface-soft);
}

.cache-read-panel {
  display: grid;
  grid-template-columns: minmax(190px, 260px) minmax(0, 1fr);
  gap: 14px;
  margin-top: 14px;
}

.cache-read-status,
.cache-read-content {
  min-width: 0;
  padding: 14px;
  border: 1px solid var(--jz-border);
  border-radius: 8px;
  background: #fff;
}

.cache-read-status {
  display: flex;
  align-items: center;
  gap: 12px;
  color: var(--jz-warning);

  &.is-hit {
    color: var(--jz-success);
  }

  .el-icon {
    font-size: 28px;
  }
}

.cache-read-title {
  color: var(--jz-text);
  font-size: 16px;
  font-weight: 700;
}

.cache-read-time {
  margin-top: 3px;
  color: var(--jz-text-muted);
  font-size: 12px;
}

.cache-read-key {
  color: var(--jz-text-muted);
  font-size: 12px;
  word-break: break-all;
}

.cache-read-content pre {
  min-height: 54px;
  padding: 12px;
  margin: 8px 0 0;
  border-radius: 8px;
  color: var(--jz-text);
  background: #f8fafc;
  white-space: pre-wrap;
  word-break: break-all;
}

.cache-log {
  margin-top: 16px;
}

@media (max-width: 900px) {
  .console-item {
    min-height: 0;
  }

  .cache-read-panel {
    grid-template-columns: 1fr;
  }
}
</style>
