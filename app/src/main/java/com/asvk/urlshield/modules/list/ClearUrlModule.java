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

import static com.asvk.urlshield.utilities.methods.AndroidUtils.getStringWithPlaceholder;
import static com.asvk.urlshield.utilities.methods.UrlUtils.decode;

import android.content.Context;
import android.util.Pair;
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
import com.asvk.urlshield.modules.companions.ClearUrlCatalog;
import com.asvk.urlshield.url.UrlData;
import com.asvk.urlshield.utilities.generics.GenericPref.BoolPref;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils.Function;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** This module clears the url using the ClearUrls catalog */
public class ClearUrlModule extends AModuleData {

    public static BoolPref REFERRAL_PREF(Context cntx) {
        return new BoolPref("clearurl_referral", false, cntx);
    }

    public static BoolPref VERBOSE_PREF(Context cntx) {
        return new BoolPref("clearurl_verbose", false, cntx);
    }

    public static BoolPref AUTO_PREF(Context cntx) {
        return new BoolPref("clearurl_auto", false, cntx);
    }

    @Override
    public String getId() {
        return "clearUrl";
    }

    @Override
    public int getName() {
        return R.string.mClear_name;
    }

    @Override
    public AModuleDialog getDialog(MainDialog cntx) {
        return new ClearUrlDialog(cntx);
    }

    @Override
    public AModuleConfig getConfig(ModulesActivity cntx) {
        return new ClearUrlConfig(cntx);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<AutomationRules.Automation<AModuleDialog>> getAutomations() {
        return (List<AutomationRules.Automation<AModuleDialog>>) (List<?>) ClearUrlDialog.AUTOMATIONS;
    }
}

class ClearUrlConfig extends AModuleConfig {

    private final BoolPref allowReferral;
    private final BoolPref verbose;
    private final BoolPref auto;

    private final ClearUrlCatalog catalog;

    public ClearUrlConfig(ModulesActivity activity) {
        super(activity);
        allowReferral = ClearUrlModule.REFERRAL_PREF(activity);
        verbose = ClearUrlModule.VERBOSE_PREF(activity);
        auto = ClearUrlModule.AUTO_PREF(activity);
        catalog = new ClearUrlCatalog(activity);
    }

    @Override
    public int getLayoutId() {
        return R.layout.config_clearurls;
    }

    @Override
    public void onInitialize(View views) {
        allowReferral.attachToSwitch(views.findViewById(R.id.referral));
        verbose.attachToSwitch(views.findViewById(R.id.verbose));
        auto.attachToSwitch(views.findViewById(R.id.auto));

        views.findViewById(R.id.update).setOnClickListener(v -> catalog.showUpdater());
        views.findViewById(R.id.edit).setOnClickListener(v -> catalog.showEditor());

        views.<TextView>findViewById(R.id.tm)
                .setText(getStringWithPlaceholder(getActivity(), R.string.mClear_tm, R.string.clearRules_url));
    }
}

class ClearUrlDialog extends AModuleDialog {

    static final List<AutomationRules.Automation<ClearUrlDialog>> AUTOMATIONS = List.of();

    public static final String CLEARED = "clearUrl.cleared";

    private final BoolPref allowReferral;
    private final BoolPref verbose;
    private final BoolPref auto;

    private final List<Pair<String, JSONObject>> rules;
    private TextView info;
    private Button fix;

    private String cleared = null;
    private Data data = null;

    public ClearUrlDialog(MainDialog dialog) {
        super(dialog);
        allowReferral = ClearUrlModule.REFERRAL_PREF(dialog);
        verbose = ClearUrlModule.VERBOSE_PREF(dialog);
        auto = ClearUrlModule.AUTO_PREF(dialog);

        rules = ClearUrlCatalog.getRules(getActivity());
    }

    @Override
    public int getLayoutId() {
        return R.layout.button_text;
    }

    @Override
    public void onInitialize(View views) {
        info = views.findViewById(R.id.text);
        fix = views.findViewById(R.id.button);
        fix.setText(R.string.mClear_clear);
        fix.setOnClickListener(v -> clear());
    }

