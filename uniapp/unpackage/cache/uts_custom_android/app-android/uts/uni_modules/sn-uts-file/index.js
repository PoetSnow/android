
const { registerUTSInterface, initUTSProxyClass, initUTSProxyFunction, initUTSPackageName, initUTSIndexClassName, initUTSClassName } = uni
const name = 'snUtsFile'
const moduleName = 'android无须权限，选择文件'
const moduleType = ''
const errMsg = ``
const is_uni_modules = true
const pkg = /*#__PURE__*/ initUTSPackageName(name, is_uni_modules)
const cls = /*#__PURE__*/ initUTSIndexClassName(name, is_uni_modules)

const exports = { __esModule: true }



exports.pickerFile = /*#__PURE__*/ initUTSProxyFunction(false, { moduleName, moduleType, errMsg, main: true, package: pkg, class: cls, name: 'pickerFileByJs', keepAlive: false, params: [{"name":"type","type":"string","default":"image/*"},{"name":"callback","type":"UTSCallback"}], return: ""})
uni.registerUTSPlugin('uni_modules/sn-uts-file', exports)
