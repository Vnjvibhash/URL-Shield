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

import android.animation.LayoutTransition;
import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import com.asvk.urlshield.utilities.generics.GenericPref.BoolPref;

/** Animations-related functionality */
public interface Animations {

    static BoolPref ANIMATIONS(Context cntx) {
        return new BoolPref("animations", true, cntx);
    }

    /** Enables animations on all views from this activity */
    static void enableAnimationsRecursively(Activity cntx) {
        if (ANIMATIONS(cntx).get())
            enableAnimationsRecursively(cntx.findViewById(android.R.id.content));
    }

    /** Enables animations from all views starting from this parent */
    static void enableAnimationsRecursively(View parent) {
        if (ANIMATIONS(parent.getContext()).get())
            _enableAnimationsRecursively(parent);
    }

    static void _enableAnimationsRecursively(View view) {
        if (view instanceof ViewGroup group) {
            var lt = new LayoutTransition();
            lt.enableTransitionType(LayoutTransition.CHANGING);
            group.setLayoutTransition(lt);

            for (var i = 0; i < group.getChildCount(); ++i)
                _enableAnimationsRecursively(group.getChildAt(i));
        }
    }
}
