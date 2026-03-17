<script setup>
import { useWordStore } from '../stores/word'
import { wordApi } from '../api/wordApi'

const wordStore = useWordStore()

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

async function handleDeleteTask(taskId) {
  if (!confirm('确定要删除这条记录吗？')) return

  try {
    wordStore.setLoading(true)
    wordStore.clearError()
    await wordApi.deleteTask(taskId)
    wordStore.removeHistoryRecord(taskId)
    if (wordStore.currentTaskId === taskId) {
      wordStore.setCurrentTaskId(null)
      wordStore.setCurrentAnalysisResult(null)
    }
  } catch (error) {
    wordStore.setError(error.message)
  } finally {
    wordStore.setLoading(false)
  }
}

function formatDate(dateString) {
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}
</script>

<template>
  <div class="left-panel">
    <h2>历史记录</h2>
    <div class="history-list">
      <div
        v-for="record in wordStore.historyRecords"
        :key="record.taskId"
        class="history-item"
        :class="{ active: wordStore.currentTaskId === record.taskId }"
        @click="loadAnalysisResult(record.taskId)"
      >
        <div class="history-item-content">
          <div class="file-name">{{ record.fileName }}</div>
          <div class="file-info">
            <span class="status" :class="record.status.toLowerCase()">{{ record.status }}</span>
            <span class="date">{{ formatDate(record.createdAt) }}</span>
          </div>
        </div>
        <button class="delete-btn" @click.stop="handleDeleteTask(record.taskId)" title="删除">
          ×
        </button>
      </div>
      <div v-if="wordStore.historyRecords.length === 0" class="empty-state">
        暂无历史记录
      </div>
    </div>
  </div>
</template>

<style scoped>
.left-panel {
  width: 320px;
  background: white;
  border-radius: 20px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
}

.left-panel h2 {
  padding: 24px 24px 16px;
  font-size: 20px;
  font-weight: 600;
  color: #1d1d1f;
  letter-spacing: -0.3px;
}

.history-list {
  flex: 1;
  overflow-y: auto;
  padding: 0 16px 24px;
}

.history-list::-webkit-scrollbar {
  width: 8px;
}

.history-list::-webkit-scrollbar-track {
  background: transparent;
}

.history-list::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
}

.history-list::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.3);
}

.history-item {
  padding: 16px;
  margin-bottom: 8px;
  background: #f5f5f7;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 2px solid transparent;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.history-item:hover {
  background: #e8e8ed;
  transform: scale(1.01);
}

.history-item.active {
  border-color: #0071e3;
  background: #f0f8ff;
}

.history-item-content {
  flex: 1;
}

.file-name {
  font-weight: 600;
  color: #1d1d1f;
  margin-bottom: 6px;
  font-size: 15px;
  word-break: break-all;
  letter-spacing: -0.2px;
}

.file-info {
  display: flex;
  gap: 10px;
  font-size: 13px;
  color: #86868b;
}

.status {
  padding: 4px 10px;
  border-radius: 6px;
  font-weight: 600;
  font-size: 12px;
}

.status.success {
  background: #d1fae5;
  color: #0c522f;
}

.date {
  color: #86868b;
}

.delete-btn {
  background: none;
  border: none;
  color: #86868b;
  font-size: 22px;
  cursor: pointer;
  padding: 0 8px;
  transition: all 0.2s;
  opacity: 0;
}

.history-item:hover .delete-btn {
  opacity: 1;
}

.delete-btn:hover {
  color: #1d1d1f;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 6px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #86868b;
  font-size: 15px;
  font-weight: 500;
}
</style>