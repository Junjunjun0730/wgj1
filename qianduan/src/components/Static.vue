<script setup>
import { ref, onMounted, watch } from 'vue'
import { useWordStore } from '../stores/word'
import * as echarts from 'echarts'

const wordStore = useWordStore()
const chartRef = ref(null)
let chartInstance = null
const barColor = ref('#409EFF')

onMounted(() => {
  initChart()
  window.addEventListener('resize', handleResize)
})

function handleResize() {
  if (chartInstance) {
    chartInstance.resize()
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
      }
    ],
    xAxis: {
      type: 'category',
      data: words,
      axisLabel: {
        interval: 0,
        rotate: 0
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

function updateChartColor() {
  if (wordStore.currentAnalysisResult) {
    updateChart(wordStore.currentAnalysisResult.wordFrequencies)
  }
}

// 监听分析结果变化，自动更新图表
watch(
  () => wordStore.currentAnalysisResult,
  (newResult) => {
    if (newResult) {
      updateChart(newResult.wordFrequencies)
    } else {
      updateChart([])
    }
  }
)
</script>

<template>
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
</template>

<style scoped>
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
</style>