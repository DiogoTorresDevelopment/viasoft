import axios from 'axios'
import { v4 as uuidv4 } from 'uuid'

const BASE_URL = import.meta.env.VITE_API_URL || '' 

const instance = axios.create({
  baseURL: BASE_URL, 
  headers: {
    'Content-Type': 'application/json',
  }
})

// garante um Correlation-Id por aba
const KEY = 'x-correlation-id'
let correlationId = localStorage.getItem(KEY)
if (!correlationId) {
  correlationId = uuidv4()
  localStorage.setItem(KEY, correlationId)
}

instance.interceptors.request.use((config) => {
  config.headers.set?.('X-Correlation-Id', correlationId!)
  return config
})

export default instance
