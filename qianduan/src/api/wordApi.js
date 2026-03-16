const API_BASE_URL = 'http://localhost:8080/word'

export const wordApi = {
  async uploadFile(file) {
    const formData = new FormData()
    formData.append('file', file)

    const response = await fetch(`${API_BASE_URL}/upload`, {
      method: 'POST',
      body: formData
    })

    const result = await response.json()
    if (result.code !== 200) {
      throw new Error(result.message)
    }
    return result.data
  },

  async getAnalysisResult(taskId, params = {}) {
    const queryParams = new URLSearchParams({
      sortBy: params.sortBy || 'frequency',
      order: params.order || 'desc',
      limit: params.limit || 0
    })

    const response = await fetch(`${API_BASE_URL}/${taskId}?${queryParams}`)
    const result = await response.json()

    if (result.code !== 200) {
      throw new Error(result.message)
    }
    return result.data
  },

  async getHistory() {
    const response = await fetch(`${API_BASE_URL}/history`)
    const result = await response.json()

    if (result.code !== 200) {
      throw new Error(result.message)
    }
    return result.data
  },

  async deleteTask(taskId) {
    const response = await fetch(`${API_BASE_URL}/${taskId}`, {
      method: 'DELETE'
    })

    const result = await response.json()
    if (result.code !== 200) {
      throw new Error(result.message)
    }
    return result.data
  }
}
