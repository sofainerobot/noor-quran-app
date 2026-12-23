package com.example.admin

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * Required image sizes shown in the admin panel. An image that does
 * not meet them cannot be saved (سفيان 2026-12-22): validation runs
 * before the Firestore write and reports the required size in Fusha.
 */
object ImageRequirements {
    const val HERO_REQUIRED = "1680×640"
    const val ICON_REQUIRED = "1024×1024"

    /** Hero mosque banner: 21:8 panorama, at least 1344×512. */
    fun heroError(width: Int, height: Int): String? {
        if (width <= 0 || height <= 0) {
            return "تعذّرت قراءة أبعاد الصورة. المقاس المطلوب لصورة المسجد في الواجهة هو $HERO_REQUIRED بكسل."
        }
        val aspect = width.toFloat() / height.toFloat()
        if (width < 1344 || height < 512 || aspect < 2.4f || aspect > 2.85f) {
            return "مقاس الصورة غير مناسب (${width}×${height}). " +
                "المقاس المطلوب لصورة المسجد في الواجهة هو $HERO_REQUIRED بكسل " +
                "(بانوراما بنسبة 21:8، وبحد أدنى 1344×512)."
        }
        return null
    }

    /** App icon artwork: square, at least 512×512 (1024 recommended). */
    fun iconError(width: Int, height: Int): String? {
        if (width <= 0 || height <= 0) {
            return "تعذّرت قراءة أبعاد الصورة. المقاس المطلوب لأيقونة التطبيق هو $ICON_REQUIRED بكسل (مربعة)."
        }
        if (width != height || width < 512) {
            return "مقاس الصورة غير مناسب (${width}×${height}). " +
                "المقاس المطلوب لأيقونة التطبيق هو $ICON_REQUIRED بكسل " +
                "(مربعة تمامًا، وبحد أدنى 512×512)."
        }
        return null
    }

    /** Download only the image header to read its dimensions. */
    suspend fun fetchDimensions(url: String): Pair<Int, Int>? = withContext(Dispatchers.IO) {
        runCatching {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.instanceFollowRedirects = true
            connection.inputStream.use { input ->
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeStream(input, null, options)
                if (options.outWidth > 0 && options.outHeight > 0) {
                    options.outWidth to options.outHeight
                } else null
            }
        }.getOrNull()
    }
}

/**
 * Launcher icon switching. Android only allows launcher icons bundled
 * in the APK, so the admin picks between the bundled artworks and the
 * matching activity-alias is enabled (the other disabled). The choice
 * is stored in remote config, so every install applies it live.
 */
object AppIconManager {
    const val CHOICE_BLUE = "blue"
    const val CHOICE_EMERALD = "emerald"

    private fun alias(context: Context, choice: String): ComponentName =
        ComponentName(
            context.packageName,
            context.packageName + if (choice == CHOICE_EMERALD) {
                ".MainActivityEmerald"
            } else {
                ".MainActivityBlue"
            }
        )

    fun apply(context: Context, choice: String) {
        val normalized = if (choice == CHOICE_EMERALD) CHOICE_EMERALD else CHOICE_BLUE
        val other = if (normalized == CHOICE_EMERALD) CHOICE_BLUE else CHOICE_EMERALD
        runCatching {
            val pm = context.packageManager
            pm.setComponentEnabledSetting(
                alias(context, normalized),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            pm.setComponentEnabledSetting(
                alias(context, other),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
        }
    }
}

/**
 * Gallery image upload for the admin panel (سفيان 2026-12-23: images
 * are picked from the gallery, not pasted as links). The picked image
 * is dimension-checked locally first — an unsuitable size is rejected
 * before any upload — then uploaded to Firebase Storage and its
 * download URL is stored in remote config, so it applies live on
 * every install.
 */
object AdminImageUpload {
    /** Dimensions of a picked gallery image, read from its header. */
    suspend fun localDimensions(context: Context, uri: android.net.Uri): Pair<Int, Int>? =
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeStream(input, null, options)
                    if (options.outWidth > 0 && options.outHeight > 0) {
                        options.outWidth to options.outHeight
                    } else null
                }
            }.getOrNull()
        }

    /** Upload the picked image; returns its public download URL. */
    suspend fun upload(context: Context, uri: android.net.Uri, kind: String): String? =
        withContext(Dispatchers.IO) {
            val bytes = runCatching {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }.getOrNull() ?: return@withContext null
            val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
            val ext = when {
                mime.contains("png") -> "png"
                mime.contains("webp") -> "webp"
                else -> "jpg"
            }
            val ref = com.google.firebase.storage.FirebaseStorage.getInstance()
                .reference.child("admin/${kind}_${System.currentTimeMillis()}.$ext")
            val metadata = com.google.firebase.storage.StorageMetadata.Builder()
                .setContentType(mime).build()
            kotlinx.coroutines.suspendCancellableCoroutine { cont ->
                ref.putBytes(bytes, metadata)
                    .addOnSuccessListener {
                        ref.downloadUrl
                            .addOnSuccessListener { url ->
                                if (cont.isActive) cont.resumeWith(Result.success(url.toString()))
                            }
                            .addOnFailureListener {
                                if (cont.isActive) cont.resumeWith(Result.success(null))
                            }
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resumeWith(Result.success(null))
                    }
            }
        }
}
