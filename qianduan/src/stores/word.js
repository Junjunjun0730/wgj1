import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useWordStore = defineStore('word', () => {
  const historyRecords = ref([])
  const currentTaskId = ref(null)
  const currentAnalysisResult = ref(null)
  const loading = ref(false)
  const error = ref(null)

  function setHistoryRecords(records) {
    historyRecords.value = records
  }

  function setCurrentTaskId(taskId) {
    currentTaskId.value = taskId
  }

  function setCurrentAnalysisResult(result) {
    currentAnalysisResult.value = result
  }

  function setLoading(isLoading) {
    loading.value = isLoading
  }

  function setError(errorMessage) {
    error.value = errorMessage
  }

  function clearError() {
    error.value = null
  }

  function addHistoryRecord(record) {
    historyRecords.value.unshift(record)
  }

  function removeHistoryRecord(taskId) {
    historyRecords.value = historyRecords.value.filter(r => r.taskId !== taskId)
    if (currentTaskId.value === taskId) {
      currentTaskId.value = null
      currentAnalysisResult.value = null
    }
  }

  return {
    historyRecords,
    currentTaskId,
    currentAnalysisResult,
    loading,
    error,
    setHistoryRecords,
    setCurrentTaskId,
    setCurrentAnalysisResult,
    setLoading,
    setError,
    clearError,
    addHistoryRecord,
    removeHistoryRecord
  }
})
