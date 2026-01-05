// SiraLinkApplication.java
package com.siralink.app;

import android.app.Application;
import com.siralink.app.utils.LanguageManager;

public class SiraLinkApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        LanguageManager.setLocale(this);
    }
}