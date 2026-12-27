/*
 *
 *   Created by VnjVibhash on 2/21/24, 10:32 AM
 *   Copyright Ⓒ 2024. All rights reserved Ⓒ 2024 http://vivekajee.in/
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

import android.app.AlertDialog;
import android.content.Context;
import android.text.util.Linkify;
import android.view.View;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;

import com.asvk.urlshield.R;
import com.asvk.urlshield.activities.ModulesActivity;
import com.asvk.urlshield.dialogs.MainDialog;
import com.asvk.urlshield.modules.AModuleConfig;
import com.asvk.urlshield.modules.AModuleData;
import com.asvk.urlshield.modules.AModuleDialog;
import com.asvk.urlshield.url.UrlData;
import com.asvk.urlshield.utilities.generics.GenericPref.IntPref;
import com.asvk.urlshield.utilities.generics.GenericPref.StringPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils;

import java.text.DateFormat;
import java.util.Date;

/** A module that logs all urls that pass through it */
public class LogModule extends AModuleData {

    public static final String PREF = "log_data";

    public static StringPref LOG_DATA(Context cntx) {
        return new StringPref(PREF, "", cntx);
    }

    public static IntPref LOG_LIMIT(Context cntx) {
        return new IntPref("log_limit", 0, cntx);
    }

    @Override
    public String getId() {
        return "log";
    }

    @Override
    public int getName() {
        return R.string.mLog_name;
    }

    @Override
    public AModuleDialog getDialog(MainDialog cntx) {
        return new LogDialog(cntx);
    }

    @Override
    public AModuleConfig getConfig(ModulesActivity cntx) {
        return new LogConfig(cntx);
    }
}

class LogDialog extends AModuleDialog {

    private final StringPref log;
    private final IntPref limit;

    public LogDialog(MainDialog dialog) {
        super(dialog);
        log = LogModule.LOG_DATA(dialog);
        limit = LogModule.LOG_LIMIT(dialog);
    }

    @Override
    public int getLayoutId() {
        return -1;
    }

    @Override
    public void onInitialize(View views) {
        addLine("--- " + DateFormat.getDateTimeInstance().format(new Date()) + " ---");
    }

    @Override
    public void onPrepareUrl(UrlData urlData) {
        addLine("> " + urlData.url);
    }

    private void addLine(String line) {
        var text = log.get();
        if (limit.get() > 0) text = JavaUtils.limitLines(text, '\n', limit.get() - 1);
        if (!text.isEmpty()) text += "\n";
        text += line.replace("\n", "%0A");
        log.set(text);
    }
}

class LogConfig extends AModuleConfig {

    private final StringPref log;

    public LogConfig(ModulesActivity activity) {
        super(activity);
        log = LogModule.LOG_DATA(activity);
    }

    @Override
    public int getLayoutId() {
        return R.layout.config_log;
    }

    @Override
    public void onInitialize(View views) {
        views.findViewById(R.id.view).setOnClickListener(v -> showLog(false));
        views.findViewById(R.id.edit).setOnClickListener(v -> showLog(true));

        LogModule.LOG_LIMIT(getActivity()).attachToEditText(views.findViewById(R.id.limit), 0);
    }

    /** Display the log, editable or clickable */
    public void showLog(boolean editable) {
        TextView textView = editable ? new EditText(getActivity()) : new TextView(getActivity());
        textView.setText(
                !log.get().isEmpty() ? log.get()
                        : editable ? ""
                        : getActivity().getString(R.string.mLog_empty)
        );
        if (!editable) Linkify.addLinks(textView, Linkify.WEB_URLS);

        int pad = getActivity().getResources().getDimensionPixelSize(R.dimen.smallPadding);
        ScrollView scrollView = new ScrollView(getActivity());
        scrollView.addView(textView);
        scrollView.setPadding(pad, pad, pad, pad);
        scrollView.post(() -> scrollView.scrollTo(0, textView.getHeight()));

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity())
                .setTitle(R.string.mLog_name)
                .setView(scrollView)
                .setNegativeButton(R.string.close, null);

        if (editable) {
            builder = builder
                    .setPositiveButton(R.string.save, (dialog, which) ->
                            log.set(textView.getText().toString())
                    )
                    .setNeutralButton(R.string.clear, null);
        }

        AlertDialog dialog = builder.show();
        AndroidUtils.setSoftInputResize(dialog, false);

        if (editable) {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> textView.setText(""));
        }
    }
}
