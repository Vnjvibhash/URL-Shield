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

package com.asvk.urlshield.modules.companions;

import android.content.Context;
import android.view.Gravity;

import com.asvk.urlshield.R;
import com.asvk.urlshield.utilities.Enums;
import com.asvk.urlshield.utilities.generics.GenericPref;

public interface GravityPref {

    static GenericPref.EnumerationPref<VerticalPref> VERTICAL_PREF(Context cntx) {
        return new GenericPref.EnumerationPref<>("vertical_gravity", VerticalPref.DEFAULT, VerticalPref.class, cntx);
    }

    enum VerticalPref implements Enums.IdEnum, Enums.StringEnum {
        DEFAULT(0, Gravity.NO_GRAVITY, R.string.deviceDefault),
        TOP(1, Gravity.TOP, R.string.spin_top),
        CENTER(2, Gravity.CENTER_VERTICAL, R.string.spin_center),
        BOTTOM(3, Gravity.BOTTOM, R.string.spin_bottom),
        ;

        private final int id;
        private final int constant;
        private final int string;

        VerticalPref(int id, int constant, int string) {
            this.id = id;
            this.constant = constant;
            this.string = string;
        }

        @Override
        public int getId() {
            return id;
        }

        @Override
        public int getStringResource() {
            return string;
        }

        public int getConstant() {
            return constant;
        }
    }

    static GenericPref.EnumerationPref<HorizontalPref> HORIZONTAL_PREF(Context cntx) {
        return new GenericPref.EnumerationPref<>("horizontal_gravity", HorizontalPref.DEFAULT, HorizontalPref.class,
                cntx);
    }

    enum HorizontalPref implements Enums.IdEnum, Enums.StringEnum {
        DEFAULT(0, Gravity.NO_GRAVITY, R.string.deviceDefault),
        START(1, Gravity.START, R.string.spin_start),
        CENTER(2, Gravity.CENTER_HORIZONTAL, R.string.spin_center),
        END(3, Gravity.END, R.string.spin_end),
        ;

        private final int id;
        private final int constant;
        private final int string;

        HorizontalPref(int id, int constant, int string) {
            this.id = id;
            this.constant = constant;
            this.string = string;
        }

        @Override
        public int getId() {
            return id;
        }

        @Override
        public int getStringResource() {
            return string;
        }

        public int getConstant() {
            return constant;
        }
    }
}
