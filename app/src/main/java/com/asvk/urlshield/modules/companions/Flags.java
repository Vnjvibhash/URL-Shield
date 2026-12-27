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

package com.asvk.urlshield.modules.companions;

import android.annotation.SuppressLint;
import android.content.Intent;

import com.asvk.urlshield.modules.AModuleDialog;
import com.asvk.urlshield.utilities.methods.AndroidUtils;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Represents intent flags.
 */
public class Flags {

    /** Default flags (name, on/off). Default visibility is 'hidden' */
    public static final Map<String, Boolean> DEFAULT_STATE = Map.of(
            "ACTIVITY_NEW_TASK", true,
            "ACTIVITY_EXCLUDE_FROM_RECENTS", false
    );

    private static final Set<String> ALL_FLAGS = Set.of(
            "GRANT_READ_URI_PERMISSION",
            "GRANT_WRITE_URI_PERMISSION",
            "FROM_BACKGROUND",
            "DEBUG_LOG_RESOLUTION",
            "EXCLUDE_STOPPED_PACKAGES",
            "INCLUDE_STOPPED_PACKAGES",
            "GRANT_PERSISTABLE_URI_PERMISSION",
            "GRANT_PREFIX_URI_PERMISSION",
            "DIRECT_BOOT_AUTO",
            "IGNORE_EPHEMERAL",
            "ACTIVITY_NO_HISTORY",
            "ACTIVITY_SINGLE_TOP",
            "ACTIVITY_NEW_TASK",
            "ACTIVITY_MULTIPLE_TASK",
            "ACTIVITY_CLEAR_TOP",
            "ACTIVITY_FORWARD_RESULT",
            "ACTIVITY_PREVIOUS_IS_TOP",
            "ACTIVITY_EXCLUDE_FROM_RECENTS",
            "ACTIVITY_BROUGHT_TO_FRONT",
            "ACTIVITY_RESET_TASK_IF_NEEDED",
            "ACTIVITY_LAUNCHED_FROM_HISTORY",
            "ACTIVITY_NEW_DOCUMENT",
            "ACTIVITY_NO_USER_ACTION",
            "ACTIVITY_REORDER_TO_FRONT",
            "ACTIVITY_NO_ANIMATION",
            "ACTIVITY_CLEAR_TASK",
            "ACTIVITY_TASK_ON_HOME",
            "ACTIVITY_RETAIN_IN_RECENTS",
            "ACTIVITY_LAUNCH_ADJACENT",
            "ACTIVITY_MATCH_EXTERNAL",
            "ACTIVITY_REQUIRE_NON_BROWSER",
            "ACTIVITY_REQUIRE_DEFAULT"
    );

    private static final Map<String, Integer> compatibleFlags = new TreeMap<>();

    static {
        for (var flag : ALL_FLAGS) {
            try {
                compatibleFlags.put(flag, (Integer) Intent.class.getField("FLAG_" + flag).get(null));
            } catch (NoSuchFieldException ignored) {
            } catch (IllegalAccessException e) {
                AndroidUtils.assertError("Unable to get flag field", e);
            }
        }
    }

    public static Map<String, Integer> getCompatibleFlags() {
        return new TreeMap<>(compatibleFlags);
    }

    private int flags;

    public Flags() {
        this(0x00000000);
    }

    public Flags(int hex) {
        setFlags(hex);
    }

    public boolean isSet(String flagName) {
        var flag = compatibleFlags.get(flagName);
        return flag != null && (flags & flag) != 0;
    }

    public int getFlags() {
        return flags;
    }

    public void setFlags(int hex) {
        this.flags = hex;
    }

    public void setFlag(String flagName, boolean set) {
        var flag = compatibleFlags.get(flagName);
        if (flag != null) {
            if (set) {
                flags |= flag;
            } else {
                flags &= ~flag;
            }
        }
    }

    private static Integer toInteger(String text) {
        if (text != null && text.matches(REGEX)) {
            return Integer.parseInt(text.replaceAll("^0x", ""), BASE);
        } else {
            return null;
        }
    }

    private static String toHexString(int flags) {
        return "0x" + Integer.toString(flags, BASE);
    }

    private static final String DATA_FLAGS = "flagsEditor.flags";
    private static final String REGEX = "(0x)?[a-fA-F\\d]{1,8}";
    private static final int BASE = 16;

    /** Applies the custom (or default) flags to an intent */
    @SuppressLint("WrongConstant")
    public static void applyGlobalFlags(Intent intent, AModuleDialog instance) {
        var flags = toInteger(instance.getData(DATA_FLAGS));
        if (flags == null) {
            var computedFlags = new Flags(intent.getFlags());
            for (var flag_state : DEFAULT_STATE.entrySet()) {
                computedFlags.setFlag(flag_state.getKey(), flag_state.getValue());
            }
            flags = computedFlags.getFlags();
        }

        intent.setFlags(flags);
    }

    /** Stores the flags in GlobalData */
    public static void setGlobalFlags(Flags flags, AModuleDialog instance) {
        instance.putData(DATA_FLAGS, flags == null ? null : toHexString(flags.getFlags()));
    }
}
