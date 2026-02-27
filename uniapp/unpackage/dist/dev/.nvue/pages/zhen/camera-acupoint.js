import { f as formatAppLog, _ as _export_sfc, a as onUnload, o as onShow, b as onReady, c as _imports_1 } from "../../_plugin-vue_export-helper.js";
import { getCurrentInstance, ref, reactive, computed, nextTick, watch, openBlock, createElementBlock, createElementVNode, createCommentVNode, normalizeStyle, toDisplayString, Fragment, renderList, normalizeClass } from "vue";
import { _ as _imports_0 } from "../../posture.js";
const DEFAULT_BASE_URL = "https://tcmai.one";
function getToken() {
  const userString = uni.getStorageSync("user");
  if (userString) {
    try {
      const userObject = JSON.parse(userString);
      return userObject && userObject.token ? userObject.token : "";
    } catch (e) {
      formatAppLog("error", "at utils/request.js:20", '解析 storage 中的 "user" 失败:', e);
      return "";
    }
  }
  return "";
}
function getLanguage() {
  const lang = uni.getStorageSync("userLanguage");
  return lang || "en";
}
const loadingTextMap = {
  zh: "加载中...",
  en: "Loading..."
};
let loadingCount = 0;
function showLoading(title) {
  if (!title) {
    const lang = getLanguage();
    title = loadingTextMap[lang] || "加载中...";
  }
  if (loadingCount === 0) {
    uni.showLoading({ title, mask: true });
  }
  loadingCount++;
}
function hideLoading() {
  loadingCount = Math.max(loadingCount - 1, 0);
  if (loadingCount === 0) {
    uni.hideLoading();
  }
}
function handleError(res, customError) {
  if (!customError) {
    uni.showToast({ title: res.message || "请求失败", icon: "none" });
  }
}
function request({
  url,
  method = "GET",
  data = {},
  header = {},
  showLoading: needLoading = true,
  loadingText,
  baseURL = DEFAULT_BASE_URL,
  customError = false
  // 是否自定义错误处理
}) {
  const token = getToken();
  const userLanguage = uni.getStorageSync("userLanguage") || "en";
  const realHeader = {
    "Content-Type": "application/json",
    "Accept-Language": userLanguage,
    ...header
  };
  if (token) {
    realHeader["Authorization"] = token;
  }
  formatAppLog("log", "at utils/request.js:90", "接口参数", data);
  if (needLoading)
    showLoading(loadingText);
  return new Promise((resolve, reject) => {
    uni.request({
      url: baseURL + url,
      method,
      data,
      header: realHeader,
      success: (res) => {
        if (needLoading)
          hideLoading();
        formatAppLog("log", "at utils/request.js:101", "接口返回", res);
        if (res.statusCode === 200) {
          if (res.data && (res.data.code === 0 || res.data.success)) {
            resolve(res.data);
          } else {
            handleError(res.data, customError);
            reject(res.data);
          }
        } else if (res.statusCode === 401) {
          uni.$emit("logout");
          uni.showToast({ title: "请重新登录", icon: "none" });
          setTimeout(() => {
            uni.navigateTo({ url: "/pages/login/index" });
          }, 100);
          reject(res.data);
        } else {
          handleError(res.data, customError);
          reject(res.data);
        }
      },
      fail: (err) => {
        if (needLoading)
          hideLoading();
        if (!customError) {
          uni.showToast({ title: "网络错误", icon: "none" });
        }
        reject(err);
      }
    });
  });
}
function getpartlist(data) {
  return request({
    url: "/api/v1/hospital/acupoint/part/list",
    method: "get",
    showLoading: false
  });
}
const _style_0 = { "container": { "": { "flex": 1, "backgroundColor": "#000000" } }, "live-pusher": { "": { "position": "absolute", "top": 0, "left": 0 } }, "ui-overlay": { "": { "position": "absolute", "top": 0, "left": 0, "right": 0, "bottom": 0, "justifyContent": "space-between", "alignItems": "center" } }, "face-mask-wrapper": { "": { "position": "absolute", "top": 0, "left": 0, "overflow": "hidden" } }, "face-mask": { "": { "pointerEvents": "none", "zIndex": 1 } }, "top-instructions": { "": { "marginTop": "40rpx", "alignItems": "center" } }, "instructions-small": { "": { "color": "#ffffff", "fontSize": "26rpx", "lineHeight": "40rpx" } }, "instructions-large": { "": { "color": "#ffffff", "fontSize": "36rpx", "fontWeight": "bold", "marginTop": "20rpx" } }, "controls": { "": { "position": "absolute", "bottom": 0, "left": 0, "right": 0, "height": "250rpx", "justifyContent": "flex-start", "backgroundColor": "#ffffff" } }, "switch-bar": { "": { "width": "750rpx", "height": "80rpx", "backgroundColor": "#ffffff", "flexDirection": "row" } }, "switch-item": { "": { "flexShrink": 0, "paddingTop": "10rpx", "paddingRight": "5rpx", "paddingBottom": "10rpx", "paddingLeft": "5rpx", "justifyContent": "center", "alignItems": "center" } }, "switch-text": { "": { "fontSize": "26rpx", "color": "#333333", "backgroundColor": "rgba(0,0,0,0.05)", "borderRadius": "30rpx", "paddingTop": "6rpx", "paddingRight": "16rpx", "paddingBottom": "6rpx", "paddingLeft": "16rpx" }, ".active": { "backgroundColor": "#0d6eff", "color": "#ffffff" } }, "control-buttons-row": { "": { "flexDirection": "row", "justifyContent": "space-around", "alignItems": "center", "marginTop": "10rpx", "flex": 1 } }, "control-button": { "": { "width": "150rpx", "alignItems": "center" } }, "control-icon": { "": { "width": "60rpx", "height": "60rpx", "marginBottom": "12rpx" } }, "control-text": { "": { "color": "#333333", "fontSize": "24rpx", "textAlign": "center" } }, "shutter-button-wrapper": { "": { "width": "150rpx", "height": "150rpx", "backgroundColor": "#cccccc", "borderRadius": "75rpx", "justifyContent": "center", "alignItems": "center" } }, "shutter-button-inner": { "": { "width": "130rpx", "height": "130rpx", "backgroundColor": "#1296db", "borderRadius": "65rpx" } } };
const _sfc_main = {
  __name: "camera-acupoint",
  setup(__props, { expose: __expose }) {
    var _a;
    __expose();
    const instance = (_a = getCurrentInstance()) == null ? void 0 : _a.proxy;
    let livePusherContext = null;
    const postureText = uni.$t("zhen.posture");
    const switchText = uni.$t("zhen.switch");
    const devicePosition = ref("front");
    const livePusherLayout = reactive({ width: 0, height: 0 });
    const localMirror = ref("auto");
    var switchItems = ref([]);
    const selectedIndex = ref(0);
    const currentMaskImg = computed(() => {
      return switchItems.value.length > 0 ? switchItems.value[selectedIndex.value].img_url : "";
    });
    const maskImageSize = reactive({ width: 0, height: 0 });
    const currentTextTips = computed(() => {
      return switchItems.value.length > 0 ? switchItems.value[selectedIndex.value].remark || uni.$t("zhen.acupoint_photo_tip") : uni.$t("zhen.acupoint_photo_tip");
    });
    onUnload(() => {
      if (livePusherContext) {
        livePusherContext.stopPreview({
          success: () => formatAppLog("log", "at pages/zhen/camera-acupoint.nvue:103", "预览已停止")
        });
        livePusherContext = null;
      }
    });
    onShow(() => {
      isTaking.value = false;
      if (livePusherContext) {
        livePusherContext.startPreview({
          success: () => formatAppLog("log", "at pages/zhen/camera-acupoint.nvue:113", "返回后重新开启预览成功"),
          fail: (err) => formatAppLog("error", "at pages/zhen/camera-acupoint.nvue:114", "返回后开启预览失败", err)
        });
      }
      uni.setNavigationBarTitle({ title: uni.$t("acupoint.title") });
    });
    onReady(() => {
      uni.getSystemInfo({
        success: async (res) => {
          const ress = await getpartlist();
          switchItems.value = ress.result;
          livePusherLayout.width = res.windowWidth;
          const rpxToPx = (rpx) => rpx * (res.windowWidth / 750);
          livePusherLayout.height = res.windowHeight - rpxToPx(250);
          nextTick(() => {
            livePusherContext = uni.createLivePusherContext("livePusher", instance);
            setTimeout(() => {
              livePusherContext.startPreview({
                success: () => formatAppLog("log", "at pages/zhen/camera-acupoint.nvue:136", "摄像头预览已开启"),
                fail: (err) => formatAppLog("error", "at pages/zhen/camera-acupoint.nvue:137", "摄像头预览开启失败", err)
              });
            }, 500);
            calculateMaskImageSize();
          });
        }
      });
    });
    async function calculateMaskImageSize() {
      if (!currentMaskImg.value || !livePusherLayout.width || !livePusherLayout.height) {
        return;
      }
      try {
        const imgInfo = await new Promise((resolve, reject) => {
          uni.getImageInfo({
            src: currentMaskImg.value,
            success: resolve,
            fail: reject
          });
        });
        const imgWidth = imgInfo.width;
        const imgHeight = imgInfo.height;
        const containerWidth = livePusherLayout.width;
        const containerHeight = livePusherLayout.height;
        const imgRatio = imgWidth / imgHeight;
        maskImageSize.width = containerWidth;
        maskImageSize.height = containerWidth / imgRatio;
        if (maskImageSize.height > containerHeight) {
          maskImageSize.height = containerHeight;
        }
      } catch (error) {
        formatAppLog("error", "at pages/zhen/camera-acupoint.nvue:186", "获取图片信息失败:", error);
        maskImageSize.width = livePusherLayout.width;
        maskImageSize.height = livePusherLayout.height;
      }
    }
    function selectItem(index) {
      selectedIndex.value = index;
      nextTick(() => {
        calculateMaskImageSize();
      });
    }
    function goToPostureGuide() {
      uni.navigateTo({
        url: `/pages/zhen/posture-guide?type=4`
      });
    }
    function switchCamera() {
      if (!livePusherContext)
        return;
      livePusherContext.switchCamera({
        success: () => {
          devicePosition.value = devicePosition.value === "back" ? "front" : "back";
          formatAppLog("log", "at pages/zhen/camera-acupoint.nvue:214", "摄像头已切换至:", devicePosition.value);
        }
      });
    }
    watch(
      () => currentMaskImg.value,
      () => {
        if (livePusherLayout.width && livePusherLayout.height) {
          calculateMaskImageSize();
        }
      }
    );
    watch(
      () => [livePusherLayout.width, livePusherLayout.height],
      () => {
        if (currentMaskImg.value && livePusherLayout.width && livePusherLayout.height) {
          calculateMaskImageSize();
        }
      }
    );
    const isTaking = ref(false);
    function takePhoto() {
      if (!livePusherContext || isTaking.value)
        return;
      isTaking.value = true;
      livePusherContext.snapshot({
        quality: "high",
        success: (res) => {
          formatAppLog("log", "at pages/zhen/camera-acupoint.nvue:245", "拍照成功，路径:", res);
          var acupoint_id = switchItems.value[selectedIndex.value].id;
          uni.navigateTo({
            url: `/pages/zhen/preview?path=${encodeURIComponent(
              res.message.tempImagePath
            )}&cameraSource=acupoint&acupoint_id=${acupoint_id}`
          });
        },
        fail: (err) => {
          formatAppLog("error", "at pages/zhen/camera-acupoint.nvue:254", "拍照失败:", err);
          uni.showToast({ title: "拍照失败", icon: "error" });
          isTaking.value = false;
        }
      });
    }
    function onStateChange(e) {
    }
    let permissionDeniedHandled = false;
    function onLiveError(e) {
      formatAppLog("error", "at pages/zhen/camera-acupoint.nvue:267", "LivePusher 错误:", e.detail);
      const { errMsg, errCode } = e.detail;
      if (permissionDeniedHandled)
        return;
      if ([10001, 10002, 10003].includes(errCode)) {
        permissionDeniedHandled = true;
        uni.showModal({
          title: "权限未授权",
          content: "您已禁止相机或麦克风权限，将返回上一页。",
          showCancel: false,
          success: () => {
            uni.navigateBack();
          }
        });
        return;
      }
      uni.showModal({
        title: "相机错误",
        content: errMsg || "未知错误，请重试",
        showCancel: false
      });
    }
    const __returned__ = { instance, get livePusherContext() {
      return livePusherContext;
    }, set livePusherContext(v) {
      livePusherContext = v;
    }, postureText, switchText, devicePosition, livePusherLayout, localMirror, get switchItems() {
      return switchItems;
    }, set switchItems(v) {
      switchItems = v;
    }, selectedIndex, currentMaskImg, maskImageSize, currentTextTips, calculateMaskImageSize, selectItem, goToPostureGuide, switchCamera, isTaking, takePhoto, onStateChange, get permissionDeniedHandled() {
      return permissionDeniedHandled;
    }, set permissionDeniedHandled(v) {
      permissionDeniedHandled = v;
    }, onLiveError, ref, reactive, computed, getCurrentInstance, nextTick, watch, get onReady() {
      return onReady;
    }, get onShow() {
      return onShow;
    }, get onUnload() {
      return onUnload;
    }, get getpartlist() {
      return getpartlist;
    } };
    Object.defineProperty(__returned__, "__isScriptSetup", { enumerable: false, value: true });
    return __returned__;
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return openBlock(), createElementBlock("scroll-view", {
    scrollY: true,
    showScrollbar: true,
    enableBackToTop: true,
    bubble: "true",
    style: { flexDirection: "column" }
  }, [
    createElementVNode("view", { class: "container" }, [
      createCommentVNode(" Camera Feed (live-pusher) "),
      $setup.livePusherLayout.width && $setup.livePusherLayout.height ? (openBlock(), createElementBlock("live-pusher", {
        key: 0,
        id: "livePusher",
        class: "live-pusher",
        style: normalizeStyle({ width: $setup.livePusherLayout.width + "px", height: $setup.livePusherLayout.height + "px" }),
        enableMic: false,
        beauty: "0",
        whiteness: "0",
        autoFocus: true,
        muted: true,
        localMirror: $setup.localMirror,
        minBitrate: "1000",
        audioQuality: "16KHz",
        mode: "FHD",
        devicePosition: $setup.devicePosition,
        onStatechange: $setup.onStateChange,
        onError: $setup.onLiveError
      }, null, 44, ["localMirror", "devicePosition"])) : createCommentVNode("v-if", true),
      createCommentVNode(" UI Overlay Layer "),
      createElementVNode("view", { class: "ui-overlay" }, [
        createCommentVNode(" Top Instruction Text "),
        createElementVNode("view", { class: "top-instructions" }, [
          createElementVNode(
            "u-text",
            { class: "instructions-small" },
            toDisplayString($setup.currentTextTips),
            1
            /* TEXT */
          )
        ]),
        createCommentVNode(" Face Shape Mask "),
        createElementVNode(
          "view",
          {
            class: "face-mask-wrapper",
            style: normalizeStyle({ width: $setup.livePusherLayout.width + "px", height: $setup.livePusherLayout.height + "px" })
          },
          [
            $setup.maskImageSize.width > 0 && $setup.maskImageSize.height > 0 ? (openBlock(), createElementBlock("u-image", {
              key: 0,
              class: "face-mask",
              src: $setup.currentMaskImg,
              style: normalizeStyle({ width: $setup.maskImageSize.width + "px", height: $setup.maskImageSize.height + "px" })
            }, null, 12, ["src"])) : createCommentVNode("v-if", true)
          ],
          4
          /* STYLE */
        ),
        createCommentVNode(" Bottom Controls "),
        createElementVNode("view", { class: "controls" }, [
          createCommentVNode(" 横向切换栏 "),
          createElementVNode("scroller", {
            class: "switch-bar",
            scrollDirection: "horizontal",
            showScrollbar: "false"
          }, [
            (openBlock(true), createElementBlock(
              Fragment,
              null,
              renderList($setup.switchItems, (item, index) => {
                return openBlock(), createElementBlock("view", {
                  key: index,
                  class: normalizeClass(["switch-item", { active: $setup.selectedIndex === index }]),
                  onClick: ($event) => $setup.selectItem(index)
                }, [
                  createElementVNode(
                    "u-text",
                    {
                      class: normalizeClass(["switch-text", { active: $setup.selectedIndex === index }])
                    },
                    toDisplayString(item.body_name),
                    3
                    /* TEXT, CLASS */
                  )
                ], 10, ["onClick"]);
              }),
              128
              /* KEYED_FRAGMENT */
            ))
          ]),
          createCommentVNode(" 拍照与切换摄像头 "),
          createElementVNode("view", { class: "control-buttons-row" }, [
            createElementVNode("view", {
              class: "control-button",
              onClick: $setup.goToPostureGuide
            }, [
              createElementVNode("u-image", {
                class: "control-icon",
                src: _imports_0
              }),
              createElementVNode("u-text", { class: "control-text" }, "正确姿势")
            ]),
            createElementVNode("view", {
              class: "shutter-button-wrapper",
              onClick: $setup.takePhoto
            }, [
              createElementVNode("view", { class: "shutter-button-inner" })
            ]),
            createElementVNode("view", {
              class: "control-button",
              onClick: $setup.switchCamera
            }, [
              createElementVNode("u-image", {
                class: "control-icon",
                src: _imports_1
              }),
              createElementVNode(
                "u-text",
                { class: "control-text" },
                toDisplayString($setup.switchText),
                1
                /* TEXT */
              )
            ])
          ])
        ])
      ])
    ])
  ]);
}
const cameraAcupoint = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["styles", [_style_0]], ["__file", "E:/VS2022Work/AI-H5/app/pages/zhen/camera-acupoint.nvue"]]);
export {
  cameraAcupoint as default
};
