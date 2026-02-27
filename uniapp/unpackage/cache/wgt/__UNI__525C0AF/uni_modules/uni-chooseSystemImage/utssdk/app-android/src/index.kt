@file:Suppress("UNCHECKED_CAST", "USELESS_CAST", "INAPPLICABLE_JVM_NAME", "UNUSED_ANONYMOUS_PARAMETER", "NAME_SHADOWING", "UNNECESSARY_NOT_NULL_ASSERTION")
package uts.sdk.modules.uniChooseSystemImage
import android.content.Intent
import android.os.Build
import android.os.Parcelable
import io.dcloud.uniapp.*
import io.dcloud.uniapp.extapi.*
import io.dcloud.uts.*
import io.dcloud.uts.Map
import io.dcloud.uts.Set
import io.dcloud.uts.UTSAndroid
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import uts.sdk.modules.uniChooseSystemImage.Media
open class ChooseSystemImageSuccessResult (
    @JsonNotNull
    open var filePaths: UTSArray<String>,
) : UTSObject()
typealias ImageErrorCode = Number
interface ChooseSystemImageError : IUniError {
    override var errCode: ImageErrorCode
}
typealias ChooseSystemImageSuccessCallback = (result: ChooseSystemImageSuccessResult) -> Unit
typealias ChooseSystemImageFailResult = ChooseSystemImageError
typealias ChooseSystemImageFailCallback = (result: ChooseSystemImageFailResult) -> Unit
typealias ChooseSystemImageCompleteCallback = (callback: Any) -> Unit
open class ChooseSystemImageOptions (
    @JsonNotNull
    open var count: Number,
    open var success: ChooseSystemImageSuccessCallback? = null,
    open var fail: ChooseSystemImageFailCallback? = null,
    open var complete: ChooseSystemImageCompleteCallback? = null,
) : UTSObject()
typealias ChooseSystemImage = (options: ChooseSystemImageOptions) -> Unit
open class ChooseSystemMediaSuccessResult (
    @JsonNotNull
    open var filePaths: UTSArray<String>,
) : UTSObject()
typealias ChooseSystemMediaSuccessCallback = (result: ChooseSystemMediaSuccessResult) -> Unit
typealias ChooseSystemMediaFailResult = ChooseSystemImageError
typealias ChooseSystemMediaFailCallback = (result: ChooseSystemMediaFailResult) -> Unit
typealias ChooseSystemMediaCompleteCallback = (callback: Any) -> Unit
open class ChooseSystemMediaOptions (
    @JsonNotNull
    open var count: Number,
    open var mediaType: UTSArray<String>? = null,
    open var pageOrientation: String? = null,
    open var success: ChooseSystemMediaSuccessCallback? = null,
    open var fail: ChooseSystemMediaFailCallback? = null,
    open var complete: ChooseSystemMediaCompleteCallback? = null,
) : UTSObject()
typealias ChooseSystemMedia = (options: ChooseSystemMediaOptions) -> Unit
val ImageUniErrors: Map<Number, String> = Map(_uA(
    _uA(
        2101001,
        "user cancel"
    ),
    _uA(
        2101002,
        "fail parameter error"
    ),
    _uA(
        2101005,
        "No Permission"
    ),
    _uA(
        2101010,
        "unexpect error:"
    )
))
open class ImageErrorImpl : UniError, ChooseSystemImageError {
    override var errCode: ImageErrorCode
    constructor(errCode: ImageErrorCode, uniErrorSubject: String) : super() {
        this.errSubject = uniErrorSubject
        this.errCode = errCode
        this.errMsg = ImageUniErrors.get(errCode) ?: ""
    }
}
var resultCallback: ((requestCode: Int, resultCode: Int, data: Intent?) -> Unit)? = null
val chooseSystemImage: ChooseSystemImage = fun(option: ChooseSystemImageOptions) {
    if (option.count <= 0) {
        var error = ImageErrorImpl(2101002, "uni-chooseSystemImage")
        option.fail?.invoke(error)
        option.complete?.invoke(error)
        return
    }
    if (Build.VERSION.SDK_INT > 32 || UTSAndroid.getUniActivity()!!.applicationInfo.targetSdkVersion >= 33) {
        __chooseSystemImage(option)
    } else {
        UTSAndroid.requestSystemPermission(UTSAndroid.getUniActivity()!!, _uA(
            android.Manifest.permission.READ_EXTERNAL_STORAGE
        ), fun(a: Boolean, b: UTSArray<String>){
            __chooseSystemImage(option)
        }
        , fun(a: Boolean, b: UTSArray<String>){
            var error = ImageErrorImpl(2101005, "uni-chooseSystemImage")
            option.fail?.invoke(error)
            option.complete?.invoke(error)
        }
        )
    }
}
val chooseSystemMedia: ChooseSystemMedia = fun(option: ChooseSystemMediaOptions) {
    if (option.count <= 0) {
        var error = ImageErrorImpl(2101002, "uni-chooseSystemMedia")
        option.fail?.invoke(error)
        option.complete?.invoke(error)
        return
    }
    if (option.count > 100) {
        option.count = 100
    }
    if (Build.VERSION.SDK_INT > 32 || UTSAndroid.getUniActivity()!!.applicationInfo.targetSdkVersion >= 33) {
        __chooseSystemMedia(option)
    } else {
        UTSAndroid.requestSystemPermission(UTSAndroid.getUniActivity()!!, _uA(
            android.Manifest.permission.READ_EXTERNAL_STORAGE
        ), fun(a: Boolean, b: UTSArray<String>){
            __chooseSystemMedia(option)
        }
        , fun(a: Boolean, b: UTSArray<String>){
            var error = ImageErrorImpl(2101005, "uni-chooseSystemMedia")
            option.fail?.invoke(error)
            option.complete?.invoke(error)
        }
        )
    }
}
fun __chooseSystemMedia(option: ChooseSystemMediaOptions) {
    try {
        resultCallback = fun(requestCode: Int, resultCode: Int, data: Intent?){
            UTSAndroid.offAppActivityResult(resultCallback!!)
            if (10086 == requestCode && resultCode == -1) {
                if (data != null) {
                    var result = data!!.getParcelableArrayExtra("paths")
                    if (result != null && result!!.size > 0) {
                        var paths: UTSArray<String> = _uA()
                        result.forEach(fun(p: Parcelable){
                            if (p is Media) {
                                if (UTSAndroid.isUniAppX()) {
                                    paths.push("file://" + p.path!!)
                                } else {
                                    if (p.type == 1) {
                                        paths.push("file://" + copyResource(p.path!!))
                                    } else {
                                        paths.push("file://" + p.path!!)
                                    }
                                }
                            }
                        })
                        var success = ChooseSystemMediaSuccessResult(filePaths = paths)
                        option.success?.invoke(success)
                        option.complete?.invoke(success)
                    } else {
                        var error = ImageErrorImpl(2101001, "uni-chooseSystemMedia")
                        option.fail?.invoke(error)
                        option.complete?.invoke(error)
                    }
                } else {
                    var error = ImageErrorImpl(2101001, "uni-chooseSystemMedia")
                    option.fail?.invoke(error)
                    option.complete?.invoke(error)
                }
            } else {
                var error = ImageErrorImpl(2101001, "uni-chooseSystemMedia")
                option.fail?.invoke(error)
                option.complete?.invoke(error)
            }
        }
        UTSAndroid.onAppActivityResult(resultCallback!!)
        var intent = Intent(UTSAndroid.getUniActivity()!!, Class.forName("uts.sdk.modules.uniChooseSystemImage.ChooseSystemImageActivity"))
        intent.putExtra("count", option.count)
        if (option.mediaType != null) {
            if (option.mediaType!!.indexOf("mix") >= 0) {
                intent.putExtra("type", 3)
            } else if (option.mediaType!!.indexOf("image") >= 0) {
                intent.putExtra("type", 1)
            } else if (option.mediaType!!.indexOf("video") >= 0) {
                intent.putExtra("type", 2)
            } else {
                intent.putExtra("type", 1)
            }
        }
        when (option.pageOrientation) {
            "auto" -> 
                intent.putExtra("page_orientation", 2)
            "portrait" -> 
                intent.putExtra("page_orientation", 1)
            "landscape" -> 
                intent.putExtra("page_orientation", 0)
            else -> 
                intent.putExtra("page_orientation", 1)
        }
        UTSAndroid.getUniActivity()!!.startActivityForResult(intent, 10086)
    }
     catch (e: Throwable) {
        var error = ImageErrorImpl(2101010, "uni-chooseSystemMedia")
        option.fail?.invoke(error)
        option.complete?.invoke(error)
    }
}
fun __chooseSystemImage(option: ChooseSystemImageOptions) {
    try {
        resultCallback = fun(requestCode: Int, resultCode: Int, data: Intent?){
            UTSAndroid.offAppActivityResult(resultCallback!!)
            if (10086 == requestCode && resultCode == -1) {
                if (data != null) {
                    var result = data!!.getParcelableArrayExtra("paths")
                    if (result != null && result!!.size > 0) {
                        var paths: UTSArray<String> = _uA()
                        result.forEach(fun(p: Parcelable){
                            if (p is Media) {
                                if (UTSAndroid.isUniAppX()) {
                                    paths.push("file://" + p.path!!)
                                } else {
                                    if (p.type == 1) {
                                        paths.push("file://" + copyResource(p.path!!))
                                    } else {
                                        paths.push("file://" + p.path!!)
                                    }
                                }
                            }
                        })
                        var success = ChooseSystemImageSuccessResult(filePaths = paths)
                        option.success?.invoke(success)
                        option.complete?.invoke(success)
                    } else {
                        var error = ImageErrorImpl(2101001, "uni-chooseSystemImage")
                        option.fail?.invoke(error)
                        option.complete?.invoke(error)
                    }
                } else {
                    var error = ImageErrorImpl(2101001, "uni-chooseSystemImage")
                    option.fail?.invoke(error)
                    option.complete?.invoke(error)
                }
            } else {
                var error = ImageErrorImpl(2101001, "uni-chooseSystemImage")
                option.fail?.invoke(error)
                option.complete?.invoke(error)
            }
        }
        UTSAndroid.onAppActivityResult(resultCallback!!)
        var intent = Intent(UTSAndroid.getUniActivity()!!, Class.forName("uts.sdk.modules.uniChooseSystemImage.ChooseSystemImageActivity"))
        intent.putExtra("count", option.count)
        intent.putExtra("type", 1)
        UTSAndroid.getUniActivity()!!.startActivityForResult(intent, 10086)
    }
     catch (e: Throwable) {
        var error = ImageErrorImpl(2101010, "uni-chooseSystemImage")
        option.fail?.invoke(error)
        option.complete?.invoke(error)
    }
}
var CACHEPATH = UTSAndroid.getAppCachePath()
fun copyResource(url: String): String {
    var path: String = CACHEPATH!!
    if (CACHEPATH?.endsWith("/") == true) {
        path = CACHEPATH + "uni-getSystemMedia/"
    } else {
        path = CACHEPATH + "/uni-getSystemMedia/"
    }
    path = path + File(url).getName()
    copyFile(url, path)
    return path
}
fun copyFile(fromFilePath: String, toFilePath: String): Boolean {
    var fis: InputStream? = null
    try {
        var fromFile = File(fromFilePath)
        if (!fromFile.exists()) {
            return false
        }
        if (!fromFile.isFile()) {
            return false
        }
        if (!fromFile.canRead()) {
            return false
        }
        fis = FileInputStream(fromFile)
        if (fis == null) {
            return false
        }
    }
     catch (e: Throwable) {
        return false
    }
    var toFile = File(toFilePath)
    if (!toFile.getParentFile().exists()) {
        toFile.getParentFile().mkdirs()
    }
    if (!toFile.exists()) {
        toFile.createNewFile()
    }
    try {
        var fos = FileOutputStream(toFile)
        var byteArrays = ByteArray(1024)
        var c = fis!!!!.read(byteArrays)
        while(c > 0){
            fos.write(byteArrays, 0, c)
            c = fis!!!!.read(byteArrays)
        }
        fis!!!!.close()
        fos.close()
        return true
    }
     catch (e: Throwable) {
        return false
    }
}
open class ChooseSystemImageOptionsJSONObject : UTSJSONObject() {
    open lateinit var count: Number
    open var success: UTSCallback? = null
    open var fail: UTSCallback? = null
    open var complete: UTSCallback? = null
}
open class ChooseSystemMediaOptionsJSONObject : UTSJSONObject() {
    open lateinit var count: Number
    open var mediaType: UTSArray<String>? = null
    open var pageOrientation: String? = null
    open var success: UTSCallback? = null
    open var fail: UTSCallback? = null
    open var complete: UTSCallback? = null
}
fun chooseSystemImageByJs(options: ChooseSystemImageOptionsJSONObject): Unit {
    return chooseSystemImage(ChooseSystemImageOptions(count = options.count, success = fun(result: ChooseSystemImageSuccessResult): Unit {
        options.success?.invoke(result)
    }
    , fail = fun(result: ChooseSystemImageFailResult): Unit {
        options.fail?.invoke(result)
    }
    , complete = fun(callback: Any): Unit {
        options.complete?.invoke(callback)
    }
    ))
}
fun chooseSystemMediaByJs(options: ChooseSystemMediaOptionsJSONObject): Unit {
    return chooseSystemMedia(ChooseSystemMediaOptions(count = options.count, mediaType = options.mediaType, pageOrientation = options.pageOrientation, success = fun(result: ChooseSystemMediaSuccessResult): Unit {
        options.success?.invoke(result)
    }
    , fail = fun(result: ChooseSystemMediaFailResult): Unit {
        options.fail?.invoke(result)
    }
    , complete = fun(callback: Any): Unit {
        options.complete?.invoke(callback)
    }
    ))
}
