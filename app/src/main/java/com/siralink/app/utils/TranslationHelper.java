// utils/TranslationHelper.java
package com.siralink.app.utils;

import android.content.Context;
import com.siralink.app.R;

public class TranslationHelper {

    public static String getString(Context context, int englishResId, int amharicResId) {
        String currentLang = SharedPrefManager.getInstance(context).getLanguage();
        if (currentLang == null) currentLang = "en";

        return currentLang.equals("am")
                ? context.getString(amharicResId)
                : context.getString(englishResId);
    }

    // Overload for direct use with base key
    public static String get(Context context, String key) {
        // You can expand this with a map if needed, but using _am suffix is clean
        String currentLang = SharedPrefManager.getInstance(context).getLanguage();
        if (currentLang == null) currentLang = "en";

        int resId = context.getResources().getIdentifier(
                currentLang.equals("am") ? key + "_am" : key,
                "string",
                context.getPackageName()
        );
        return resId != 0 ? context.getString(resId) : context.getString(R.string.app_name);
    }
}