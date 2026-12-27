package misionero.y.rumbo.ads

import misionero.y.rumbo.BuildConfig

/**
 * Usa los IDs oficiales de prueba de Google en DEBUG para proteger tu cuenta AdMob
 * de tráfico inválido durante pruebas, y tus IDs reales de producción en RELEASE.
 */
object AdConfig {
    private const val TEST_BANNER_ID = "ca-app-pub-3940256099942544/9214589741"
    private const val TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
    private const val TEST_APP_OPEN_ID = "ca-app-pub-3940256099942544/9257395921"

    private const val PROD_BANNER_ID = "ca-app-pub-9485729792314274/4647904867"
    private const val PROD_INTERSTITIAL_ID = "ca-app-pub-9485729792314274/2967515351"
    private const val PROD_APP_OPEN_ID = "ca-app-pub-9485729792314274/4378322456"

    val bannerUnitId: String
        get() = if (BuildConfig.DEBUG) TEST_BANNER_ID else PROD_BANNER_ID

    val interstitialUnitId: String
        get() = if (BuildConfig.DEBUG) TEST_INTERSTITIAL_ID else PROD_INTERSTITIAL_ID

    val appOpenUnitId: String
        get() = if (BuildConfig.DEBUG) TEST_APP_OPEN_ID else PROD_APP_OPEN_ID
}
