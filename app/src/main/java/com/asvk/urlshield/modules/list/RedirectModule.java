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

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.asvk.urlshield.R;
import com.asvk.urlshield.activities.ModulesActivity;
import com.asvk.urlshield.dialogs.MainDialog;
import com.asvk.urlshield.modules.AModuleConfig;
import com.asvk.urlshield.modules.AModuleData;
import com.asvk.urlshield.modules.AModuleDialog;
import com.asvk.urlshield.modules.companions.RedirectCatalog;
import com.asvk.urlshield.modules.companions.RedirectVisualEditor;
import com.asvk.urlshield.url.UrlData;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils.Function;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/**
 * Redirects URLs by replacing the host according to user-defined rules.
 */
public class RedirectModule extends AModuleData {

    @Override
    public String getId() {
        return "redirect";
    }

    @Override
    public int getName() {
        return R.string.mRedir_name;
    }

    @Override
    public boolean isEnabledByDefault() {
        return false;
    }

    @Override
    public AModuleDialog getDialog(MainDialog cntx) {
        return new RedirectDialog(cntx);
    }

    @Override
    public AModuleConfig getConfig(ModulesActivity cntx) {
        return new RedirectConfig(cntx);
    }
}

class RedirectDialog extends AModuleDialog {

    private final RedirectCatalog catalog;
    private LinearLayout box;

    private final List<PendingRedirect> pending = new ArrayList<>();

    public RedirectDialog(MainDialog dialog) {
        super(dialog);
        catalog = new RedirectCatalog(dialog);
    }

    @Override
    public int getLayoutId() {
        return R.layout.dialog_redirect;
    }

    @Override
    public void onInitialize(View views) {
        box = views.findViewById(R.id.box);
    }

    @Override
    public void onPrepareUrl(UrlData urlData) {
        pending.clear();
    }

    @Override
    public void onModifyUrl(UrlData urlData, Function<UrlData, Boolean> setNewUrl) {
        var uri = Uri.parse(urlData.url);
        var host = uri.getHost();
        if (host == null)
            return;

        var rules = catalog.getCatalog();
        for (var key : JavaUtils.toList(rules.keys())) {
            try {
                var data = rules.getJSONObject(key);
                var from = data.optString("from");
                var to = data.optString("to");
                if (from.isEmpty() || to.isEmpty())
                    continue;

                if (!from.equalsIgnoreCase(host))
                    continue;

                var newUrl = uri.buildUpon().authority(to).build().toString();

                if (data.optBoolean("auto")) {
                    if (setNewUrl.apply(new UrlData(newUrl)))
                        return;
                } else {
                    pending.add(new PendingRedirect(key, newUrl));
                }
            } catch (JSONException e) {
                AndroidUtils.assertError("Invalid rule", e);
            }
        }
    }

    @Override
    public void onDisplayUrl(UrlData urlData) {
        box.removeAllViews();

        if (!pending.isEmpty()) {
            setVisibility(true);
            for (var pendingRedirect : pending) {
                var row = LayoutInflater.from(getActivity()).inflate(R.layout.button_text, box, false);
                var btn = row.<Button>findViewById(R.id.button);
                var txt = row.<TextView>findViewById(R.id.text);
                btn.setText(R.string.mRedir_apply);
                txt.setText(pendingRedirect.label);
                var urlToApply = pendingRedirect.newUrl;
                btn.setOnClickListener(v -> setUrl(urlToApply));
                box.addView(row);
            }
        } else {
            setVisibility(false);
        }
    }

    private record PendingRedirect(String label, String newUrl) {
    }
}

class RedirectConfig extends AModuleConfig {

    private final RedirectCatalog catalog;

    public RedirectConfig(ModulesActivity activity) {
        super(activity);
        catalog = new RedirectCatalog(activity);
    }

    @Override
    public int getLayoutId() {
        return R.layout.config_redirect;
    }

    @Override
    public void onInitialize(View views) {
        views.findViewById(R.id.add).setOnClickListener(v -> new RedirectVisualEditor(getActivity()).showEditor());
        views.findViewById(R.id.json).setOnClickListener(v -> catalog.showEditor());
    }
}
