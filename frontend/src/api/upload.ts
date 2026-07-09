import http from './http'

export const uploadFile = async (file: File): Promise<{ success: boolean; data: { name: string; url: string; size: number }; message: string }> => {
  const formData = new FormData()
  formData.append('file', file)
  return http.post('/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}
