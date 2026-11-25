package com.example.data.media

import android.app.ActivityManager
import android.content.Context
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import okhttp3.Dispatcher
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Configures Coil's singleton ImageLoader for 4 GB RAM devices and zero network competition
 * during foreground audio/video playback:
 * - Caps memory cache (12% on low-RAM/<=4GB devices, 16% otherwise) and disk cache (40 MB).
 * - Uses RGB_565 bitmaps on constrained devices to halve decoded thumbnail memory.
 * - Pauses non-cached network thumbnail fetches while foreground media is actively playing,
 *   buffering, connecting, or reconnecting, resuming automatically once playback stops.
 *   Disk- and memory-cached thumbnails still render instantaneously.
 */
object MediaImageLoaderConfig {

    private val initialized = AtomicBoolean(false)

    fun installIfNeeded(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        val appCtx = context.applicationContext ?: context
        val isConstrainedRam = isConstrainedMemoryDevice(appCtx)

        val dispatcher = Dispatcher().apply {
            maxRequests = if (isConstrainedRam) 4 else 6
            maxRequestsPerHost = 2
        }

        val imageHttpClient = OkHttpClient.Builder()
            .dispatcher(dispatcher)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor(MediaAwareImageNetworkInterceptor())
            .build()

        val imageLoader = ImageLoader.Builder(appCtx)
            .okHttpClient(imageHttpClient)
            .memoryCache {
                MemoryCache.Builder(appCtx)
                    .maxSizePercent(if (isConstrainedRam) 0.12 else 0.16)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(appCtx.cacheDir, "coil_image_cache"))
                    .maxSizeBytes(40L * 1024L * 1024L)
                    .build()
            }
            .allowRgb565(true)
            .respectCacheHeaders(false)
            .build()

        Coil.setImageLoader(imageLoader)
    }

    fun isConstrainedMemoryDevice(context: Context): Boolean {
        return runCatching {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                ?: return false
            if (am.isLowRamDevice) return true
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            // Treat <= 4.5 GiB total RAM as constrained 4 GB class target device
            info.totalMem in 1L..(4_600L * 1024L * 1024L)
        }.getOrDefault(false)
    }

    internal class MediaAwareImageNetworkInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val call = chain.call()
            if (!MediaPlaybackCoordinator.isBackgroundNetworkAllowed()) {
                val allowed = MediaPlaybackCoordinator.awaitBackgroundNetworkAllowedBlocking(
                    pollIntervalMs = 200L,
                    shouldAbort = { call.isCanceled() }
                )
                if (!allowed || call.isCanceled()) {
                    throw IOException("Image download deferred/cancelled while foreground media active")
                }
            }
            return chain.proceed(chain.request())
        }
    }
}
