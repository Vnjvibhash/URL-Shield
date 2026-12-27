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

import static com.asvk.urlshield.modules.list.VirusTotalDialog.ScanState.CHECKING;
import static com.asvk.urlshield.modules.list.VirusTotalDialog.ScanState.IDLE;
import static com.asvk.urlshield.modules.list.VirusTotalDialog.ScanState.SCANNING;
import static com.asvk.urlshield.utilities.methods.AndroidUtils.getStringWithPlaceholder;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.text.Editable;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.asvk.urlshield.R;
import com.asvk.urlshield.activities.ModulesActivity;
import com.asvk.urlshield.dialogs.MainDialog;
import com.asvk.urlshield.modules.AModuleConfig;
import com.asvk.urlshield.modules.AModuleData;
import com.asvk.urlshield.modules.AModuleDialog;
import com.asvk.urlshield.modules.AutomationRules;
import com.asvk.urlshield.modules.companions.VirusTotalUtility;
import com.asvk.urlshield.url.UrlData;
import com.asvk.urlshield.utilities.generics.GenericPref.StringPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.wrappers.DefaultTextWatcher;

import java.util.List;

/** This module uses the VirusTotal v3 API for url reports */
public class VirusTotalModule extends AModuleData {

    public static final String PREF = "api_key";

    static StringPref API_PREF(Context cntx) {
        return new StringPref(PREF, "", cntx);
    }

    @Override
    public String getId() {
        return "virustotal";
    }

    @Override
    public int getName() {
        return R.string.mVT_name;
    }

    @Override
    public boolean isEnabledByDefault() {
        return false;
    }

    @Override
    public AModuleDialog getDialog(MainDialog cntx) {
        return new VirusTotalDialog(cntx);
    }

    @Override
    public AModuleConfig getConfig(ModulesActivity cntx) {
        return new VirusTotalConfig(cntx);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<AutomationRules.Automation<AModuleDialog>> getAutomations() {
        return (List<AutomationRules.Automation<AModuleDialog>>) (List<?>) VirusTotalDialog.AUTOMATIONS;
    }
}

class VirusTotalConfig extends AModuleConfig {

    final StringPref api_key;

    public VirusTotalConfig(ModulesActivity cntx) {
        super(cntx);
        api_key = VirusTotalModule.API_PREF(cntx);
    }

    @Override
    public int cannotEnableErrorId() {
        final String key = api_key.get();
        return key != null && !key.isEmpty() ? -1 : R.string.mVT_noKey;
    }

    @Override
    public int getLayoutId() {
        return R.layout.config_virustotal;
    }

    @Override
    public void onInitialize(View views) {
        var edit_key = views.<EditText>findViewById(R.id.api_key);
        var test = views.<Button>findViewById(R.id.test);
        var result = views.<TextView>findViewById(R.id.result);
        var testing = views.<ProgressBar>findViewById(R.id.testing);

        testing.setVisibility(View.GONE);

        edit_key.addTextChangedListener(new DefaultTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                api_key.set(s.toString());
                if (cannotEnableErrorId() != -1) {
                    disable();
                }

                test.setEnabled(s.length() != 0);
                result.setText("");
            }
        });
        edit_key.setText(api_key.get());

        test.setOnClickListener(v -> {
            testing.setVisibility(View.VISIBLE);
            test.setEnabled(false);
            edit_key.setEnabled(false);
            result.setText("");
            new Thread(() -> {
                var user = VirusTotalUtility.getUser(api_key.get());
                getActivity().runOnUiThread(() -> {
                    testing.setVisibility(View.GONE);
                    test.setEnabled(true);
                    edit_key.setEnabled(true);
                    if (user == null)
                        result.setText(R.string.mVT_error);
                    else
                        result.setText(getActivity().getString(R.string.mVT_validKey, user));
                });
            }).start();
        });

        views.<TextView>findViewById(R.id.label)
                .setText(getStringWithPlaceholder(getActivity(), R.string.mVT_desc, R.string.vtLogin_url));
    }
}

class VirusTotalDialog extends AModuleDialog {

