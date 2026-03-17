<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useWordStore } from './stores/word'
import { wordApi } from './api/wordApi'
import * as echarts from 'echarts'

const wordStore = useWordStore()
const chartRef = ref(null)
let chartInstance = null
const showUploadModal = ref(false)
const fileInput = ref(null)
const barColor = ref('#409EFF')

onMounted(async () => {
  await loadHistory()
  initChart()
  window.addEventListener('resize', handleResize)
})

function handleResize() {
  if (chartInstance) {
    chartInstance.resize()
  }
}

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

function initChart() {
  if (chartRef.value) {
    chartInstance = echarts.init(chartRef.value)
    updateChart([])
  }
}

function updateChart(data) {
  if (!chartInstance) return

  const words = data.map(item => item.word)
  const frequencies = data.map(item => item.frequency)

  const option = {
    title: {
      text: '词频统计',
      left: 'center'
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      containLabel: true
    },
    dataZoom: [
      {
        type: 'slider',
        show: true,
        xAxisIndex: [0],
        start: 0,
        end: 100,
        bottom: 10,
        height: 20,
        borderColor: 'transparent',
        fillerColor: 'rgba(64, 158, 255, 0.2)',
        handleStyle: {
          color: barColor.value
        }
      },
      {
        type: 'inside',
        xAxisIndex: [0],
        start: 0,
        end: 100
      },
      {
        type: 'slider',
        show: true,
        yAxisIndex: [0],
        left: '3%',
        right: '4%',
        top: 'middle',
        width: 20,
        start: 0,
        end: 100,
        borderColor: 'transparent',
        fillerColor: 'rgba(64, 158, 255, 0.2)',
        handleStyle: {
          color: barColor.value
        }
      },
      {
        type: 'inside',
        yAxisIndex: [0],
        start: 0,
        end: 100
      }
    ],
    xAxis: {
      type: 'category',
      data: words,
      axisLabel: {
        interval: 0,
        rotate: 45
      }
    },
    yAxis: {
      type: 'value',
      name: '出现次数'
    },
    series: [
      {
        name: '词频',
        type: 'bar',
        data: frequencies,
        itemStyle: {
          color: barColor.value
        }
      }
    ]
  }

  chartInstance.setOption(option)
}

function openUploadModal() {
  showUploadModal.value = true
}

function closeUploadModal() {
  showUploadModal.value = false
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
    closeUploadModal()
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
    updateChart(result.wordFrequencies)
  } catch (error) {
    wordStore.setError(error.message)
  } finally {
    wordStore.setLoading(false)
  }
}

function updateChartColor() {
  if (wordStore.currentAnalysisResult) {
    updateChart(wordStore.currentAnalysisResult.wordFrequencies)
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
      updateChart([])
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
  <div class="container">
    <div class="header">
      <h1>词频统计</h1>
      <button class="upload-btn" @click="openUploadModal" :disabled="wordStore.loading">
        {{ wordStore.loading ? '处理中...' : '上传文件' }}
      </button>
    </div>

    <div class="error-message" v-if="wordStore.error">
      {{ wordStore.error }}
      <button @click="wordStore.clearError()">×</button>
    </div>

    <div class="main-content">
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

      <div class="right-panel">
        <h2>统计结果</h2>
        <div v-if="wordStore.currentAnalysisResult" class="chart-info">
          <div class="info-item">
            <span class="label">文件名</span>
            <span class="value">{{ wordStore.currentAnalysisResult.fileName }}</span>
          </div>
          <div class="info-item">
            <span class="label">总词数</span>
            <span class="value">{{ wordStore.currentAnalysisResult.totalWords }}</span>
          </div>
          <div class="info-item">
            <span class="label">唯一词数</span>
            <span class="value">{{ wordStore.currentAnalysisResult.uniqueWords }}</span>
          </div>
          <div class="info-item color-selector">
            <span class="label">图表颜色</span>
            <input
              type="color"
              v-model="barColor"
              @input="updateChartColor"
              class="color-input"
            />
          </div>
        </div>
        <div ref="chartRef" class="chart-container"></div>
        <div v-if="!wordStore.currentAnalysisResult" class="empty-chart">
          选择历史记录或上传文件查看统计结果
        </div>
      </div>
    </div>

    <div v-if="showUploadModal" class="modal-overlay" @click="closeUploadModal">
      <div class="modal-content" @click.stop>
        <h3>上传文件</h3>
        <p>选择要分析的.txt文件</p>
        <input
          ref="fileInput"
          type="file"
          accept=".txt"
          @change="handleFileUpload"
        />
        <div class="modal-actions">
          <button class="cancel-btn" @click="closeUploadModal">取消</button>
        </div>
      </div>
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
  background: #0071e3;
  color: white;
  border: none;
  border-radius: 980px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  letter-spacing: -0.3px;
}

.upload-btn:hover:not(:disabled) {
  background: #0077ed;
  transform: scale(1.02);
}

.upload-btn:active:not(:disabled) {
  transform: scale(0.98);
}

.upload-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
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

.right-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white;
  border-radius: 20px;
  padding: 32px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
  overflow: hidden;
}

.right-panel h2 {
  font-size: 24px;
  font-weight: 600;
  color: #1d1d1f;
  margin-bottom: 24px;
  letter-spacing: -0.5px;
}

.chart-info {
  display: flex;
  gap: 40px;
  margin-bottom: 32px;
  padding: 20px 24px;
  background: #f5f5f7;
  border-radius: 16px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-item.color-selector {
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
}

.info-item .label {
  color: #86868b;
  font-size: 14px;
  font-weight: 500;
}

.color-input {
  width: 60px;
  height: 36px;
  border: 2px solid #e5e5eb;
  border-radius: 8px;
  cursor: pointer;
  padding: 4px 8px;
  font-size: 14px;
  transition: all 0.2s;
  background: white;
}

.color-input:hover {
  border-color: #0071e3;
}

.color-input::-webkit-color-swatch-wrapper {
  padding: 0;
}

.color-input::-webkit-color-swatch {
  border: none;
  border-radius: 6px;
}

.info-item .value {
  color: #1d1d1f;
  font-weight: 600;
  font-size: 16px;
}

.chart-container {
  flex: 1;
  min-height: 400px;
  border-radius: 16px;
  background: #fafafa;
}

.empty-chart {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #86868b;
  font-size: 17px;
  font-weight: 500;
  background: #fafafa;
  border-radius: 16px;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.2s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

.modal-content {
  background: white;
  padding: 40px;
  border-radius: 20px;
  width: 440px;
  max-width: 90%;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.modal-content h3 {
  font-size: 24px;
  font-weight: 600;
  color: #1d1d1f;
  margin-bottom: 8px;
  letter-spacing: -0.5px;
}

.modal-content p {
  color: #86868b;
  margin-bottom: 24px;
  font-size: 15px;
  font-weight: 500;
}

.modal-content input[type="file"] {
  width: 100%;
  padding: 16px;
  border: 2px dashed #d2d2d7;
  border-radius: 12px;
  margin-bottom: 24px;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.2s;
  background: #f5f5f7;
}

.modal-content input[type="file"]:hover {
  border-color: #0071e3;
  background: #f0f8ff;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.cancel-btn {
  padding: 12px 28px;
  background: #f5f5f7;
  color: #1d1d1f;
  border: none;
  border-radius: 980px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  letter-spacing: -0.3px;
}

.cancel-btn:hover {
  background: #e8e8ed;
}
</style>
