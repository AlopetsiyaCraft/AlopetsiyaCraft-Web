package ru.alopetsiyacraft.app

import android.app.Application
import android.content.Context
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import ru.alopetsiyacraft.app.core.net.ApiClient
import ru.alopetsiyacraft.app.core.net.BaseUrlStore
import ru.alopetsiyacraft.app.core.net.PersistentCookieJar

class AppContainer(context: Context) {
    val baseUrlStore = BaseUrlStore(context)
    val cookieJar = PersistentCookieJar(context)
    val api = ApiClient({ baseUrlStore.current }, cookieJar)

    fun resolveUrl(path: String?): String? = api.absolute(path)
}

class AlopetsiyaApp : Application(), ImageLoaderFactory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.08)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(64L * 1024 * 1024)
                    .build()
            }
            .crossfade(false)
            .build()
    }
}
