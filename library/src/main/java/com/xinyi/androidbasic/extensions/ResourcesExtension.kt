package com.xinyi.androidbasic.extensions

import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.FontRes
import androidx.annotation.StringRes
import androidx.annotation.AnyRes
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.xinyi.androidbasic.app.AppContext

/**
 * 用于 ID 资源获取的扩展函数
 * 
 * @author 新一
 * @date 2025/3/3 17:35
 */
object ResourcesExtension {

    /**
     * 通过资源 ID 获取 strings.xml 字符串
     */
    @JvmStatic
    fun @receiver:StringRes Int.getString(): String {
        return AppContext.sApplication.getString(this)
    }

    /**
     * 通过资源 ID 获取 strings.xml 字符串
     *
     * @param formatArgs 格式化参数
     */
    @JvmStatic
    fun @receiver:StringRes Int.getString(vararg formatArgs: String): String {
        return AppContext.sApplication.getString(this, *formatArgs)
    }

    /**
     * 获取颜色
     */
    @JvmStatic
    fun @receiver:ColorRes Int.getColor(): Int {
        return ContextCompat.getColor(AppContext.sApplication, this)
    }

    /**
     * 获取 Drawable
     */
    @JvmStatic
    fun @receiver:DrawableRes Int.drawable(): Drawable? {
        return ContextCompat.getDrawable(AppContext.sApplication, this)
    }

    /**
     * 获取 Font
     */
    @JvmStatic
    fun @receiver:FontRes Int.getFont(): Typeface? {
        return ResourcesCompat.getFont(AppContext.sApplication, this)
    }

    /**
     * 通过资源 ID 解码 Bitmap
     */
    @JvmStatic
    fun @receiver:AnyRes Int.decodeBitmap(): Bitmap? {
        return BitmapFactory.decodeResource(
            AppContext.sApplication.resources,
            this
        )
    }
}