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
  var __getOwnPropSymbols = Object.getOwnPropertySymbols;
  var __getProtoOf = Object.getPrototypeOf;
  var __hasOwnProp = Object.prototype.hasOwnProperty;
  var __propIsEnum = Object.prototype.propertyIsEnumerable;
  var __defNormalProp = (obj, key, value) => key in obj ? __defProp(obj, key, { enumerable: true, configurable: true, writable: true, value }) : obj[key] = value;
  var __spreadValues = (a, b) => {
    for (var prop in b || (b = {}))
      if (__hasOwnProp.call(b, prop))
        __defNormalProp(a, prop, b[prop]);
    if (__getOwnPropSymbols)
      for (var prop of __getOwnPropSymbols(b)) {
        if (__propIsEnum.call(b, prop))
          __defNormalProp(a, prop, b[prop]);
      }
    return a;
  };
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

  // E:/VS2022Work/AI-H5/app/unpackage/dist/dev/.nvue/pages/zhen/camera-acupoint.js
  var import_vue2 = __toESM(require_vue());

  // E:/VS2022Work/AI-H5/app/unpackage/dist/dev/.nvue/posture.js
  var _imports_0 = "/static/icons/posture.png";

  // E:/VS2022Work/AI-H5/app/unpackage/dist/dev/.nvue/pages/zhen/camera-acupoint.js
  var DEFAULT_BASE_URL = "https://tcmai.one";
  function getToken() {
    const userString = uni.getStorageSync("user");
    if (userString) {
      try {
        const userObject = JSON.parse(userString);
        return userObject && userObject.token ? userObject.token : "";
      } catch (e) {
        formatAppLog("error", "at utils/request.js:20", '\u89E3\u6790 storage \u4E2D\u7684 "user" \u5931\u8D25:', e);
        return "";
      }
    }
    return "";
  }
  function getLanguage() {
    const lang = uni.getStorageSync("userLanguage");
    return lang || "en";
  }
  var loadingTextMap = {
    zh: "\u52A0\u8F7D\u4E2D...",
    en: "Loading..."
  };
  var loadingCount = 0;
  function showLoading(title) {
    if (!title) {
      const lang = getLanguage();
      title = loadingTextMap[lang] || "\u52A0\u8F7D\u4E2D...";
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
      uni.showToast({ title: res.message || "\u8BF7\u6C42\u5931\u8D25", icon: "none" });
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
    const realHeader = __spreadValues({
      "Content-Type": "application/json",
      "Accept-Language": userLanguage
    }, header);
    if (token) {
      realHeader["Authorization"] = token;
    }
    formatAppLog("log", "at utils/request.js:90", "\u63A5\u53E3\u53C2\u6570", data);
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
          formatAppLog("log", "at utils/request.js:101", "\u63A5\u53E3\u8FD4\u56DE", res);
          if (res.statusCode === 200) {
            if (res.data && (res.data.code === 0 || res.data.success)) {
              resolve(res.data);
            } else {
              handleError(res.data, customError);
              reject(res.data);
            }
          } else if (res.statusCode === 401) {
            uni.$emit("logout");
            uni.showToast({ title: "\u8BF7\u91CD\u65B0\u767B\u5F55", icon: "none" });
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
            uni.showToast({ title: "\u7F51\u7EDC\u9519\u8BEF", icon: "none" });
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
  var _style_0 = { "container": { "": { "flex": 1, "backgroundColor": "#000000" } }, "live-pusher": { "": { "position": "absolute", "top": 0, "left": 0 } }, "ui-overlay": { "": { "position": "absolute", "top": 0, "left": 0, "right": 0, "bottom": 0, "justifyContent": "space-between", "alignItems": "center" } }, "face-mask-wrapper": { "": { "position": "absolute", "top": 0, "left": 0, "overflow": "hidden" } }, "face-mask": { "": { "pointerEvents": "none", "zIndex": 1 } }, "top-instructions": { "": { "marginTop": "40rpx", "alignItems": "center" } }, "instructions-small": { "": { "color": "#ffffff", "fontSize": "26rpx", "lineHeight": "40rpx" } }, "instructions-large": { "": { "color": "#ffffff", "fontSize": "36rpx", "fontWeight": "bold", "marginTop": "20rpx" } }, "controls": { "": { "position": "absolute", "bottom": 0, "left": 0, "right": 0, "height": "250rpx", "justifyContent": "flex-start", "backgroundColor": "#ffffff" } }, "switch-bar": { "": { "width": "750rpx", "height": "80rpx", "backgroundColor": "#ffffff", "flexDirection": "row" } }, "switch-item": { "": { "flexShrink": 0, "paddingTop": "10rpx", "paddingRight": "5rpx", "paddingBottom": "10rpx", "paddingLeft": "5rpx", "justifyContent": "center", "alignItems": "center" } }, "switch-text": { "": { "fontSize": "26rpx", "color": "#333333", "backgroundColor": "rgba(0,0,0,0.05)", "borderRadius": "30rpx", "paddingTop": "6rpx", "paddingRight": "16rpx", "paddingBottom": "6rpx", "paddingLeft": "16rpx" }, ".active": { "backgroundColor": "#0d6eff", "color": "#ffffff" } }, "control-buttons-row": { "": { "flexDirection": "row", "justifyContent": "space-around", "alignItems": "center", "marginTop": "10rpx", "flex": 1 } }, "control-button": { "": { "width": "150rpx", "alignItems": "center" } }, "control-icon": { "": { "width": "60rpx", "height": "60rpx", "marginBottom": "12rpx" } }, "control-text": { "": { "color": "#333333", "fontSize": "24rpx", "textAlign": "center" } }, "shutter-button-wrapper": { "": { "width": "150rpx", "height": "150rpx", "backgroundColor": "#cccccc", "borderRadius": "75rpx", "justifyContent": "center", "alignItems": "center" } }, "shutter-button-inner": { "": { "width": "130rpx", "height": "130rpx", "backgroundColor": "#1296db", "borderRadius": "65rpx" } } };
  var _sfc_main = {
    __name: "camera-acupoint",
    setup(__props, { expose: __expose }) {
      var _a;
      __expose();
      const instance = (_a = (0, import_vue2.getCurrentInstance)()) == null ? void 0 : _a.proxy;
      let livePusherContext = null;
      const postureText = uni.$t("zhen.posture");
      const switchText = uni.$t("zhen.switch");
      const devicePosition = (0, import_vue2.ref)("front");
      const livePusherLayout = (0, import_vue2.reactive)({ width: 0, height: 0 });
      const localMirror = (0, import_vue2.ref)("auto");
      var switchItems = (0, import_vue2.ref)([]);
      const selectedIndex = (0, import_vue2.ref)(0);
      const currentMaskImg = (0, import_vue2.computed)(() => {
        return switchItems.value.length > 0 ? switchItems.value[selectedIndex.value].img_url : "";
      });
      const maskImageSize = (0, import_vue2.reactive)({ width: 0, height: 0 });
      const currentTextTips = (0, import_vue2.computed)(() => {
        return switchItems.value.length > 0 ? switchItems.value[selectedIndex.value].remark || uni.$t("zhen.acupoint_photo_tip") : uni.$t("zhen.acupoint_photo_tip");
      });
      onUnload(() => {
        if (livePusherContext) {
          livePusherContext.stopPreview({
            success: () => formatAppLog("log", "at pages/zhen/camera-acupoint.nvue:103", "\u9884\u89C8\u5DF2\u505C\u6B62")
          });
          livePusherContext = null;
        }
      });
      onShow(() => {
        isTaking.value = false;
        if (livePusherContext) {
          livePusherContext.startPreview({
            success: () => formatAppLog("log", "at pages/zhen/camera-acupoint.nvue:113", "\u8FD4\u56DE\u540E\u91CD\u65B0\u5F00\u542F\u9884\u89C8\u6210\u529F"),
            fail: (err) => formatAppLog("error", "at pages/zhen/camera-acupoint.nvue:114", "\u8FD4\u56DE\u540E\u5F00\u542F\u9884\u89C8\u5931\u8D25", err)
          });
        }
        uni.setNavigationBarTitle({ title: uni.$t("acupoint.title") });
      });
      onReady(() => {
        uni.getSystemInfo({
          success: (res) => __async(this, null, function* () {
            const ress = yield getpartlist();
            switchItems.value = ress.result;
            livePusherLayout.width = res.windowWidth;
            const rpxToPx = (rpx) => rpx * (res.windowWidth / 750);
            livePusherLayout.height = res.windowHeight - rpxToPx(250);
            (0, import_vue2.nextTick)(() => {
              livePusherContext = uni.createLivePusherContext("livePusher", instance);
              setTimeout(() => {
                livePusherContext.startPreview({
                  success: () => formatAppLog("log", "at pages/zhen/camera-acupoint.nvue:136", "\u6444\u50CF\u5934\u9884\u89C8\u5DF2\u5F00\u542F"),
                  fail: (err) => formatAppLog("error", "at pages/zhen/camera-acupoint.nvue:137", "\u6444\u50CF\u5934\u9884\u89C8\u5F00\u542F\u5931\u8D25", err)
                });
              }, 500);
              calculateMaskImageSize();
            });
          })
        });
      });
      function calculateMaskImageSize() {
        return __async(this, null, function* () {
          if (!currentMaskImg.value || !livePusherLayout.width || !livePusherLayout.height) {
            return;
          }
          try {
            const imgInfo = yield new Promise((resolve, reject) => {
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
            formatAppLog("error", "at pages/zhen/camera-acupoint.nvue:186", "\u83B7\u53D6\u56FE\u7247\u4FE1\u606F\u5931\u8D25:", error);
            maskImageSize.width = livePusherLayout.width;
            maskImageSize.height = livePusherLayout.height;
          }
        });
      }
      function selectItem(index) {
        selectedIndex.value = index;
        (0, import_vue2.nextTick)(() => {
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
            formatAppLog("log", "at pages/zhen/camera-acupoint.nvue:214", "\u6444\u50CF\u5934\u5DF2\u5207\u6362\u81F3:", devicePosition.value);
          }
        });
      }
      (0, import_vue2.watch)(
        () => currentMaskImg.value,
        () => {
          if (livePusherLayout.width && livePusherLayout.height) {
            calculateMaskImageSize();
          }
        }
      );
      (0, import_vue2.watch)(
        () => [livePusherLayout.width, livePusherLayout.height],
        () => {
          if (currentMaskImg.value && livePusherLayout.width && livePusherLayout.height) {
            calculateMaskImageSize();
          }
        }
      );
      const isTaking = (0, import_vue2.ref)(false);
      function takePhoto() {
        if (!livePusherContext || isTaking.value)
          return;
        isTaking.value = true;
        livePusherContext.snapshot({
          quality: "high",
          success: (res) => {
            formatAppLog("log", "at pages/zhen/camera-acupoint.nvue:245", "\u62CD\u7167\u6210\u529F\uFF0C\u8DEF\u5F84:", res);
            var acupoint_id = switchItems.value[selectedIndex.value].id;
            uni.navigateTo({
              url: `/pages/zhen/preview?path=${encodeURIComponent(
                res.message.tempImagePath
              )}&cameraSource=acupoint&acupoint_id=${acupoint_id}`
            });
          },
          fail: (err) => {
            formatAppLog("error", "at pages/zhen/camera-acupoint.nvue:254", "\u62CD\u7167\u5931\u8D25:", err);
            uni.showToast({ title: "\u62CD\u7167\u5931\u8D25", icon: "error" });
            isTaking.value = false;
          }
        });
      }
      function onStateChange(e) {
      }
      let permissionDeniedHandled = false;
      function onLiveError(e) {
        formatAppLog("error", "at pages/zhen/camera-acupoint.nvue:267", "LivePusher \u9519\u8BEF:", e.detail);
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
      }, postureText, switchText, devicePosition, livePusherLayout, localMirror, get switchItems() {
        return switchItems;
      }, set switchItems(v) {
        switchItems = v;
      }, selectedIndex, currentMaskImg, maskImageSize, currentTextTips, calculateMaskImageSize, selectItem, goToPostureGuide, switchCamera, isTaking, takePhoto, onStateChange, get permissionDeniedHandled() {
        return permissionDeniedHandled;
      }, set permissionDeniedHandled(v) {
        permissionDeniedHandled = v;
      }, onLiveError, ref: import_vue2.ref, reactive: import_vue2.reactive, computed: import_vue2.computed, getCurrentInstance: import_vue2.getCurrentInstance, nextTick: import_vue2.nextTick, watch: import_vue2.watch, get onReady() {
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
    return (0, import_vue2.openBlock)(), (0, import_vue2.createElementBlock)("scroll-view", {
      scrollY: true,
      showScrollbar: true,
      enableBackToTop: true,
      bubble: "true",
      style: { flexDirection: "column" }
    }, [
      (0, import_vue2.createElementVNode)("view", { class: "container" }, [
        (0, import_vue2.createCommentVNode)(" Camera Feed (live-pusher) "),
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
          localMirror: $setup.localMirror,
          minBitrate: "1000",
          audioQuality: "16KHz",
          mode: "FHD",
          devicePosition: $setup.devicePosition,
          onStatechange: $setup.onStateChange,
          onError: $setup.onLiveError
        }, null, 44, ["localMirror", "devicePosition"])) : (0, import_vue2.createCommentVNode)("v-if", true),
        (0, import_vue2.createCommentVNode)(" UI Overlay Layer "),
        (0, import_vue2.createElementVNode)("view", { class: "ui-overlay" }, [
          (0, import_vue2.createCommentVNode)(" Top Instruction Text "),
          (0, import_vue2.createElementVNode)("view", { class: "top-instructions" }, [
            (0, import_vue2.createElementVNode)(
              "u-text",
              { class: "instructions-small" },
              (0, import_vue2.toDisplayString)($setup.currentTextTips),
              1
              /* TEXT */
            )
          ]),
          (0, import_vue2.createCommentVNode)(" Face Shape Mask "),
          (0, import_vue2.createElementVNode)(
            "view",
            {
              class: "face-mask-wrapper",
              style: (0, import_vue2.normalizeStyle)({ width: $setup.livePusherLayout.width + "px", height: $setup.livePusherLayout.height + "px" })
            },
            [
              $setup.maskImageSize.width > 0 && $setup.maskImageSize.height > 0 ? ((0, import_vue2.openBlock)(), (0, import_vue2.createElementBlock)("u-image", {
                key: 0,
                class: "face-mask",
                src: $setup.currentMaskImg,
                style: (0, import_vue2.normalizeStyle)({ width: $setup.maskImageSize.width + "px", height: $setup.maskImageSize.height + "px" })
              }, null, 12, ["src"])) : (0, import_vue2.createCommentVNode)("v-if", true)
            ],
            4
            /* STYLE */
          ),
          (0, import_vue2.createCommentVNode)(" Bottom Controls "),
          (0, import_vue2.createElementVNode)("view", { class: "controls" }, [
            (0, import_vue2.createCommentVNode)(" \u6A2A\u5411\u5207\u6362\u680F "),
            (0, import_vue2.createElementVNode)("scroller", {
              class: "switch-bar",
              scrollDirection: "horizontal",
              showScrollbar: "false"
            }, [
              ((0, import_vue2.openBlock)(true), (0, import_vue2.createElementBlock)(
                import_vue2.Fragment,
                null,
                (0, import_vue2.renderList)($setup.switchItems, (item, index) => {
                  return (0, import_vue2.openBlock)(), (0, import_vue2.createElementBlock)("view", {
                    key: index,
                    class: (0, import_vue2.normalizeClass)(["switch-item", { active: $setup.selectedIndex === index }]),
                    onClick: ($event) => $setup.selectItem(index)
                  }, [
                    (0, import_vue2.createElementVNode)(
                      "u-text",
                      {
                        class: (0, import_vue2.normalizeClass)(["switch-text", { active: $setup.selectedIndex === index }])
                      },
                      (0, import_vue2.toDisplayString)(item.body_name),
                      3
                      /* TEXT, CLASS */
                    )
                  ], 10, ["onClick"]);
                }),
                128
                /* KEYED_FRAGMENT */
              ))
            ]),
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
        ])
      ])
    ]);
  }
  var cameraAcupoint = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["styles", [_style_0]], ["__file", "E:/VS2022Work/AI-H5/app/pages/zhen/camera-acupoint.nvue"]]);

  // <stdin>
  var webview = plus.webview.currentWebview();
  if (webview) {
    const __pageId = parseInt(webview.id);
    const __pagePath = "pages/zhen/camera-acupoint";
    let __pageQuery = {};
    try {
      __pageQuery = JSON.parse(webview.__query__);
    } catch (e) {
    }
    cameraAcupoint.mpType = "page";
    const app = Vue.createPageApp(cameraAcupoint, { $store: getApp({ allowDefault: true }).$store, __pageId, __pagePath, __pageQuery });
    app.provide("__globalStyles", Vue.useCssStyles([...__uniConfig.styles, ...cameraAcupoint.styles || []]));
    app.mount("#root");
  }
})();
