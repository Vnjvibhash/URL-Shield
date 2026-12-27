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

package com.asvk.urlshield.utilities.wrappers;

import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.Interpolator;
import android.widget.ViewFlipper;

/**
 * Wraps ViewFlipper so previous/next scroll in opposing directions.
 */
public class FixedViewFlipper {

    private final ViewFlipper viewFlipper;

    private final Animation outToRight;
    private final Animation outToLeft;
    private final Animation inFromRight;
    private final Animation inFromLeft;

    public FixedViewFlipper(ViewFlipper viewFlipper) {
        this.viewFlipper = viewFlipper;

        Interpolator reverse = a -> 1 - a;
        outToRight = AnimationUtils.loadAnimation(viewFlipper.getContext(), android.R.anim.slide_out_right);
        outToLeft = AnimationUtils.loadAnimation(viewFlipper.getContext(), android.R.anim.slide_in_left);
        outToLeft.setInterpolator(reverse);
        inFromRight = AnimationUtils.loadAnimation(viewFlipper.getContext(), android.R.anim.slide_out_right);
        inFromRight.setInterpolator(reverse);
        inFromLeft = AnimationUtils.loadAnimation(viewFlipper.getContext(), android.R.anim.slide_in_left);
    }

    public void showPrevious() {
        viewFlipper.setInAnimation(inFromLeft);
        viewFlipper.setOutAnimation(outToRight);
        viewFlipper.showPrevious();
    }

    public void showNext() {
        viewFlipper.setInAnimation(inFromRight);
        viewFlipper.setOutAnimation(outToLeft);
        viewFlipper.showNext();
    }

    public int getDisplayedChild() {
        return viewFlipper.getDisplayedChild();
    }

    public int getChildCount() {
        return viewFlipper.getChildCount();
    }
}
