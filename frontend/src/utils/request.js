import axios from "axios"

const request = axios.create({
  timeout: 60000,
  withCredentials: true
})

export function getErrorMessage(error, fallback = "请求失败") {
  return error?.response?.data?.message || error?.message || fallback
}

export default request
