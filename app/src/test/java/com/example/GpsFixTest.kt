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
    @Test fun baghliaNearestDistanceSane() {
        // Baghlia (36.72, 3.78) to Algiers (36.75, 3.06) is ~64 km:
        // nearest-commune naming must not collapse it to the capital.
        val d = LocationDataset.distanceKm(36.72, 3.78, 36.7538, 3.0588)
        assertEquals(64.0, d, 5.0)
        assertEquals(0.0, LocationDataset.distanceKm(36.72, 3.78, 36.72, 3.78), 0.01)
    }
}
