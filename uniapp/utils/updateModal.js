// utils/updateModal.js
export function showUpdateModal($u, updateInfo) {
  if (!$u) {
    console.warn('请传入 $u')
    return
  }

  const content = updateInfo.content.replace(/\n/g, '<br>')

  $u.showModal({
    title: updateInfo.title || '发现新版本',
    titleStyle: { textAlign: 'center', fontSize: '32rpx', color: '#FF0000' },
    content,
    showCancel: !updateInfo.isForce,
    confirmText: '立即升级',
    cancelText: '稍后更新',
    success: res => {
      if (res.confirm && updateInfo.downloadUrl) {
        uni.downloadFile({ url: updateInfo.downloadUrl })
      }
    }
  })
}
