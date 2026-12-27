/*
 *
 *   Created by VnjVibhash on 2/21/24, 10:32 AM
 *   Copyright Ⓒ 2024. All rights reserved Ⓒ 2024 http://vivekajee.com/
 *   Last modified: 2026-12-27
 *
 *   Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 *   except in compliance with the License. You may obtain a copy of the License at
 *   http://www.apache.org/licenses/LICENS... Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 *    either express or implied. See the License for the specific language governing permissions and
 *    limitations under the License.
 * /
 */

package com.asvk.urlshield.utilities.methods;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.net.Uri;
import android.os.Build;
import android.text.SpannableStringBuilder;
import android.text.style.ClickableSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.Pair;
import android.util.Patterns;
import android.util.TypedValue;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.asvk.urlshield.R;
import com.asvk.urlshield.UrlShieldApp;
import com.asvk.urlshield.modules.list.DebugModule;
import com.asvk.urlshield.utilities.methods.JavaUtils.Consumer;

import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/** Generic Android utilities */
public interface AndroidUtils {

    /**
     * For some reason some drawable buttons are displayed the same when enabled and
     * disabled.
     * This method also sets an alpha as a workaround
     */
    static void setEnabled(View view, boolean enabled) {
        view.setEnabled(enabled);
        view.setAlpha(enabled ? 1f : 0.35f);
    }

    /** Logs an internal error and shows an optional debug toast. */
    static void assertError(String detailMessage) {
        assertError(detailMessage, null);
    }

    /** Logs an internal error and shows an optional debug toast. */
    static void assertError(String detailMessage, Throwable cause) {
        Log.d("ASSERT_ERROR", detailMessage, cause);

        try {
            var cntx = UrlShieldApp.getAppContext();
            if (cntx != null && DebugModule.ERRORTOAST_PREF(cntx).get()) {
                Toast.makeText(cntx, "ERROR: " + detailMessage, Toast.LENGTH_LONG).show();
            }
        } catch (final Throwable e) {
            Log.d("ASSERT_ERROR_TOAST", "Can't show toast", e);
        }
    }

    /**
     * Sets the background color (resource id) of a view using a rounded box
     * drawable
     */
    static void setRoundedColor(int color, View view) {
        setRawRoundedColor(view.getContext().getColor(color), view);
    }

    /**
     * Sets the background color (raw color) of a view using a rounded box drawable
     */
    static void setRawRoundedColor(int color, View view) {
        var drawable = view.getContext().getDrawable(R.drawable.round_box);
        if (drawable == null)
            return;
        drawable = drawable.mutate();
        drawable.setTintMode(PorterDuff.Mode.SRC_IN);
        drawable.setTint(color);
        view.setBackground(drawable);
    }

    /** Clears the background color of a view */
    static void clearRoundedColor(View view) {
        view.setBackground(null);
    }

    /**
     * Makes the text of a textview display as a link (which does nothing when
     * clicked)
     */
    static void setAsClickable(TextView textview) {
        SpannableStringBuilder text = new SpannableStringBuilder(textview.getText());
        text.setSpan(new ClickableSpan() {
            @Override
            public void onClick(View ignored) {
                // do nothing
            }
        }, 0, text.length(), 0);
        textview.setText(text);
    }

    /**
     * Returns a formatted date/time from epoch milliseconds according to the
     * context locale.
     * If the date is invalid (negative), "---" is returned instead
     */
    static String formatMillis(long millis, Context cntx) {
        if (millis < 0)
            return "---";

        var locale = cntx.getResources().getConfiguration().getLocales().get(0);
        return DateFormat.getDateTimeInstance(DateFormat.DEFAULT, DateFormat.DEFAULT, locale).format(new Date(millis));
    }

    /** Copy to the clipboard, retrieves string from id */
    static void copyToClipboard(Activity activity, int id, String text) {
        copyToClipboard(activity, activity.getString(id), text);
    }

    /** Copy to the clipboard */
    static void copyToClipboard(Activity activity, String toast, String text) {
        ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null)
            return;

