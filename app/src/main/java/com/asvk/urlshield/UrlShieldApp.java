package com.asvk.urlshield;

import android.app.Application;
import android.content.Context;

/**
 * Application entry point providing a direct reference to the application context
 * without relying on hidden platform reflection APIs.
 */
public class UrlShieldApp extends Application {

    private static volatile UrlShieldApp instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    public static Context getAppContext() {
        return instance != null ? instance.getApplicationContext() : null;
    }
}
