import http from './http'

export function login(data) {
  return http.post('/auth/login', data)
}

export function register(data) {
  return http.post('/auth/register', data)
}

export function fetchMe() {
  return http.get('/auth/me')
}

export function fetchUsers(params) {
  return http.get('/users', { params })
}

export function updateUserStatus(id, status) {
  return http.put(`/users/${id}/status`, { status })
}
