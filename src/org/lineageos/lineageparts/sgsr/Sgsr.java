/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.lineageparts.sgsr;

import android.os.SystemProperties;

final class Sgsr {
    // Read by SurfaceFlinger and RenderEngine.
    private static final String PROPERTY = "persist.sys.sf.sgsr";

    static boolean isEnabled() {
        return SystemProperties.getBoolean(PROPERTY, true);
    }

    static void setEnabled(boolean enabled) {
        SystemProperties.set(PROPERTY, Boolean.toString(enabled));
    }
}
