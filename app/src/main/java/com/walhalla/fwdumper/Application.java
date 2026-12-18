package com.walhalla.fwdumper;

import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.gms.ads.MobileAds;

import com.walhalla.domain.repository.AdvertRepository;
import com.walhalla.domain.repository.from_internet.AdvertAdmobRepository;
import com.walhalla.domain.repository.from_internet.AdvertConfig;

public class Application extends eu.chainfire.libsuperuser.Application {


    public static final AdvertConfig M_AC = createAdvertConfig();

    private static AdvertConfig createAdvertConfig() {
        AdvertConfig config = AdvertConfig.newBuilder()
                .setAppId("ca-app-pub-5111357348858303~1254826132")
                .setIntersitial(null)
                .build();
        config.getBanner_ad_unit_id().put(R.id.bottom_container, "ca-app-pub-5111357348858303/2564038379");
        config.getBanner_ad_unit_id().put(R.id.bottom_container02, "ca-app-pub-5111357348858303/5329802512");
        return config;
    }


    public AdvertRepository getmAdvertRepository() {
        if (mAdvertRepository == null) {
            mAdvertRepository = AdvertAdmobRepository.getInstance(M_AC);
        }
        return mAdvertRepository;
    }

    private static AdvertRepository mAdvertRepository;


    @Override
    public void onCreate() {
        super.onCreate();
        MobileAds.initialize(this, initializationStatus -> { });
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true);
        //io.fabric.sdk.android.Fabric.with(this, new Crashlytics());
    }
}
