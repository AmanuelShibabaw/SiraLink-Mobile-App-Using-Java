// utils/LanguageManager.java
package com.siralink.app.utils;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.LocaleList;
import java.util.Locale;

public class LanguageManager {

    private static final String PREF_LANGUAGE = "app_language";
    private static final String LANG_EN = "en";
    private static final String LANG_AM = "am";

    public static void setLocale(Context context) {
        String lang = SharedPrefManager.getInstance(context).getLanguage();
        if (lang == null) lang = LANG_EN;

        Locale locale = new Locale(lang);
        Locale.setDefault(locale);

        Resources res = context.getResources();
        Configuration config = new Configuration(res.getConfiguration());
        config.setLocale(locale);
        config.setLayoutDirection(locale);

        context.createConfigurationContext(config);
        res.updateConfiguration(config, res.getDisplayMetrics());
    }

    public static void changeLanguage(Context context, String language) {
        SharedPrefManager.getInstance(context).saveLanguage(language);
        setLocale(context);
    }

    public static String getCurrentLanguage(Context context) {
        String lang = SharedPrefManager.getInstance(context).getLanguage();
        return lang != null ? lang : LANG_EN;
    }
}