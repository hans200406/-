const BASE_URL = 'http://localhost:8090'

function request(url, method, data) {
  return new Promise((resolve, reject) => {
    wx.request({
      url: BASE_URL + url,
      method: method,
      data: data,
      timeout: 15000,
      header: {
        'content-type': 'application/json'
      },
      success(res) {
        const code = res.data.code
        if (code === 200 || code === '200' || code === 0 || code === '0') {
          resolve(res.data)
        } else {
          wx.showToast({ title: res.data.msg || '请求失败', icon: 'none' })
          reject(res.data)
        }
      },
      fail(err) {
        if (err.errMsg && err.errMsg.indexOf('timeout') !== -1) {
          wx.showToast({ title: '请求超时，请重试', icon: 'none' })
        } else {
          wx.showToast({ title: '网络错误，请检查后端服务', icon: 'none' })
        }
        reject(err)
      }
    })
  })
}

module.exports = {
  get: (url, data) => request(url, 'GET', data),
  post: (url, data) => request(url, 'POST', data)
}