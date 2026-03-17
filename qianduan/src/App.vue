<script setup>
import { ref, onMounted } from 'vue'
import { useWordStore } from './stores/word'
import { wordApi } from './api/wordApi'
import History from './components/History.vue'
import Static from './components/Static.vue'

const wordStore = useWordStore()
const fileInput = ref(null)

onMounted(async () => {
  await loadHistory()
})

async function loadHistory() {
  try {
    wordStore.setLoading(true)
    wordStore.clearError()
    const data = await wordApi.getHistory()
    wordStore.setHistoryRecords(data.records)
  } catch (error) {
    wordStore.setError(error.message)
  } finally {
    wordStore.setLoading(false)
  }
}

function triggerFileUpload() {
  if (fileInput.value) {
    fileInput.value.click()
  }
}

async function handleFileUpload(event) {
  const file = event.target.files[0]
  if (!file) return

  if (!file.name.endsWith('.txt')) {
    wordStore.setError('仅支持.txt格式文件')
    return
  }

  try {
    wordStore.setLoading(true)
    wordStore.clearError()
    const uploadResult = await wordApi.uploadFile(file)

    const record = {
      taskId: uploadResult.taskId,
      fileName: uploadResult.fileName,
      status: 'SUCCESS',
      createdAt: new Date().toISOString()
    }
    wordStore.addHistoryRecord(record)

    await loadAnalysisResult(uploadResult.taskId)
  } catch (error) {
    wordStore.setError(error.message)
  } finally {
    wordStore.setLoading(false)
    if (fileInput.value) {
      fileInput.value.value = ''
    }
  }
}

async function loadAnalysisResult(taskId) {
  try {
    wordStore.setLoading(true)
    wordStore.clearError()
    const result = await wordApi.getAnalysisResult(taskId, { limit: 20 })
    wordStore.setCurrentTaskId(taskId)
    wordStore.setCurrentAnalysisResult(result)
  } catch (error) {
    wordStore.setError(error.message)
  } finally {
    wordStore.setLoading(false)
  }
}
</script>

<template>
  <div class="container">
    <div class="header">
      <h1>词频统计</h1>
      <div class="upload-container">
        <input
          ref="fileInput"
          type="file"
          accept=".txt"
          @change="handleFileUpload"
          class="file-input"
        />
        <button class="upload-btn" @click="triggerFileUpload" :disabled="wordStore.loading">
          {{ wordStore.loading ? '处理中...' : '上传文件' }}
        </button>
      </div>
    </div>

    <div class="error-message" v-if="wordStore.error">
      {{ wordStore.error }}
      <button @click="wordStore.clearError()">×</button>
    </div>

    <div class="main-content">
      <History />
      <Static />
    </div>
  </div>
</template>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.container {
  width: 100%;
  height: 100vh;
  display: flex;
  flex-direction: column;
  font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Display', 'SF Pro Text', 'Helvetica Neue', Arial, sans-serif;
  background: #f5f5f7;
  color: #1d1d1f;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 40px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header h1 {
  font-size: 28px;
  font-weight: 600;
  letter-spacing: -0.5px;
  color: #1d1d1f;
}

.upload-btn {
  padding: 12px 28px;
  background: #52a4e7;
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  letter-spacing: -0.3px;
  box-shadow: 6px 6px 12px rgba(82, 164, 231, 0.3), -6px -6px 12px rgba(255, 255, 255, 0.8);
}

.upload-btn:hover:not(:disabled) {
  background: #4a9ad6;
  box-shadow: 8px 8px 16px rgba(82, 164, 231, 0.4), -8px -8px 16px rgba(255, 255, 255, 0.9);
  transform: translateY(-2px);
}

.upload-btn:active:not(:disabled) {
  background: #428fc5;
  box-shadow: inset 4px 4px 8px rgba(82, 164, 231, 0.3), inset -4px -4px 8px rgba(255, 255, 255, 0.5);
  transform: translateY(0);
}

.upload-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.upload-container {
  position: relative;
  display: inline-block;
}

.file-input {
  position: absolute;
  width: 0.1px;
  height: 0.1px;
  opacity: 0;
  overflow: hidden;
  z-index: -1;
}

.error-message {
  margin: 20px 40px;
  padding: 16px 20px;
  background: #fff3f3;
  color: #1d1d1f;
  border-radius: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 15px;
  font-weight: 500;
}

.error-message button {
  background: none;
  border: none;
  color: #1d1d1f;
  font-size: 24px;
  cursor: pointer;
  padding: 0 8px;
  opacity: 0.6;
  transition: opacity 0.2s;
}

.error-message button:hover {
  opacity: 1;
}

.main-content {
  display: flex;
  flex: 1;
  overflow: hidden;
  padding: 40px;
  gap: 40px;
}




</style>
