function setUserInfo(userInfo) {
  wx.setStorageSync('userInfo', userInfo)
}

function getUserInfo() {
  return wx.getStorageSync('userInfo') || null
}

function clearUserInfo() {
  wx.removeStorageSync('userInfo')
}

function isLoggedIn() {
  return getUserInfo() !== null
}

module.exports = {
  setUserInfo,
  getUserInfo,
  clearUserInfo,
  isLoggedIn
}