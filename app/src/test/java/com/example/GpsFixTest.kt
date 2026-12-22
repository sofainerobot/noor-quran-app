package com.example

import com.example.prayer.LocationAndCompassHelper
import com.example.prayer.LocationDataset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GpsFixTest {
    @Test fun freshAccurateFixUsable() {
        assertTrue(LocationAndCompassHelper.isUsableFix(1_000_000L, 20f, 1_060_000L))
    }
    @Test fun staleFixRejected() {
        // A hours-old cached fix (stale الجزائر) must not replace بغلية.
        assertFalse(LocationAndCompassHelper.isUsableFix(0L, 20f, 3_600_000L))
    }
    @Test fun coarseFixRejected() {
        assertFalse(LocationAndCompassHelper.isUsableFix(1_000_000L, 20_000f, 1_010_000L))
    }
    @Test fun fallbackAcceptsIndoorCachedFix() {
        // 30-min-old, 8km-accuracy cached fix: strict rejects, fallback
        // accepts (city-level prayer times) instead of GPS never working.
        assertFalse(LocationAndCompassHelper.isUsableFix(0L, 8_000f, 1_800_000L))
        assertTrue(LocationAndCompassHelper.isFallbackFix(0L, 8_000f, 1_800_000L))
    }
    @Test fun fallbackRejectsAncientOrWildFix() {
        assertFalse(LocationAndCompassHelper.isFallbackFix(0L, 20f, 3 * 3_600_000L))
        assertFalse(LocationAndCompassHelper.isFallbackFix(0L, 60_000f, 60_000L))
    }
    @Test fun explicitPressRunsAfterPermissionDespiteManualCity() {
        assertTrue(LocationAndCompassHelper.shouldRunGpsAfterPermission(true, true, true))
        assertTrue(LocationAndCompassHelper.shouldRunGpsAfterPermission(true, false, false))
        assertFalse(LocationAndCompassHelper.shouldRunGpsAfterPermission(true, false, true))
        assertFalse(LocationAndCompassHelper.shouldRunGpsAfterPermission(false, true, false))
    }
    @Test fun bestAvailableTierAcceptsOldFixRejectsAncient() {
        assertTrue(LocationAndCompassHelper.isBestAvailableFix(0L, 30_000f, 24 * 3_600_000L))
        assertFalse(LocationAndCompassHelper.isBestAvailableFix(0L, 20f, 8 * 24 * 3_600_000L))
        assertFalse(LocationAndCompassHelper.isBestAvailableFix(0L, 200_000f, 60_000L))
    }
    @Test fun baghliaNearestDistanceSane() {
        // Baghlia (36.72, 3.78) to Algiers (36.75, 3.06) is ~64 km:
        // nearest-commune naming must not collapse it to the capital.
        val d = LocationDataset.distanceKm(36.72, 3.78, 36.7538, 3.0588)
        assertEquals(64.0, d, 5.0)
        assertEquals(0.0, LocationDataset.distanceKm(36.72, 3.78, 36.72, 3.78), 0.01)
    }
}
