package com.walhalla.fwdumper

import androidx.appcompat.app.AppCompatDelegate
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.initialization.InitializationStatus
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener
import com.walhalla.domain.repository.AdvertRepository
import com.walhalla.domain.repository.from_internet.AdvertAdmobRepository.Companion.getInstance
import com.walhalla.domain.repository.from_internet.AdvertConfig
import com.walhalla.domain.repository.from_internet.AdvertConfig.Companion.newBuilder
import eu.chainfire.libsuperuser.Application

class Application : Application() {
    fun getmAdvertRepository(): AdvertRepository {
        if (mAdvertRepository == null) {
            mAdvertRepository = getInstance(M_AC)
        }
        return mAdvertRepository!!
    }

    override fun onCreate() {
        super.onCreate()
        MobileAds.initialize(
            this,
            OnInitializationCompleteListener { initializationStatus: InitializationStatus? -> })
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
        //io.fabric.sdk.android.Fabric.with(this, new Crashlytics());
    }

    companion object {
        val M_AC: AdvertConfig = createAdvertConfig()

        private fun createAdvertConfig(): AdvertConfig {
            val config = newBuilder()
                .setAppId("ca-app-pub-5111357348858303~1254826132")
                .setIntersitial(null)
                .build()
            config.banner_ad_unit_id.put(
                R.id.bottom_container,
                "ca-app-pub-5111357348858303/2564038379"
            )
            config.banner_ad_unit_id.put(
                R.id.bottom_container02,
                "ca-app-pub-5111357348858303/5329802512"
            )
            return config
        }


        private var mAdvertRepository: AdvertRepository? = null
    }
}