    static final List<AutomationRules.Automation<VirusTotalDialog>> AUTOMATIONS = List.of(
            new AutomationRules.Automation<>("scan", R.string.auto_scan, VirusTotalDialog::scanOrCancel));

    private static final int RETRY_TIMEOUT = 5000;
    private Button btn_scan;
    private TextView txt_result;

    enum ScanState {
        IDLE,
        CHECKING,
        SCANNING,
    }

    private volatile ScanState scanState = IDLE;
    private VirusTotalUtility.InternalResponse result = null;

    private final StringPref api_key;

    public VirusTotalDialog(MainDialog dialog) {
        super(dialog);
        api_key = VirusTotalModule.API_PREF(dialog);
    }

    @Override
    public int getLayoutId() {
        return R.layout.button_text;
    }

    @Override
    public void onInitialize(View views) {
        btn_scan = views.findViewById(R.id.button);
        btn_scan.setText(R.string.mVT_scan);
        btn_scan.setOnClickListener(v -> scanOrCancel());

        txt_result = views.findViewById(R.id.text);
        txt_result.setOnClickListener(v -> showInfo(false));
        txt_result.setOnLongClickListener(v -> {
            showInfo(true);
            return true;
        });
    }

    @Override
    public void onDisplayUrl(UrlData urlData) {
        scanState = IDLE;
        result = null;
        updateUI();
    }

    private void scanOrCancel() {
        if (scanState != IDLE) {
            scanState = IDLE;
        } else {
            scanState = CHECKING;
            new Thread(this::_scanUrl).start();
        }
        updateUI();
    }

    private void _scanUrl() {
        VirusTotalUtility.InternalResponse response;
        while (scanState != IDLE) {
            response = VirusTotalUtility.scanUrl(getUrl(), api_key.get(), getActivity());

            if (response != null) {
                result = response;
                scanState = IDLE;
                getActivity().runOnUiThread(this::updateUI);
                return;
            }

            scanState = SCANNING;
            getActivity().runOnUiThread(this::updateUI);
            try {
                Thread.sleep(RETRY_TIMEOUT);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                AndroidUtils.assertError("Interrupted while scanning URL", e);
                return;
            }
        }
    }

    private void updateUI() {
        if (scanState != IDLE) {
            btn_scan.setText(R.string.mVT_cancel);
            setResult(
                    getActivity().getString(scanState == SCANNING ? R.string.mVT_scanning : R.string.mStatus_checking),
                    0);
            btn_scan.setEnabled(true);
        } else {
            btn_scan.setText(R.string.mVT_scan);
            if (result == null) {
                setResult("", 0);
                btn_scan.setEnabled(true);
            } else {
                if (result.error != null) {
                    setResult(result.error, Color.TRANSPARENT);
                    btn_scan.setEnabled(true);
                } else {
                    btn_scan.setEnabled(false);
                    if (result.detectionsPositive > 2) {
                        setResult(getActivity().getString(R.string.mVT_badUrl, result.detectionsPositive,
                                result.detectionsTotal, result.date), R.color.bad);
                    } else if (result.detectionsPositive > 0) {
                        setResult(getActivity().getString(R.string.mVT_warningUrl, result.detectionsPositive,
                                result.detectionsTotal, result.date), R.color.warning);
                    } else {
                        setResult(getActivity().getString(R.string.mVT_goodUrl, result.detectionsTotal, result.date),
                                R.color.good);
                    }
                }
            }
        }
    }

    private void setResult(String message, int color) {
        txt_result.setText(message);
        if (color != 0) {
            AndroidUtils.setRoundedColor(color, txt_result);
        } else {
            AndroidUtils.clearRoundedColor(txt_result);
        }
    }

    private void showInfo(boolean debug) {
        if (result == null || result.error != null)
            return;

        new AlertDialog.Builder(getActivity())
                .setTitle(R.string.mVT_name)
                .setMessage(debug ? result.debugData : result.info)
                .setPositiveButton("virustotal.com", (dialog, which) -> setUrl(result.scanUrl))
                .setNeutralButton(debug ? "Abc: xyz" : "{...}", (dialog, which) -> showInfo(!debug))
                .setNegativeButton(R.string.close, null)
                .show();
    }
}
