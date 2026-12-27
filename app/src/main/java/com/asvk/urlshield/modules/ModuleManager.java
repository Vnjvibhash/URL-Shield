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

import android.content.Context;

import com.asvk.urlshield.modules.list.ChangeLogModule;
import com.asvk.urlshield.modules.list.ClearUrlModule;
import com.asvk.urlshield.modules.list.DebugModule;
import com.asvk.urlshield.modules.list.DrawerModule;
import com.asvk.urlshield.modules.list.FlagsModule;
import com.asvk.urlshield.modules.list.HistoryModule;
import com.asvk.urlshield.modules.list.HostsModule;
import com.asvk.urlshield.modules.list.LogModule;
import com.asvk.urlshield.modules.list.OpenModule;
import com.asvk.urlshield.modules.list.PatternModule;
import com.asvk.urlshield.modules.list.RedirectModule;
import com.asvk.urlshield.modules.list.RemoveQueriesModule;
import com.asvk.urlshield.modules.list.StatusModule;
import com.asvk.urlshield.modules.list.TextInputModule;
import com.asvk.urlshield.modules.list.UnshortenModule;
import com.asvk.urlshield.modules.list.UriPartsModule;
import com.asvk.urlshield.modules.list.VirusTotalModule;
import com.asvk.urlshield.modules.list.WebhookModule;
import com.asvk.urlshield.utilities.generics.GenericPref.BoolPref;
import com.asvk.urlshield.utilities.generics.GenericPref.ListStringPref;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Manager of all the modules */
public class ModuleManager {

    private static final List<AModuleData> modules = new ArrayList<>();

    static {
        modules.add(new LogModule());
        modules.add(new TextInputModule());

        modules.add(new HistoryModule());
        modules.add(new StatusModule());
        modules.add(new UnshortenModule());
        modules.add(new VirusTotalModule());
        modules.add(new ClearUrlModule());
        modules.add(new RemoveQueriesModule());
        modules.add(new UriPartsModule());
        modules.add(new PatternModule());
        modules.add(new HostsModule());
        modules.add(new WebhookModule());
        // new modules enabled by default should preferably be added directly above this
        // line
        modules.add(new RedirectModule());
        modules.add(new FlagsModule());
        modules.add(new DebugModule());

        modules.add(new OpenModule());
        modules.add(new ChangeLogModule());

        // by default the drawer module should not hide other modules, so it must be the
        // last
        modules.add(new DrawerModule());
    }

    /** Order of the modules */
    public static ListStringPref ORDER_PREF(Context cntx) {
        List<String> ids = new ArrayList<>(modules.size());
        for (AModuleData module : modules) {
            ids.add(0, module.getId());
        }
        return new ListStringPref("order", ";", ids, cntx);
    }

    private static final String ENABLED_PREF_SUFFIX = "_en";

    /** Returns a preference to indicate if a specific module is enabled or not */
    public static BoolPref getEnabledPrefOfModule(AModuleData module, Context cntx) {
        return new BoolPref(module.getId() + ENABLED_PREF_SUFFIX, module.isEnabledByDefault(), cntx);
    }

    private static final String DECORATIONS_PREF_SUFFIX = "_decorate";

    /**
     * Returns a preference to indicate if decorations are shown or not for a
     * specific module
     */
    public static BoolPref getDecorationsPrefOfModule(AModuleData module, Context cntx) {
        return new BoolPref(module.getId() + DECORATIONS_PREF_SUFFIX, false, cntx);
    }

    /**
     * Returns the uninitialized modules based on the user order.
     */
    public static List<AModuleData> getModules(boolean includeDisabled, Context cntx) {
        List<AModuleData> availableModules = new ArrayList<>();

        for (AModuleData module : modules) {
            if (includeDisabled || getEnabledPrefOfModule(module, cntx).get()) {
                availableModules.add(module);
            }
        }

        List<String> order = ORDER_PREF(cntx).get();
        int insertion = order.indexOf(DebugModule.ID);
        Collections.sort(availableModules, (a, b) -> {
            int posA = order.contains(a.getId()) ? order.indexOf(a.getId()) : insertion;
            int posB = order.contains(b.getId()) ? order.indexOf(b.getId()) : insertion;
            return posB - posA;
        });

        return availableModules;
    }

    /** returns all the modules ids in the order they should be */
    public static List<String> getOrderedModulesId(Context cntx) {
        List<AModuleData> ordered = getModules(true, cntx);
        List<String> ids = new ArrayList<>();
        for (AModuleData module : ordered) {
            ids.add(module.getId());
        }
        return ids;
    }
}