        clipboard.setPrimaryClip(ClipData.newPlainText("", text));

        // show toast to notify it was copied (except on Android 13+, where the device
        // shows a popup itself)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU)
            Toast.makeText(activity, toast, Toast.LENGTH_LONG).show();
    }

    /**
     * Get the (possible) referrer activity from an existing one.
     * Null if can't find
     */
    static String getReferrer(Activity activity) {
        var intent = activity.getIntent();
        Uri extraReferrer = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                extraReferrer = intent.getParcelableExtra(Intent.EXTRA_REFERRER, Uri.class);
                intent.removeExtra(Intent.EXTRA_REFERRER);
            } catch (Exception ignored) {
            }
        }
        var extraReferrerName = intent.getStringExtra(Intent.EXTRA_REFERRER_NAME);
        intent.removeExtra(Intent.EXTRA_REFERRER_NAME);

        var referrer = activity.getReferrer();

        if (extraReferrer != null)
            intent.putExtra(Intent.EXTRA_REFERRER, extraReferrer);
        if (extraReferrerName != null)
            intent.putExtra(Intent.EXTRA_REFERRER_NAME, extraReferrerName);

        if (referrer == null || !"android-app".equals(referrer.getScheme()))
            return null;
        return referrer.getHost();
    }

    /**
     * @see ActionBar#setDisplayHomeAsUpEnabled(boolean)
     *      And don't forget to override onOptionsItemSelected!
     */
    static void configureUp(Activity activity) {
        var actionBar = activity.getActionBar();
        if (actionBar != null)
            actionBar.setDisplayHomeAsUpEnabled(true);
    }

    /**
     * Sets an onClickListener to a [view] so that:
     * [toggle] will be called when clicked (to change something).
     * [listener] will be called now and when clicked (to update state).
     */
    static <V extends View> void toggleableListener(V view, Consumer<V> toggle, Consumer<V> listener) {
        view.setOnClickListener(v -> {
            toggle.accept(view);
            listener.accept(view);
        });
        listener.accept(view);
    }

    /** Adds an onLongClickListener or tooltip that shows the contentDescription */
    static void longTapForDescription(View view) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            view.setTooltipText(view.getContentDescription());
        } else {
            view.setOnLongClickListener(v -> {
                var contentDescription = v.getContentDescription();
                if (contentDescription == null) {
                    AndroidUtils.assertError("No content description for view " + view);
                } else {
                    Toast.makeText(v.getContext(), contentDescription, Toast.LENGTH_SHORT).show();
                }
                return true;
            });
        }
    }

    /**
     * Sets the text and the visibility of a textview (visible iff there is text)
     */
    static void setHideableText(TextView view, CharSequence text) {
        view.setText(text);
        view.setVisibility(text == null || text.length() == 0 ? View.GONE : View.VISIBLE);
    }

    /** Fixes the color of a MenuItem icon (colorFilter=textColorPrimary) */
    static void fixMenuIconColor(MenuItem menuItem, Context cntx) {
        if (menuItem == null || menuItem.getIcon() == null)
            return;
        var resolvedAttr = new TypedValue();
        cntx.getTheme().resolveAttribute(android.R.attr.textColorPrimary, resolvedAttr, true);
        int color = resolvedAttr.resourceId != 0 ? cntx.getColor(resolvedAttr.resourceId) : resolvedAttr.data;
        var icon = menuItem.getIcon().mutate();
        icon.setTintMode(PorterDuff.Mode.SRC_IN);
        icon.setTint(color);
        menuItem.setIcon(icon);
    }

    /**
     * Matches urls with an RFC 3986 IP-literal host, like "http://[::1]/".
     */
    String IP_LITERAL_URL_RAW_PATTERN = "[a-zA-Z][a-zA-Z0-9+.\\-]*://"
            + "(?:\\S*@)?"
            + "\\[[0-9a-fA-F:.]+(?:%25\\S*?)?]"
            + "(?::\\d{1,5})?"
            + "(?:[/?#]\\S*)?";

    Pattern EVERY_URL_PATTERN = Pattern
            .compile("(" + IP_LITERAL_URL_RAW_PATTERN + ")|(" + Patterns.WEB_URL.pattern() + ")");

    /** Returns all the unique links found on a given text */
    static Set<String> getLinksFromText(CharSequence text) {
        var links = new HashSet<String>();
        var matcher = EVERY_URL_PATTERN.matcher(text);
        while (matcher.find())
            links.add(matcher.group());
        return links;
    }

    /** Copies a Uri to a file. */
    static void copyUri2File(Uri uri, File file, Context cntx) throws IOException {
        try (var in = cntx.getContentResolver().openInputStream(uri)) {
            StreamUtils.inputStream2File(in, file);
        }
    }

    /** OnClickListener that reports the click position */
    @SuppressLint("ClickableViewAccessibility")
    static void setOnClickWithPositionListener(View view, Consumer<Pair<Float, Float>> listener) {
        var xy = new float[2];
        view.setOnTouchListener((v, event) -> {
            xy[0] = event.getX();
            xy[1] = event.getY();
            return false;
        });
        view.setOnClickListener(v -> listener.accept(Pair.create(xy[0], xy[1])));
    }

    String MARKER = "%S$S/S%";

    /**
     * Replaces the [MARKER] in [textWithMarker] with the underlined [url]. Will
     * call onClick with the url when clicked.
     */
    static CharSequence underlineUrl(String textWithMarker, String url, Consumer<String> onClick) {
        var start = textWithMarker.indexOf(MARKER);
        var end = start + MARKER.length();
        SpannableStringBuilder text = new SpannableStringBuilder(textWithMarker);
        text.setSpan(new ClickableSpan() {
            @Override
            public void onClick(View ignored) {
                onClick.accept(url);
            }
        }, start, end, 0);

        text.replace(start, end, url);
        return text;
    }

    /** Reduces the height of a view to their children's size (if less) */
    static void limitHeight(ViewGroup view) {
        view.post(() -> {
            int childHeight = 0;
            for (int i = 0; i < view.getChildCount(); i++) {
                childHeight += view.getChildAt(i).getHeight();
            }
            if (view.getHeight() > childHeight) {
                view.setLayoutParams(new LinearLayout.LayoutParams(view.getWidth(), childHeight));
            }
        });
    }

    /**
     * Sets the width of an activity.
     * width must be either a percentage (>=0) or a special layout value (<0)
     */
    static void setActivityWidth(int width, Activity cntx) {
        var params = cntx.getWindow().getAttributes();

        if (width < 0) {
            params.width = width;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            int windowWidth = cntx.getWindowManager().getCurrentWindowMetrics().getBounds().width();
            params.width = windowWidth * width / 100;
        } else {
            params.width = cntx.getResources().getDisplayMetrics().widthPixels * width / 100;
        }
        cntx.getWindow().setAttributes(params);
    }

    /**
     * Configures an alert dialog window to resize cleanly when the soft keyboard
     * opens.
     */
    @SuppressWarnings("deprecation")
    static void setSoftInputResize(AlertDialog dialog, boolean showKeyboard) {
        var window = dialog.getWindow();
        if (window == null)
            return;
        int mode = showKeyboard ? WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE : 0;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            window.setSoftInputMode(mode | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        } else if (showKeyboard) {
            window.setSoftInputMode(mode);
        }
    }

    /** Sets the gravity of an activity. */
    static void setActivityGravity(int gravity, Activity cntx) {
        var params = cntx.getWindow().getAttributes();
        params.gravity = gravity;
        cntx.getWindow().setAttributes(params);
    }

    /**
     * Returns a resource string with a single argument passed as another resource
     * string.
     */
    static String getStringWithPlaceholder(Context cntx, int stringResource, int placeholderStringResource) {
        return cntx.getString(stringResource, cntx.getString(placeholderStringResource));
    }
}
