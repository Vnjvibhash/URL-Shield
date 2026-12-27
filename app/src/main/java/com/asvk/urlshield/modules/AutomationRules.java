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

package com.asvk.urlshield.modules;

import static com.asvk.urlshield.utilities.methods.JavaUtils.valueOrDefault;

import android.app.Activity;
import android.content.Context;

import com.asvk.urlshield.R;
import com.asvk.urlshield.url.UrlData;
import com.asvk.urlshield.utilities.generics.GenericPref.BoolPref;
import com.asvk.urlshield.utilities.generics.JsonCatalog;
import com.asvk.urlshield.utilities.methods.AndroidUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils;
import com.asvk.urlshield.utilities.methods.JavaUtils.BiConsumer;
import com.asvk.urlshield.utilities.methods.JavaUtils.Consumer;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** The automation rules catalog and matcher */
public class AutomationRules extends JsonCatalog {

    /** Represents an available automation */
    public record Automation<T extends AModuleDialog>(
            String key, int description, BiConsumer<T, JSONObject> action) {
        public Automation(String key, int description, Consumer<T> action) {
            this(key, description, (dialog, ignoredArgs) -> action.accept(dialog));
        }
    }

    /** Represents an automation that matched a url */
    public record MatchedAutomation(List<String> actions, boolean stop, JSONObject args) {
    }

    /** Preference: automations availability */
    public static BoolPref AUTOMATIONS_ENABLED_PREF(Context cntx) {
        return new BoolPref("auto_enabled", true, cntx);
    }

    /** Preference: show error when automations fail */
    public static BoolPref AUTOMATIONS_ERROR_TOAST_PREF(Context cntx) {
        return new BoolPref("auto_error_toast", false, cntx);
    }

    public final BoolPref automationsEnabledPref;
    public final BoolPref automationsShowErrorToast;

    public AutomationRules(Activity cntx) {
        super(cntx, "automations", cntx.getString(R.string.auto_editor)
                + "\n\n- - - - - - - - - -\n\n"
                + getAvailableAutomations(cntx));

        automationsEnabledPref = AutomationRules.AUTOMATIONS_ENABLED_PREF(cntx);
        automationsShowErrorToast = AutomationRules.AUTOMATIONS_ERROR_TOAST_PREF(cntx);
    }

    @Override
    public JSONObject buildBuiltIn(Context cntx) throws JSONException {
        return new JSONObject()
                .put(cntx.getString(R.string.auto_rule_bitly), new JSONObject()
                        .put("regex", "https?://bit\\.ly/.*")
                        .put("action", "unshort")
                        .put("enabled", false))
                .put(cntx.getString(R.string.auto_rule_webhook), new JSONObject()
                        .put("regex", ".*")
                        .put("action", "webhook")
                        .put("enabled", false))
                .put(cntx.getString(R.string.auto_rule_toast), new JSONObject()
                        .put("regex", cntx.getString(R.string.vivekajee))
                        .put("action", "toast")
                        .put("args", new JSONObject()
                                .put("text", "👋🙂")));
    }

    /** Returns the automations that matched a specific [urlData] */
    public List<MatchedAutomation> check(UrlData urlData, Activity cntx) {
        var matches = new ArrayList<MatchedAutomation>();

        var catalog = getCatalog();
        for (var key : JavaUtils.toList(catalog.keys())) {
            try {
                var automation = catalog.getJSONObject(key);
                if (!automation.optBoolean("enabled", true))
                    continue;

                var referrer = AndroidUtils.getReferrer(cntx);
                if (referrer != null && JavaUtils.nonePresentMatch(
                        JavaUtils.parseArrayOrElement(automation.opt("referrer"), String.class), referrer::equals)) {
                    continue;
                }

                if (JavaUtils.nonePresentMatch(JavaUtils.parseArrayOrElement(automation.opt("regex"), String.class),
                        urlData.url::matches)) {
                    continue;
                }

                if (JavaUtils.anyMatch(JavaUtils.parseArrayOrElement(automation.opt("excludeRegex"), String.class),
                        urlData.url::matches)) {
                    continue;
                }

                matches.add(new MatchedAutomation(
                        JavaUtils.parseArrayOrElement(automation.opt("action"), String.class),
                        automation.optBoolean("stop"),
                        valueOrDefault(automation.optJSONObject("args"), new JSONObject())));
            } catch (Exception e) {
                AndroidUtils.assertError("Invalid automation", e);
            }
        }
        return matches;
    }

    /** Generates the list of available automation keys, as text. */
    private static String getAvailableAutomations(Context cntx) {
        var stringBuilder = new StringBuilder(cntx.getString(R.string.auto_available_prefix)).append("\n");

        for (var module : ModuleManager.getModules(true, cntx)) {
            var automations = module.getAutomations();
            if (automations.isEmpty())
                continue;

            stringBuilder.append("\n").append(cntx.getString(module.getName())).append(":\n");
            if (!ModuleManager.getEnabledPrefOfModule(module, cntx).get()) {
                stringBuilder.append("⚠ ").append(cntx.getString(R.string.auto_available_disabled)).append(" ⚠\n");
            }
            for (var automation : automations) {
                stringBuilder.append("- \"").append(automation.key()).append("\": ")
                        .append(cntx.getString(automation.description())).append("\n");
            }
        }

        return stringBuilder.toString();
    }
}
