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

import static com.asvk.urlshield.utilities.methods.JavaUtils.sUTF_8;
import static com.asvk.urlshield.utilities.methods.UrlUtils.decode;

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
import com.asvk.urlshield.modules.companions.PatternCatalog;
import com.asvk.urlshield.url.UrlData;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.Inflater;
import com.asvk.urlshield.utilities.methods.JavaUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils.Function;
import com.asvk.urlshield.utilities.wrappers.RegexFix;

import org.json.JSONArray;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;

/** This module checks for regex patterns in the url */
public class PatternModule extends AModuleData {

    @Override
    public String getId() {
        return "pattern";
    }

    @Override
    public int getName() {
        return R.string.mPttrn_name;
    }

    @Override
    public AModuleDialog getDialog(MainDialog cntx) {
        return new PatternDialog(cntx);
    }

    @Override
    public AModuleConfig getConfig(ModulesActivity cntx) {
        return new PatternConfig(cntx);
    }
}

class PatternConfig extends AModuleConfig {

    private final PatternCatalog catalog;

    public PatternConfig(ModulesActivity cntx) {
        super(cntx);
        catalog = new PatternCatalog(cntx);
    }

    @Override
    public int getLayoutId() {
        return R.layout.config_patterns;
    }

    @Override
    public void onInitialize(View views) {
        views.findViewById(R.id.edit).setOnClickListener(v -> catalog.showEditor());
        views.<TextView>findViewById(R.id.user_content)
                .setText(getActivity().getString(
                        R.string.mPttrn_userContent,
                        "https://github.com/Vnjvibhash/URL-Shield/wiki/Custom-patterns"));
        RegexFix.attachSetting(views.findViewById(R.id.regex_fix));
    }
}

class PatternDialog extends AModuleDialog {
    private static final String APPLIED = "pattern.applied";
    private static final Pattern ALL_MATCH = Pattern.compile("^.*$");

    private TextView txt_noPatterns;
    private LinearLayout box;

    private final PatternCatalog catalog;
    private final RegexFix regexFix;

    private final List<Message> messages = new ArrayList<>();

    public PatternDialog(MainDialog dialog) {
        super(dialog);
        catalog = new PatternCatalog(dialog);
        regexFix = new RegexFix(dialog);
    }

    @Override
    public int getLayoutId() {
        return R.layout.dialog_pattern;
    }

    @Override
    public void onInitialize(View views) {
        txt_noPatterns = views.findViewById(R.id.pattern);
        box = views.findViewById(R.id.box);
    }

    @Override
    public void onModifyUrl(UrlData urlData, Function<UrlData, Boolean> setNewUrl) {
        messages.clear();

        var patterns = catalog.getCatalog();
        for (var pattern : JavaUtils.toList(patterns.keys())) {
            var url = urlData.url;
            try {
                var data = patterns.optJSONObject(pattern);
                var message = new Message(pattern);

                if (data == null)
                    continue;
                if (!data.optBoolean("enabled", true))
                    continue;

                if (data.optBoolean("encode")) {
                    url = URLEncoder.encode(url, sUTF_8);
                }

                var regexMatcher = ALL_MATCH.matcher(url);
                for (var regex : JavaUtils.parseArrayOrElement(data.opt("regex"), String.class)) {
                    regexMatcher = Pattern.compile(regex).matcher(url);
                    if (regexMatcher.find()) {
                        break;
                    } else {
                        regexMatcher = null;
                    }
                }
                if (regexMatcher != null && data.has("excludeRegex")) {
                    for (var exclusions : JavaUtils.parseArrayOrElement(data.get("excludeRegex"), String.class)) {
                        if (Pattern.compile(exclusions).matcher(url).find()) {
                            regexMatcher = null;
                            break;
                        }
                    }
                }

                if (regexMatcher != null) {
                    message.matches = true;

                    String replacement = null;
                    var replacements = data.opt("replacement");
                    if (replacements != null) {
                        if (replacements instanceof JSONArray replacementsArray) {
                            replacement = replacementsArray.getString(new Random().nextInt(replacementsArray.length()));
                        } else {
                            replacement = replacements.toString();
                        }
                    }

                    if (replacement != null) {
                        message.newUrl = regexFix.replaceAll(url, regexMatcher, replacement);

                        if (data.optBoolean("decode")) {
                            message.newUrl = decode(message.newUrl);
                        }

                        if (data.optBoolean("automatic")) {
                            if (setNewUrl.apply(new UrlData(message.newUrl).putData(APPLIED + pattern, pattern)))
                                return;
                        }
                    }
                }

                if (message.matches)
                    messages.add(message);
            } catch (Exception e) {
                AndroidUtils.assertError("Invalid pattern", e);
            }
        }
    }

    @Override
    public void onDisplayUrl(UrlData urlData) {
        box.removeAllViews();

        for (var entry : urlData.getDataByPrefix(APPLIED)) {
            addMessage(true, new Message(entry));
        }
        for (var message : messages) {
            addMessage(false, message);
        }

        if (box.getChildCount() == 0) {
            txt_noPatterns.setVisibility(View.VISIBLE);
            setVisibility(false);
        } else {
            txt_noPatterns.setVisibility(View.GONE);
            setVisibility(true);
        }
    }

    private void addMessage(boolean applied, Message message) {
        View row = Inflater.inflate(R.layout.button_text, box);

        TextView text = row.findViewById(R.id.text);
        text.setText(applied
                ? getActivity().getString(R.string.mPttrn_fixed, message.pattern)
                : message.pattern);
        AndroidUtils.setRoundedColor(message.matches ? R.color.warning : R.color.good, text);

        Button fix = row.findViewById(R.id.button);
        fix.setText(R.string.mPttrn_fix);
        fix.setEnabled(message.newUrl != null);
        if (message.newUrl != null)
            fix.setOnClickListener(
                    v -> setUrl(new UrlData(message.newUrl).putData(APPLIED + message.pattern, message.pattern)));
    }

    private static class Message {
        final String pattern;
        public boolean matches = false;
        String newUrl = null;

        public Message(String pattern) {
            this.pattern = pattern;
        }
    }
}
