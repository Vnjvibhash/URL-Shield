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

import com.asvk.urlshield.R;
import com.asvk.urlshield.utilities.Enums;

/** A generic size enum */
public enum Size implements Enums.IdEnum, Enums.StringEnum {
    NONE(0, R.string.none),
    SMALL(1, R.string.small),
    NORMAL(2, R.string.normal),
    BIG(3, R.string.big),
    ;

    private final int id;
    private final int string;

    Size(int id, int string) {
        this.id = id;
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
}
