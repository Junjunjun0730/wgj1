import axios from 'axios'

const API_BASE_URL = 'http://localhost:8080/word'

export const wordApi = {
  async uploadFile(file) {
    const formData = new FormData()
    
    // 在文件名后添加时间戳（yyyyMMddmmss格式）
    const now = new Date()
    const year = now.getFullYear()
    const month = String(now.getMonth() + 1).padStart(2, '0')
    const day = String(now.getDate()).padStart(2, '0')
    const hours = String(now.getHours()).padStart(2, '0')
    const minutes = String(now.getMinutes()).padStart(2, '0')
    const seconds = String(now.getSeconds()).padStart(2, '0')
    const timestamp = `${year}${month}${day}${hours}${minutes}${seconds}`
    const originalName = file.name
    const lastDotIndex = originalName.lastIndexOf('.')
    const nameWithoutExt = originalName.substring(0, lastDotIndex)
    const ext = originalName.substring(lastDotIndex)
    const newFileName = `${nameWithoutExt}-${timestamp}${ext}`
    
    // 创建新的File对象
    const newFile = new File([file], newFileName, { type: file.type })
    formData.append('file', newFile)

    const response = await axios.post(`${API_BASE_URL}/upload`, formData)
    const result = response.data
    
    if (result.code !== 200) {
      throw new Error(result.message)
    }
    return result.data
  },

  async getAnalysisResult(taskId, params = {}) {
    const response = await axios.get(`${API_BASE_URL}/${taskId}`, {
      params: {
        sortBy: params.sortBy || 'frequency',
        order: params.order || 'desc',
        limit: params.limit || 0
      }
    })
    const result = response.data
    
    if (result.code !== 200) {
      throw new Error(result.message)
    }
    return result.data
  },

  async getHistory() {
    const response = await axios.get(`${API_BASE_URL}/history`)
    const result = response.data
    
    if (result.code !== 200) {
      throw new Error(result.message)
    }
    return result.data
  },

  async deleteTask(taskId) {
    const response = await axios.delete(`${API_BASE_URL}/${taskId}`)
    const result = response.data
    
    if (result.code !== 200) {
      throw new Error(result.message)
    }
    return result.data
  }
}
