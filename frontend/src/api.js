import axios from 'axios'

// Spring Boot 백엔드 주소
// - 배포(Vercel): Render 백엔드, 로컬 개발: localhost:8080
// - 다른 주소를 쓰려면 VITE_API_URL 환경변수로 바꾼다.
export const API_BASE_URL =
  import.meta.env.VITE_API_URL || (import.meta.env.PROD ? 'https://travelog-team08-api.onrender.com' : 'http://localhost:8080')

// 실제 REST API 호출용 axios (Mirage mock 서버와 구분)
const api = axios.create({ baseURL: `${API_BASE_URL}/api` })

// 백엔드 ErrorResponse {status, message}에서 화면에 보여줄 메시지를 꺼낸다.
export function errorMessage(error, fallback = '요청을 처리하지 못했습니다.') {
  return error?.response?.data?.message || fallback
}

// 백엔드가 주는 /api/... 경로를 전체 주소로 바꾼다. (img src, 다운로드 링크용)
export function apiUrl(path) {
  return `${API_BASE_URL}${path}`
}

export default api
