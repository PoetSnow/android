import { _ as _export_sfc, o as onShow, a as onUnload, b as onReady, f as formatAppLog, c as _imports_1 } from "../../_plugin-vue_export-helper.js";
import { getCurrentInstance, ref, reactive, computed, nextTick, openBlock, createElementBlock, createElementVNode, normalizeStyle, createCommentVNode, toDisplayString } from "vue";
import { _ as _imports_0 } from "../../posture.js";
const _style_0 = { "container": { "": { "flex": 1, "backgroundColor": "#000000" } }, "live-pusher": { "": { "position": "absolute", "top": 0, "left": 0 } }, "ui-overlay": { "": { "position": "absolute", "top": 0, "left": 0, "right": 0, "bottom": 0, "justifyContent": "space-between", "alignItems": "center", "zIndex": 20 } }, "face-mask": { "": { "position": "absolute", "top": 0, "left": 0, "width": 100, "pointerEvents": "none", "zIndex": 1 } }, "top-instructions": { "": { "marginTop": "40rpx", "alignItems": "center", "position": "absolute", "left": 0, "width": "750rpx", "color": "#ffffff", "zIndex": 20 } }, "instructions-small": { "": { "color": "#ffffff", "fontSize": "26rpx", "lineHeight": "40rpx" } }, "instructions-large": { "": { "color": "#ffffff", "fontSize": "36rpx", "fontWeight": "bold", "marginTop": "20rpx" } }, "controls": { "": { "position": "absolute", "bottom": 0, "left": 0, "right": 0, "height": "190rpx", "justifyContent": "flex-start", "backgroundColor": "#ffffff" } }, "switch-text": { ".active": { "backgroundColor": "#0d6eff", "color": "#ffffff" } }, "control-buttons-row": { "": { "flexDirection": "row", "justifyContent": "space-around", "alignItems": "center", "marginTop": "10rpx", "flex": 1 } }, "control-button": { "": { "width": "150rpx", "alignItems": "center" } }, "control-icon": { "": { "width": "60rpx", "height": "60rpx", "marginBottom": "12rpx" } }, "control-text": { "": { "color": "#333333", "fontSize": "24rpx", "textAlign": "center" } }, "shutter-button-wrapper": { "": { "width": "150rpx", "height": "150rpx", "backgroundColor": "#cccccc", "borderRadius": "75rpx", "justifyContent": "center", "alignItems": "center" } }, "shutter-button-inner": { "": { "width": "130rpx", "height": "130rpx", "backgroundColor": "#1296db", "borderRadius": "65rpx" } }, "skip-prompt-box": { "": { "position": "absolute", "bottom": "350rpx", "display": "flex", "alignItems": "center", "width": "750rpx", "paddingTop": 8, "paddingRight": 46, "paddingBottom": 8, "paddingLeft": 46, "borderRadius": 20, "zIndex": 60, "flexDirection": "row", "justifyContent": "center", "cursor": "pointer" } }, "skip-normal": { "": { "fontSize": "26rpx", "color": "#ffffff" } }, "skip-highlight": { "": { "fontSize": "26rpx", "color": "#ffd966" } } };
const _sfc_main = {
  __name: "camera-face",
  setup(__props, { expose: __expose }) {
    var _a;
    __expose();
    const instance = (_a = getCurrentInstance()) == null ? void 0 : _a.proxy;
    let livePusherContext = null;
    const postureText = uni.$t("zhen.posture");
    const switchText = uni.$t("zhen.switch");
    const devicePosition = ref("front");
    const skip_optional_photos = uni.$t("zhen.skip_optional_photos");
    const skip = uni.$t("zhen.skip");
    const livePusherLayout = reactive({ width: 0, height: 0 });
    var stepItems = ref([
      {
        label: uni.$t("zhen.workflow.face.steps[0].label"),
        prompt: uni.$t("zhen.workflow.face.steps[0].prompt"),
        overlay: "/static/overlays/face_01.png"
      },
      {
        label: uni.$t("zhen.workflow.face.steps[1].label"),
        prompt: uni.$t("zhen.workflow.face.steps[1].prompt"),
        overlay: "/static/overlays/face_02.png"
      },
      {
        label: uni.$t("zhen.workflow.face.steps[2].label"),
        prompt: uni.$t("zhen.workflow.face.steps[2].prompt"),
        overlay: "/static/overlays/face_02.png"
      }
    ]);
    const step = ref(0);
    const canSkip = computed(() => step.value > 0);
    const currentMaskImg = computed(() => {
      return stepItems.value.length > 0 ? currentStepConfig.value.overlay : "";
    });
    const currentStepConfig = computed(() => {
      return stepItems.value[step.value];
    });
    const currentTextTips = computed(() => {
      return stepItems.value.length > 0 ? currentStepConfig.value.prompt : uni.$t("zhen.acupoint_photo_tip");
    });
    onShow(() => {
      step.value = 0;
      isTaking.value = false;
      photoResults.value = [];
      if (livePusherContext) {
        livePusherContext.startPreview({
          success: () => formatAppLog("log", "at pages/zhen/camera-face.nvue:105", "返回后重新开启预览成功"),
          fail: (err) => formatAppLog("error", "at pages/zhen/camera-face.nvue:106", "返回后开启预览失败", err)
        });
      }
      uni.setNavigationBarTitle({ title: uni.$t("face.title") });
    });
    onUnload(() => {
      if (livePusherContext) {
        livePusherContext.stopPreview({
          success: () => formatAppLog("log", "at pages/zhen/camera-face.nvue:114", "预览已停止")
        });
        livePusherContext = null;
      }
    });
    onReady(() => {
      uni.getSystemInfo({
        success: async (res) => {
          livePusherLayout.width = res.windowWidth;
          const rpxToPx = (rpx) => rpx * (res.windowWidth / 750);
          livePusherLayout.height = res.windowHeight - rpxToPx(190);
          nextTick(() => {
            livePusherContext = uni.createLivePusherContext("livePusher", instance);
            setTimeout(() => {
              livePusherContext.startPreview({
                success: () => formatAppLog("log", "at pages/zhen/camera-face.nvue:132", "摄像头预览已开启"),
                fail: (err) => formatAppLog("error", "at pages/zhen/camera-face.nvue:133", "摄像头预览开启失败", err)
              });
            }, 500);
          });
        }
      });
    });
    function goToPostureGuide() {
      uni.navigateTo({
        url: `/pages/zhen/posture-guide?type=3`
      });
    }
    function switchCamera() {
      if (!livePusherContext)
        return;
      livePusherContext.switchCamera({
        success: () => {
          devicePosition.value = devicePosition.value === "back" ? "front" : "back";
          formatAppLog("log", "at pages/zhen/camera-face.nvue:153", "摄像头已切换至:", devicePosition.value);
        }
      });
    }
    function skipOptionalPhotos() {
      if (step.value < stepItems.value.length - 1) {
        step.value++;
        let msg = uni.$t("zhen.please_prepare");
        msg = msg.replace("{label}", currentStepConfig.value.label);
        uni.showToast({
          title: msg,
          icon: "none",
          duration: 1500
        });
      } else {
        if (photoResults.value.length > 0) {
          uni.navigateTo({
            url: `/pages/zhen/preview?paths=${encodeURIComponent(JSON.stringify(photoResults.value))}&cameraSource=face`
          });
        } else {
          uni.showToast({ title: "请至少拍摄第一张照片", icon: "none" });
        }
      }
    }
    const photoResults = ref([]);
    const isTaking = ref(false);
    function takePhoto() {
      if (!livePusherContext || isTaking.value)
        return;
      isTaking.value = true;
      livePusherContext.snapshot({
        quality: "high",
        success: (res) => {
          formatAppLog("log", "at pages/zhen/camera-face.nvue:196", "拍照成功，路径:", res);
          photoResults.value.push({
            label: stepItems.value[step.value].label,
            path: res.message.tempImagePath
          });
          if (step.value < stepItems.value.length - 1) {
            step.value++;
            let msg = uni.$t("zhen.please_prepare");
            msg = msg.replace("{label}", currentStepConfig.value.label);
            uni.showToast({
              title: msg,
              icon: "none",
              duration: 1500
            });
            isTaking.value = false;
          } else {
            uni.navigateTo({
              url: `/pages/zhen/preview?paths=${encodeURIComponent(JSON.stringify(photoResults.value))}&cameraSource=face`
            });
          }
        },
        fail: (err) => {
          formatAppLog("error", "at pages/zhen/camera-face.nvue:224", "拍照失败:", err);
          uni.showToast({ title: "拍照失败", icon: "error" });
          isTaking.value = false;
        }
      });
    }
    function onStateChange(e) {
    }
    let permissionDeniedHandled = false;
    function onLiveError(e) {
      formatAppLog("error", "at pages/zhen/camera-face.nvue:235", "LivePusher 错误:", e.detail);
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
    }, postureText, switchText, devicePosition, skip_optional_photos, skip, livePusherLayout, get stepItems() {
      return stepItems;
    }, set stepItems(v) {
      stepItems = v;
    }, step, canSkip, currentMaskImg, currentStepConfig, currentTextTips, goToPostureGuide, switchCamera, skipOptionalPhotos, photoResults, isTaking, takePhoto, onStateChange, get permissionDeniedHandled() {
      return permissionDeniedHandled;
    }, set permissionDeniedHandled(v) {
      permissionDeniedHandled = v;
    }, onLiveError, ref, reactive, computed, getCurrentInstance, nextTick, get onReady() {
      return onReady;
    }, get onShow() {
      return onShow;
    }, get onUnload() {
      return onUnload;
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
        localMirror: _ctx.localMirror,
        minBitrate: "1000",
        audioQuality: "16KHz",
        mode: "FHD",
        devicePosition: $setup.devicePosition,
        onStatechange: $setup.onStateChange,
        onError: $setup.onLiveError
      }, null, 44, ["localMirror", "devicePosition"])) : createCommentVNode("v-if", true),
      createElementVNode("view", { class: "ui-overlay" }, [
        createElementVNode("u-image", {
          class: "face-mask",
          src: $setup.currentMaskImg,
          style: normalizeStyle({ width: $setup.livePusherLayout.width + "px", height: $setup.livePusherLayout.height + "px" })
        }, null, 12, ["src"]),
        createElementVNode("view", { class: "controls" }, [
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
      ]),
      $setup.canSkip ? (openBlock(), createElementBlock("view", {
        key: 1,
        class: "skip-prompt-box",
        onClick: $setup.skipOptionalPhotos
      }, [
        createElementVNode(
          "u-text",
          { class: "skip-normal" },
          toDisplayString($setup.skip_optional_photos),
          1
          /* TEXT */
        ),
        createElementVNode(
          "u-text",
          { class: "skip-highlight" },
          toDisplayString($setup.skip),
          1
          /* TEXT */
        )
      ])) : createCommentVNode("v-if", true),
      createElementVNode("view", { class: "top-instructions" }, [
        createElementVNode(
          "u-text",
          { class: "instructions-small" },
          toDisplayString($setup.currentTextTips),
          1
          /* TEXT */
        )
      ])
    ])
  ]);
}
const cameraFace = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["styles", [_style_0]], ["__file", "E:/VS2022Work/AI-H5/app/pages/zhen/camera-face.nvue"]]);
export {
  cameraFace as default
};
