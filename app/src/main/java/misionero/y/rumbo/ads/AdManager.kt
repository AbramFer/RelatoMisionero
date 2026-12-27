package misionero.y.rumbo.ads

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Estrategia respetuosa de monetización para una app de lectura en Escuela Sabática:
 * - Clasificación de contenido G (apto para toda la familia / iglesia).
 * - Banner adaptativo solo en pantallas de listado (nunca dentro del lector).
 * - Intersticial solo al SALIR de un relato, máximo 1 cada 3 lecturas y con enfriamiento de 5 min.
 * - App Open solo al volver/iniciar, con enfriamiento de 4 horas y nunca mientras se lee un relato.
 */
object AdManager {

    private const val APP_OPEN_COOLDOWN_MS = 4 * 60 * 60 * 1000L // 4 hours
    private const val APP_OPEN_CACHE_MAX_AGE_MS = 4 * 60 * 60 * 1000L
    private const val INTERSTITIAL_COOLDOWN_MS = 5 * 60 * 1000L // 5 minutes
    private const val STORIES_PER_INTERSTITIAL = 3

    @Volatile
    var isReadingStory: Boolean = false

    private var appOpenAd: AppOpenAd? = null
    private var appOpenLoadTimeMs: Long = 0L
    private var isLoadingAppOpen: Boolean = false
    private var isShowingFullScreenAd: Boolean = false
    private var lastAppOpenShownMs: Long = 0L

    private var interstitialAd: InterstitialAd? = null
    private var isLoadingInterstitial: Boolean = false
    private var lastInterstitialShownMs: Long = 0L
    private var storyExitsSinceLastAd: Int = 0

    fun initialize(context: Context) {
        val appContext = context.applicationContext
        val requestConfig = RequestConfiguration.Builder()
            .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
            .build()
        MobileAds.setRequestConfiguration(requestConfig)

        CoroutineScope(Dispatchers.IO).launch {
            MobileAds.initialize(appContext) {
                CoroutineScope(Dispatchers.Main).launch {
                    loadAppOpenAd(appContext)
                    loadInterstitialAd(appContext)
                }
            }
        }
    }

    fun loadAppOpenAd(context: Context) {
        if (isLoadingAppOpen || isAppOpenAvailable()) return
        isLoadingAppOpen = true
        AppOpenAd.load(
            context.applicationContext,
            AdConfig.appOpenUnitId,
            AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    appOpenLoadTimeMs = SystemClock.elapsedRealtime()
                    isLoadingAppOpen = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    appOpenAd = null
                    isLoadingAppOpen = false
                }
            }
        )
    }

    private fun isAppOpenAvailable(): Boolean {
        if (appOpenAd == null) return false
        val ageMs = SystemClock.elapsedRealtime() - appOpenLoadTimeMs
        return ageMs < APP_OPEN_CACHE_MAX_AGE_MS
    }

    fun showAppOpenIfEligible(activity: Activity) {
        if (isShowingFullScreenAd || isReadingStory) return
        val now = SystemClock.elapsedRealtime()
        if (lastAppOpenShownMs > 0L && now - lastAppOpenShownMs < APP_OPEN_COOLDOWN_MS) {
            return
        }
        val ad = appOpenAd
        if (!isAppOpenAvailable() || ad == null) {
            loadAppOpenAd(activity)
            return
        }

        isShowingFullScreenAd = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                isShowingFullScreenAd = false
                lastAppOpenShownMs = SystemClock.elapsedRealtime()
                loadAppOpenAd(activity)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                appOpenAd = null
                isShowingFullScreenAd = false
                loadAppOpenAd(activity)
            }
        }
        ad.show(activity)
    }

    fun loadInterstitialAd(context: Context) {
        if (isLoadingInterstitial || interstitialAd != null) return
        isLoadingInterstitial = true
        InterstitialAd.load(
            context.applicationContext,
            AdConfig.interstitialUnitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isLoadingInterstitial = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    isLoadingInterstitial = false
                }
            }
        )
    }

    /**
     * Llamado únicamente al salir de un relato (nunca antes de abrirlo).
     * Respeta el límite de 1 cada 3 lecturas y enfriamiento de 5 minutos.
     */
    fun onStoryClosed(activity: Activity?) {
        if (activity == null || isShowingFullScreenAd) return
        storyExitsSinceLastAd++
        val now = SystemClock.elapsedRealtime()
        val cooldownPassed = lastInterstitialShownMs == 0L ||
            (now - lastInterstitialShownMs >= INTERSTITIAL_COOLDOWN_MS)

        if (storyExitsSinceLastAd < STORIES_PER_INTERSTITIAL || !cooldownPassed) {
            if (interstitialAd == null) loadInterstitialAd(activity)
            return
        }

        val ad = interstitialAd ?: run {
            loadInterstitialAd(activity)
            return
        }

        isShowingFullScreenAd = true
        storyExitsSinceLastAd = 0
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                isShowingFullScreenAd = false
                lastInterstitialShownMs = SystemClock.elapsedRealtime()
                loadInterstitialAd(activity)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                isShowingFullScreenAd = false
                loadInterstitialAd(activity)
            }
        }
        ad.show(activity)
    }
}

@Composable
fun AdaptiveBannerAd(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { context ->
                val displayMetrics = context.resources.displayMetrics
                val adWidthDp = (displayMetrics.widthPixels / displayMetrics.density).toInt()
                    .coerceAtLeast(320)
                AdView(context).apply {
                    adUnitId = AdConfig.bannerUnitId
                    setAdSize(
                        AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                            context,
                            adWidthDp
                        )
                    )
                    loadAd(AdRequest.Builder().build())
                }
            }
        )
    }
}
