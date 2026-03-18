import axios from 'axios'

const API_BASE_URL = 'http://localhost:8080/word'

export const wordApi = {
  async uploadFile(file) {
    const formData = new FormData()
    formData.append('file', file)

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
