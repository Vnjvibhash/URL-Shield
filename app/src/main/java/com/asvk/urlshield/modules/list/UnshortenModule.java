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

package com.asvk.urlshield.modules.list;

import static com.asvk.urlshield.utilities.methods.AndroidUtils.MARKER;
import static com.asvk.urlshield.utilities.methods.AndroidUtils.getStringWithPlaceholder;

import android.content.Context;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.asvk.urlshield.R;
import com.asvk.urlshield.activities.ModulesActivity;
import com.asvk.urlshield.dialogs.MainDialog;
import com.asvk.urlshield.modules.AModuleConfig;
import com.asvk.urlshield.modules.AModuleData;
import com.asvk.urlshield.modules.AModuleDialog;
import com.asvk.urlshield.modules.AutomationRules;
import com.asvk.urlshield.modules.companions.UnshortenUtility;
import com.asvk.urlshield.url.UrlData;
import com.asvk.urlshield.utilities.generics.GenericPref.StringPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;

import org.json.JSONException;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * Module to unshort links using https://unshorten.me/
 */
public class UnshortenModule extends AModuleData {

    public static final String PREF = "unshorten_token";

    public static StringPref TOKEN_PREF(Context cntx) {
        return new StringPref(PREF, "", cntx);
    }

    @Override
    public String getId() {
        return "unshorten";
    }

    @Override
    public int getName() {
        return R.string.mUnshort_name;
    }

    @Override
    public AModuleDialog getDialog(MainDialog cntx) {
        return new UnshortenDialog(cntx);
    }

    @Override
    public AModuleConfig getConfig(ModulesActivity cntx) {
        return new UnshortenConfig(cntx);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<AutomationRules.Automation<AModuleDialog>> getAutomations() {
        return (List<AutomationRules.Automation<AModuleDialog>>) (List<?>) UnshortenDialog.AUTOMATIONS;
    }
}

class UnshortenConfig extends AModuleConfig {

    final StringPref token;

    public UnshortenConfig(ModulesActivity cntx) {
        super(cntx);
        this.token = UnshortenModule.TOKEN_PREF(cntx);
    }

    @Override
    public int getLayoutId() {
        return R.layout.config_unshorten;
    }

    @Override
    public void onInitialize(View views) {
        views.<TextView>findViewById(R.id.label)
                .setText(getStringWithPlaceholder(getActivity(), R.string.mUnshort_desc, R.string.unshorten_url));
        token.attachToEditText(views.findViewById(R.id.token));
    }
}

class UnshortenDialog extends AModuleDialog {

    static final List<AutomationRules.Automation<UnshortenDialog>> AUTOMATIONS = List.of(
            new AutomationRules.Automation<>("unshort", R.string.auto_unshort,
                    dialog -> dialog.unshort(dialog.getUrlData().disableUpdates)));

    private Button unshort;
    private TextView info;
    private final StringPref token;

    private Thread thread = null;

    public UnshortenDialog(MainDialog dialog) {
        super(dialog);
        token = UnshortenModule.TOKEN_PREF(dialog);
    }

    @Override
    public int getLayoutId() {
        return R.layout.button_text;
    }

    @Override
    public void onInitialize(View views) {
        unshort = views.findViewById(R.id.button);
        unshort.setText(R.string.mUnshort_unshort);
        unshort.setOnClickListener(v -> unshort(false));

        info = views.findViewById(R.id.text);
        info.setMovementMethod(LinkMovementMethod.getInstance());
    }

    @Override
    public void onPrepareUrl(UrlData urlData) {
        if (thread != null) {
            thread.interrupt();
            thread = null;
        }
    }

    @Override
    public void onDisplayUrl(UrlData urlData) {
        unshort.setEnabled(true);
        info.setText("");
        AndroidUtils.clearRoundedColor(info);
    }

    private void unshort(boolean disableUpdates) {
        unshort.setEnabled(false);
        info.setText(R.string.mUnshort_checking);
        AndroidUtils.clearRoundedColor(info);

        thread = new Thread(() -> _check(disableUpdates));
        thread.start();
    }

    private void _check(boolean disableUpdates) {
        try {
            UnshortenUtility.UnshortenResult result = UnshortenUtility.unshort(getUrl(), token.get());

            if (Thread.currentThread().isInterrupted()) {
                Log.d("THREAD", "Interrupted");
                return;
            }

            if (!result.success()) {
                getActivity().runOnUiThread(() -> {
                    info.setText(getActivity().getString(R.string.mUnshort_error, result.error()));
                    AndroidUtils.setRoundedColor(R.color.warning, info);
                    unshort.setEnabled(true);
                });
            } else if (Objects.equals(result.finalUrl(), getUrl())) {
                getActivity().runOnUiThread(() -> {
                    info.setText(getActivity().getString(R.string.mUnshort_notFound));
                    if (result.remainingCalls() <= result.usageLimit() / 2)
                        info.append(" (" + getActivity().getString(R.string.mUnshort_pending, result.remainingCalls(),
                                result.usageLimit()) + ")");
                    AndroidUtils.clearRoundedColor(info);
                });
            } else {
                getActivity().runOnUiThread(() -> {
                    if (!disableUpdates) {
                        unshortTo(result.finalUrl());
                    } else {
                        info.setText(AndroidUtils.underlineUrl(getActivity().getString(R.string.mUnshort_to, MARKER),
                                result.finalUrl(), this::unshortTo));
                    }

                    if (result.remainingCalls() <= result.usageLimit() / 2)
                        info.append(" (" + getActivity().getString(R.string.mUnshort_pending, result.remainingCalls(),
                                result.usageLimit()) + ")");

                    unshort.setEnabled(true);
                });
            }
        } catch (IOException | JSONException e) {
            AndroidUtils.assertError("Unable to unshorten url", e);

            if (Thread.currentThread().isInterrupted()) {
                Log.d("THREAD", "Interrupted");
                return;
            }

            getActivity().runOnUiThread(() -> {
                info.setText(getActivity().getString(R.string.mUnshort_internal, e.getMessage()));
                AndroidUtils.setRoundedColor(R.color.bad, info);
                unshort.setEnabled(true);
            });
        }
    }

    private void unshortTo(String url) {
        setUrl(new UrlData(url).dontTriggerOwn());
        info.setText(getActivity().getString(R.string.mUnshort_ok));
        AndroidUtils.setRoundedColor(R.color.good, info);
    }
}
