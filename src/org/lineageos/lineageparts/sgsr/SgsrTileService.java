/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.lineageparts.sgsr;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class SgsrTileService extends TileService {
    @Override
    public void onStartListening() {
        update(Sgsr.isEnabled());
    }

    @Override
    public void onClick() {
        final boolean enabled = !Sgsr.isEnabled();
        Sgsr.setEnabled(enabled);
        update(enabled);
    }

    private void update(boolean enabled) {
        final Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        tile.setState(enabled ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.updateTile();
    }
}
