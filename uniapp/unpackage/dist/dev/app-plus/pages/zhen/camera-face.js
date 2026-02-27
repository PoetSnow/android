"use weex:vue";

if (typeof Promise !== 'undefined' && !Promise.prototype.finally) {
  Promise.prototype.finally = function(callback) {
    const promise = this.constructor
    return this.then(
      value => promise.resolve(callback()).then(() => value),
      reason => promise.resolve(callback()).then(() => {
        throw reason
      })
    )
  }
};

if (typeof uni !== 'undefined' && uni && uni.requireGlobal) {
  const global = uni.requireGlobal()
  ArrayBuffer = global.ArrayBuffer
  Int8Array = global.Int8Array
  Uint8Array = global.Uint8Array
  Uint8ClampedArray = global.Uint8ClampedArray
  Int16Array = global.Int16Array
  Uint16Array = global.Uint16Array
  Int32Array = global.Int32Array
  Uint32Array = global.Uint32Array
  Float32Array = global.Float32Array
  Float64Array = global.Float64Array
  BigInt64Array = global.BigInt64Array
  BigUint64Array = global.BigUint64Array
};


(() => {
  var __create = Object.create;
  var __defProp = Object.defineProperty;
  var __getOwnPropDesc = Object.getOwnPropertyDescriptor;
  var __getOwnPropNames = Object.getOwnPropertyNames;
  var __getProtoOf = Object.getPrototypeOf;
  var __hasOwnProp = Object.prototype.hasOwnProperty;
  var __commonJS = (cb, mod) => function __require() {
    return mod || (0, cb[__getOwnPropNames(cb)[0]])((mod = { exports: {} }).exports, mod), mod.exports;
  };
  var __copyProps = (to, from, except, desc) => {
    if (from && typeof from === "object" || typeof from === "function") {
      for (let key of __getOwnPropNames(from))
        if (!__hasOwnProp.call(to, key) && key !== except)
          __defProp(to, key, { get: () => from[key], enumerable: !(desc = __getOwnPropDesc(from, key)) || desc.enumerable });
    }
    return to;
  };
  var __toESM = (mod, isNodeMode, target) => (target = mod != null ? __create(__getProtoOf(mod)) : {}, __copyProps(
    // If the importer is in node compatibility mode or this is not an ESM
    // file that has been converted to a CommonJS file using a Babel-
    // compatible transform (i.e. "__esModule" has not been set), then set
    // "default" to the CommonJS "module.exports" for node compatibility.
    isNodeMode || !mod || !mod.__esModule ? __defProp(target, "default", { value: mod, enumerable: true }) : target,
    mod
  ));
  var __async = (__this, __arguments, generator) => {
    return new Promise((resolve, reject) => {
      var fulfilled = (value) => {
        try {
          step(generator.next(value));
        } catch (e) {
          reject(e);
        }
      };
      var rejected = (value) => {
        try {
          step(generator.throw(value));
        } catch (e) {
          reject(e);
        }
      };
      var step = (x) => x.done ? resolve(x.value) : Promise.resolve(x.value).then(fulfilled, rejected);
      step((generator = generator.apply(__this, __arguments)).next());
    });
  };

  // vue-ns:vue
  var require_vue = __commonJS({
    "vue-ns:vue"(exports, module) {
      module.exports = Vue;
    }
  });

  // E:/VS2022Work/AI-H5/app/unpackage/dist/dev/.nvue/_plugin-vue_export-helper.js
  var import_vue = __toESM(require_vue());
  var ON_SHOW = "onShow";
  var ON_READY = "onReady";
  var ON_UNLOAD = "onUnload";
  function formatAppLog(type, filename, ...args) {
    if (uni.__log__) {
      uni.__log__(type, filename, ...args);
    } else {
      console[type].apply(console, [...args, filename]);
    }
  }
  var createLifeCycleHook = (lifecycle, flag = 0) => (hook, target = (0, import_vue.getCurrentInstance)()) => {
    !import_vue.isInSSRComponentSetup && (0, import_vue.injectHook)(lifecycle, hook, target);
  };
  var onShow = /* @__PURE__ */ createLifeCycleHook(
    ON_SHOW,
    1 | 2
    /* HookFlags.PAGE */
  );
  var onReady = /* @__PURE__ */ createLifeCycleHook(
    ON_READY,
    2
    /* HookFlags.PAGE */
  );
  var onUnload = /* @__PURE__ */ createLifeCycleHook(
    ON_UNLOAD,
    2
    /* HookFlags.PAGE */
  );
  var _imports_1 = "/static/icons/phone.png";
  var _export_sfc = (sfc, props) => {
    const target = sfc.__vccOpts || sfc;
    for (const [key, val] of props) {
      target[key] = val;
    }
    return target;
  };

  // E:/VS2022Work/AI-H5/app/unpackage/dist/dev/.nvue/pages/zhen/camera-face.js
  var import_vue2 = __toESM(require_vue());

  // E:/VS2022Work/AI-H5/app/unpackage/dist/dev/.nvue/posture.js
  var _imports_0 = "/static/icons/posture.png";

  // E:/VS2022Work/AI-H5/app/unpackage/dist/dev/.nvue/pages/zhen/camera-face.js
  var _style_0 = { "container": { "": { "flex": 1, "backgroundColor": "#000000" } }, "live-pusher": { "": { "position": "absolute", "top": 0, "left": 0 } }, "ui-overlay": { "": { "position": "absolute", "top": 0, "left": 0, "right": 0, "bottom": 0, "justifyContent": "space-between", "alignItems": "center", "zIndex": 20 } }, "face-mask": { "": { "position": "absolute", "top": 0, "left": 0, "width": 100, "pointerEvents": "none", "zIndex": 1 } }, "top-instructions": { "": { "marginTop": "40rpx", "alignItems": "center", "position": "absolute", "left": 0, "width": "750rpx", "color": "#ffffff", "zIndex": 20 } }, "instructions-small": { "": { "color": "#ffffff", "fontSize": "26rpx", "lineHeight": "40rpx" } }, "instructions-large": { "": { "color": "#ffffff", "fontSize": "36rpx", "fontWeight": "bold", "marginTop": "20rpx" } }, "controls": { "": { "position": "absolute", "bottom": 0, "left": 0, "right": 0, "height": "190rpx", "justifyContent": "flex-start", "backgroundColor": "#ffffff" } }, "switch-text": { ".active": { "backgroundColor": "#0d6eff", "color": "#ffffff" } }, "control-buttons-row": { "": { "flexDirection": "row", "justifyContent": "space-around", "alignItems": "center", "marginTop": "10rpx", "flex": 1 } }, "control-button": { "": { "width": "150rpx", "alignItems": "center" } }, "control-icon": { "": { "width": "60rpx", "height": "60rpx", "marginBottom": "12rpx" } }, "control-text": { "": { "color": "#333333", "fontSize": "24rpx", "textAlign": "center" } }, "shutter-button-wrapper": { "": { "width": "150rpx", "height": "150rpx", "backgroundColor": "#cccccc", "borderRadius": "75rpx", "justifyContent": "center", "alignItems": "center" } }, "shutter-button-inner": { "": { "width": "130rpx", "height": "130rpx", "backgroundColor": "#1296db", "borderRadius": "65rpx" } }, "skip-prompt-box": { "": { "position": "absolute", "bottom": "350rpx", "display": "flex", "alignItems": "center", "width": "750rpx", "paddingTop": 8, "paddingRight": 46, "paddingBottom": 8, "paddingLeft": 46, "borderRadius": 20, "zIndex": 60, "flexDirection": "row", "justifyContent": "center", "cursor": "pointer" } }, "skip-normal": { "": { "fontSize": "26rpx", "color": "#ffffff" } }, "skip-highlight": { "": { "fontSize": "26rpx", "color": "#ffd966" } } };
  var _sfc_main = {
    __name: "camera-face",
    setup(__props, { expose: __expose }) {
      var _a;
      __expose();
      const instance = (_a = (0, import_vue2.getCurrentInstance)()) == null ? void 0 : _a.proxy;
      let livePusherContext = null;
      const postureText = uni.$t("zhen.posture");
      const switchText = uni.$t("zhen.switch");
      const devicePosition = (0, import_vue2.ref)("front");
      const skip_optional_photos = uni.$t("zhen.skip_optional_photos");
      const skip = uni.$t("zhen.skip");
      const livePusherLayout = (0, import_vue2.reactive)({ width: 0, height: 0 });
      var stepItems = (0, import_vue2.ref)([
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
      const step = (0, import_vue2.ref)(0);
      const canSkip = (0, import_vue2.computed)(() => step.value > 0);
      const currentMaskImg = (0, import_vue2.computed)(() => {
        return stepItems.value.length > 0 ? currentStepConfig.value.overlay : "";
      });
      const currentStepConfig = (0, import_vue2.computed)(() => {
        return stepItems.value[step.value];
      });
      const currentTextTips = (0, import_vue2.computed)(() => {
        return stepItems.value.length > 0 ? currentStepConfig.value.prompt : uni.$t("zhen.acupoint_photo_tip");
      });
      onShow(() => {
        step.value = 0;
        isTaking.value = false;
        photoResults.value = [];
        if (livePusherContext) {
          livePusherContext.startPreview({
            success: () => formatAppLog("log", "at pages/zhen/camera-face.nvue:105", "\u8FD4\u56DE\u540E\u91CD\u65B0\u5F00\u542F\u9884\u89C8\u6210\u529F"),
            fail: (err) => formatAppLog("error", "at pages/zhen/camera-face.nvue:106", "\u8FD4\u56DE\u540E\u5F00\u542F\u9884\u89C8\u5931\u8D25", err)
          });
        }
        uni.setNavigationBarTitle({ title: uni.$t("face.title") });
      });
      onUnload(() => {
        if (livePusherContext) {
          livePusherContext.stopPreview({
            success: () => formatAppLog("log", "at pages/zhen/camera-face.nvue:114", "\u9884\u89C8\u5DF2\u505C\u6B62")
          });
          livePusherContext = null;
        }
      });
      onReady(() => {
        uni.getSystemInfo({
          success: (res) => __async(this, null, function* () {
            livePusherLayout.width = res.windowWidth;
            const rpxToPx = (rpx) => rpx * (res.windowWidth / 750);
            livePusherLayout.height = res.windowHeight - rpxToPx(190);
            (0, import_vue2.nextTick)(() => {
              livePusherContext = uni.createLivePusherContext("livePusher", instance);
              setTimeout(() => {
                livePusherContext.startPreview({
                  success: () => formatAppLog("log", "at pages/zhen/camera-face.nvue:132", "\u6444\u50CF\u5934\u9884\u89C8\u5DF2\u5F00\u542F"),
                  fail: (err) => formatAppLog("error", "at pages/zhen/camera-face.nvue:133", "\u6444\u50CF\u5934\u9884\u89C8\u5F00\u542F\u5931\u8D25", err)
                });
              }, 500);
            });
          })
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
            formatAppLog("log", "at pages/zhen/camera-face.nvue:153", "\u6444\u50CF\u5934\u5DF2\u5207\u6362\u81F3:", devicePosition.value);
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
            uni.showToast({ title: "\u8BF7\u81F3\u5C11\u62CD\u6444\u7B2C\u4E00\u5F20\u7167\u7247", icon: "none" });
          }
        }
      }
      const photoResults = (0, import_vue2.ref)([]);
      const isTaking = (0, import_vue2.ref)(false);
      function takePhoto() {
        if (!livePusherContext || isTaking.value)
          return;
        isTaking.value = true;
        livePusherContext.snapshot({
          quality: "high",
          success: (res) => {
            formatAppLog("log", "at pages/zhen/camera-face.nvue:196", "\u62CD\u7167\u6210\u529F\uFF0C\u8DEF\u5F84:", res);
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
            formatAppLog("error", "at pages/zhen/camera-face.nvue:224", "\u62CD\u7167\u5931\u8D25:", err);
            uni.showToast({ title: "\u62CD\u7167\u5931\u8D25", icon: "error" });
            isTaking.value = false;
          }
        });
      }
      function onStateChange(e) {
      }
      let permissionDeniedHandled = false;
      function onLiveError(e) {
        formatAppLog("error", "at pages/zhen/camera-face.nvue:235", "LivePusher \u9519\u8BEF:", e.detail);
        const { errMsg, errCode } = e.detail;
        if (permissionDeniedHandled)
          return;
        if ([10001, 10002, 10003].includes(errCode)) {
          permissionDeniedHandled = true;
          uni.showModal({
            title: "\u6743\u9650\u672A\u6388\u6743",
            content: "\u60A8\u5DF2\u7981\u6B62\u76F8\u673A\u6216\u9EA6\u514B\u98CE\u6743\u9650\uFF0C\u5C06\u8FD4\u56DE\u4E0A\u4E00\u9875\u3002",
            showCancel: false,
            success: () => {
              uni.navigateBack();
            }
          });
          return;
        }
        uni.showModal({
          title: "\u76F8\u673A\u9519\u8BEF",
          content: errMsg || "\u672A\u77E5\u9519\u8BEF\uFF0C\u8BF7\u91CD\u8BD5",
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
      }, onLiveError, ref: import_vue2.ref, reactive: import_vue2.reactive, computed: import_vue2.computed, getCurrentInstance: import_vue2.getCurrentInstance, nextTick: import_vue2.nextTick, get onReady() {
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
    return (0, import_vue2.openBlock)(), (0, import_vue2.createElementBlock)("scroll-view", {
      scrollY: true,
      showScrollbar: true,
      enableBackToTop: true,
      bubble: "true",
      style: { flexDirection: "column" }
    }, [
      (0, import_vue2.createElementVNode)("view", { class: "container" }, [
        $setup.livePusherLayout.width && $setup.livePusherLayout.height ? ((0, import_vue2.openBlock)(), (0, import_vue2.createElementBlock)("live-pusher", {
          key: 0,
          id: "livePusher",
          class: "live-pusher",
          style: (0, import_vue2.normalizeStyle)({ width: $setup.livePusherLayout.width + "px", height: $setup.livePusherLayout.height + "px" }),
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
        }, null, 44, ["localMirror", "devicePosition"])) : (0, import_vue2.createCommentVNode)("v-if", true),
        (0, import_vue2.createElementVNode)("view", { class: "ui-overlay" }, [
          (0, import_vue2.createElementVNode)("u-image", {
            class: "face-mask",
            src: $setup.currentMaskImg,
            style: (0, import_vue2.normalizeStyle)({ width: $setup.livePusherLayout.width + "px", height: $setup.livePusherLayout.height + "px" })
          }, null, 12, ["src"]),
          (0, import_vue2.createElementVNode)("view", { class: "controls" }, [
            (0, import_vue2.createCommentVNode)(" \u62CD\u7167\u4E0E\u5207\u6362\u6444\u50CF\u5934 "),
            (0, import_vue2.createElementVNode)("view", { class: "control-buttons-row" }, [
              (0, import_vue2.createElementVNode)("view", {
                class: "control-button",
                onClick: $setup.goToPostureGuide
              }, [
                (0, import_vue2.createElementVNode)("u-image", {
                  class: "control-icon",
                  src: _imports_0
                }),
                (0, import_vue2.createElementVNode)("u-text", { class: "control-text" }, "\u6B63\u786E\u59FF\u52BF")
              ]),
              (0, import_vue2.createElementVNode)("view", {
                class: "shutter-button-wrapper",
                onClick: $setup.takePhoto
              }, [
                (0, import_vue2.createElementVNode)("view", { class: "shutter-button-inner" })
              ]),
              (0, import_vue2.createElementVNode)("view", {
                class: "control-button",
                onClick: $setup.switchCamera
              }, [
                (0, import_vue2.createElementVNode)("u-image", {
                  class: "control-icon",
                  src: _imports_1
                }),
                (0, import_vue2.createElementVNode)(
                  "u-text",
                  { class: "control-text" },
                  (0, import_vue2.toDisplayString)($setup.switchText),
                  1
                  /* TEXT */
                )
              ])
            ])
          ])
        ]),
        $setup.canSkip ? ((0, import_vue2.openBlock)(), (0, import_vue2.createElementBlock)("view", {
          key: 1,
          class: "skip-prompt-box",
          onClick: $setup.skipOptionalPhotos
        }, [
          (0, import_vue2.createElementVNode)(
            "u-text",
            { class: "skip-normal" },
            (0, import_vue2.toDisplayString)($setup.skip_optional_photos),
            1
            /* TEXT */
          ),
          (0, import_vue2.createElementVNode)(
            "u-text",
            { class: "skip-highlight" },
            (0, import_vue2.toDisplayString)($setup.skip),
            1
            /* TEXT */
          )
        ])) : (0, import_vue2.createCommentVNode)("v-if", true),
        (0, import_vue2.createElementVNode)("view", { class: "top-instructions" }, [
          (0, import_vue2.createElementVNode)(
            "u-text",
            { class: "instructions-small" },
            (0, import_vue2.toDisplayString)($setup.currentTextTips),
            1
            /* TEXT */
          )
        ])
      ])
    ]);
  }
  var cameraFace = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["styles", [_style_0]], ["__file", "E:/VS2022Work/AI-H5/app/pages/zhen/camera-face.nvue"]]);

  // <stdin>
  var webview = plus.webview.currentWebview();
  if (webview) {
    const __pageId = parseInt(webview.id);
    const __pagePath = "pages/zhen/camera-face";
    let __pageQuery = {};
    try {
      __pageQuery = JSON.parse(webview.__query__);
    } catch (e) {
    }
    cameraFace.mpType = "page";
    const app = Vue.createPageApp(cameraFace, { $store: getApp({ allowDefault: true }).$store, __pageId, __pagePath, __pageQuery });
    app.provide("__globalStyles", Vue.useCssStyles([...__uniConfig.styles, ...cameraFace.styles || []]));
    app.mount("#root");
  }
})();
