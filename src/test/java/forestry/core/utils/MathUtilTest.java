/*******************************************************************************
 * Copyright (c) 2011-2014 SirSengir. All rights reserved. This program and the accompanying materials are made
 * available under the terms of the GNU Lesser Public License v3 which accompanies this distribution, and is available
 * at http://www.gnu.org/licenses/lgpl-3.0.txt
 *
 * Various Contributors including, but not limited to: SirSengir (original work), CovertJaguar, Player, Binnie,
 * MysteriousAges
 ******************************************************************************/
package forestry.core.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MathUtilTest {

    @Test
    void safeAddAddsNormalValues() {
        assertEquals(3.75f, MathUtil.safeAdd(1.5f, 2.25f), 0.000001f);
    }

    @Test
    void safeAddClampsOverflowToMaxFloat() {
        assertEquals(Float.MAX_VALUE, MathUtil.safeAdd(Float.MAX_VALUE, Float.MAX_VALUE), 0.0f);
    }

    @Test
    void safeAddClampsUnderflowToNegativeMaxFloat() {
        assertEquals(-Float.MAX_VALUE, MathUtil.safeAdd(-Float.MAX_VALUE, -Float.MAX_VALUE), 0.0f);
    }

    @Test
    void safeMultiplyMultipliesNormalValues() {
        assertEquals(-6.0f, MathUtil.safeMultiply(3.0f, -2.0f), 0.000001f);
    }

    @Test
    void safeMultiplyClampsOverflowToMaxFloat() {
        assertEquals(Float.MAX_VALUE, MathUtil.safeMultiply(Float.MAX_VALUE, 2.0f), 0.0f);
    }

    @Test
    void safeMultiplyClampsUnderflowToNegativeMaxFloat() {
        assertEquals(-Float.MAX_VALUE, MathUtil.safeMultiply(-Float.MAX_VALUE, 2.0f), 0.0f);
    }

    @Test
    void safeMultiplyByZeroIsZero() {
        assertEquals(0.0f, MathUtil.safeMultiply(Float.MAX_VALUE, 0.0f), 0.0f);
    }

    @Test
    void safeAddInfiniteResultClampsToFloatRange() {
        assertEquals(Float.MAX_VALUE, MathUtil.safeAdd(Float.POSITIVE_INFINITY, 1.0f), 0.0f);
        assertEquals(-Float.MAX_VALUE, MathUtil.safeAdd(Float.NEGATIVE_INFINITY, -1.0f), 0.0f);
    }

    @Test
    void safeAddOppositeInfinitiesIsNaN() {
        assertTrue(Float.isNaN(MathUtil.safeAdd(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY)));
    }

    @Test
    void safeAddNaNIsNaN() {
        assertTrue(Float.isNaN(MathUtil.safeAdd(Float.NaN, 1.0f)));
        assertTrue(Float.isNaN(MathUtil.safeAdd(1.0f, Float.NaN)));
    }

    @Test
    void safeMultiplyInfiniteClampsToFloatRange() {
        assertEquals(Float.MAX_VALUE, MathUtil.safeMultiply(Float.POSITIVE_INFINITY, 2.0f), 0.0f);
        assertEquals(-Float.MAX_VALUE, MathUtil.safeMultiply(Float.POSITIVE_INFINITY, -2.0f), 0.0f);
        assertEquals(-Float.MAX_VALUE, MathUtil.safeMultiply(Float.NEGATIVE_INFINITY, 2.0f), 0.0f);
    }

    @Test
    void safeMultiplyInfiniteByZeroIsNaN() {
        assertTrue(Float.isNaN(MathUtil.safeMultiply(Float.POSITIVE_INFINITY, 0.0f)));
    }

    @Test
    void safeMultiplyNaNIsNaN() {
        assertTrue(Float.isNaN(MathUtil.safeMultiply(Float.NaN, 2.0f)));
        assertTrue(Float.isNaN(MathUtil.safeMultiply(2.0f, Float.NaN)));
    }
}