    @Override
    public void onModifyUrl(UrlData urlData, Function<UrlData, Boolean> setNewUrl) {
        cleared = urlData.url;
        data = new Data();

        if (urlData.getData(CLEARED) != null) {
            data.addInfo(R.string.mClear_cleared);
            data.setColor(R.color.good);
        }

        whileProvider: for (Pair<String, JSONObject> rule : rules) {
            String provider = rule.first;
            JSONObject providerData = rule.second;
            try {
                if (!matcher(providerData.getString("urlPattern"), cleared).find()) {
                    continue;
                }

                if (verbose.get())
                    data.addInfo(R.string.mClear_matches, provider);

                if (providerData.optBoolean("completeProvider", false)) {
                    data.addInfo(R.string.mClear_blocked);
                    data.setColor(R.color.bad);
                    continue;
                }

                if (providerData.has("exceptions")) {
                    JSONArray exceptions = providerData.getJSONArray("exceptions");
                    for (int i = 0; i < exceptions.length(); i++) {
                        String exception = exceptions.getString(i);
                        if (matcher(exception, cleared).find()) {
                            if (verbose.get())
                                data.addInfo(R.string.mClear_exception, exception);
                            continue whileProvider;
                        }
                    }
                }

                if (providerData.has("redirections")) {
                    JSONArray redirections = providerData.getJSONArray("redirections");
                    for (int i = 0; i < redirections.length(); i++) {
                        String redirection = redirections.getString(i);
                        Matcher matcher = Pattern.compile(redirection).matcher(cleared);
                        if (matcher.find() && matcher.groupCount() >= 1) {
                            if (providerData.optBoolean("forceRedirection", false)) {
                                data.addInfo(R.string.mClear_forcedRedirection);
                            } else {
                                data.addInfo(R.string.mClear_redirection);
                            }
                            if (verbose.get())
                                data.addDetails(redirection);
                            cleared = decodeURIComponent(matcher.group(1));
                            data.setColor(R.color.warning);
                            continue whileProvider;
                        }
                    }
                }

                if (providerData.has("rawRules")) {
                    JSONArray rawRules = providerData.getJSONArray("rawRules");
                    for (int i = 0; i < rawRules.length(); i++) {
                        String rawRule = rawRules.getString(i);
                        Matcher matcher = matcher(rawRule, cleared);
                        if (matcher.find()) {
                            cleared = matcher.replaceAll("");
                            data.addInfo(R.string.mClear_rawRule);
                            if (verbose.get())
                                data.addDetails(rawRule);
                            data.setColor(R.color.warning);
                        }
                    }
                }

                if (providerData.has("rules")) {
                    JSONArray paths = providerData.getJSONArray("rules");
                    for (int i = 0; i < paths.length(); i++) {
                        String path = "([?&#])" + paths.getString(i) + "=[^&#]*";
                        Matcher matcher = matcher(path, cleared);
                        while (matcher.find()) {
                            cleared = matcher.replaceFirst("$1");
                            matcher.reset(cleared);
                            data.addInfo(R.string.mClear_rule);
                            if (verbose.get())
                                data.addDetails(paths.getString(i));
                            data.setColor(R.color.warning);
                        }
                    }
                }

                if (!allowReferral.get() && providerData.has("referralMarketing")) {
                    JSONArray referrals = providerData.getJSONArray("referralMarketing");
                    for (int i = 0; i < referrals.length(); i++) {
                        String referral = "([?&#])" + referrals.getString(i) + "=[^&#]*";
                        Matcher matcher = matcher(referral, cleared);
                        while (matcher.find()) {
                            cleared = matcher.replaceFirst("$1");
                            matcher.reset(cleared);
                            data.addInfo(R.string.mClear_referral);
                            if (verbose.get())
                                data.addDetails(referrals.getString(i));
                            data.setColor(R.color.warning);
                        }
                    }
                }

                if (!cleared.equals(urlData.url)) {
                    cleared = cleared
                            .replaceAll("\\?&+", "?")
                            .replaceAll("\\?#", "#")
                            .replaceAll("\\?$", "")
                            .replaceAll("&&+", "&")
                            .replaceAll("&#", "#")
                            .replaceAll("&$", "")
                            .replaceAll("#&+", "#")
                            .replaceAll("#$", "");

                    if (!cleared.matches("^https?://.*")) {
                        cleared = "http://" + cleared;
                    }
                }
            } catch (JSONException | UnsupportedEncodingException e) {
                AndroidUtils.assertError("Invalid rule", e);
                if (verbose.get()) {
                    data.addInfo(R.string.mClear_error);
                    data.addDetails(provider);
                }
            }
        }

        if (!cleared.equals(urlData.url)) {
            if (auto.get())
                if (setNewUrl.apply(new UrlData(cleared).putData(CLEARED, CLEARED)))
                    return;

            data.enabled = true;
            if (verbose.get()) {
                data.info += "\n\n -> " + cleared;
            }
        }
    }

    @Override
    public void onDisplayUrl(UrlData urlData) {
        fix.setEnabled(data.enabled);

        if (data.info.isEmpty()) {
            info.setText(R.string.mClear_noRules);
            setVisibility(false);
        } else {
            info.setText(data.info);
            setVisibility(true);
        }
        if (data.color != 0)
            AndroidUtils.setRoundedColor(data.color, info);
        else
            AndroidUtils.clearRoundedColor(info);
    }

    private class Data {
        public boolean enabled = false;
        String info = "";
        int color = 0;

        void setColor(int newColor) {
            if (color == R.color.bad && newColor == R.color.warning)
                return;
            color = newColor;
        }

        void addInfo(int line, Object... formatArgs) {
            if (!info.isEmpty())
                info += "\n";
            info += getActivity().getString(line, formatArgs);
        }

        void addDetails(String detail) {
            info += ": " + detail;
        }
    }

    private void clear() {
        if (cleared != null)
            setUrl(new UrlData(cleared).putData(CLEARED, CLEARED));
    }

    private static String decodeURIComponent(String text) throws UnsupportedEncodingException {
        var result = new StringBuilder();
        var parts = text.split("\\+");
        for (var part : parts) {
            if (result.length() != 0)
                result.append('+');
            result.append(decode(part));
        }
        return result.toString();
    }

    private static Matcher matcher(String regex, String input) {
        return Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(input);
    }
}
