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

import org.junit.jupiter.api.Test;

class ColourUtilTest {

    @Test
    void addRGBComponentsAddsToEachComponent() {
        assertEquals(0x152535, ColourUtil.addRGBComponents(0x102030, 5, 5, 5));
    }

    @Test
    void addRGBComponentsClampsOverflowAt255() {
        assertEquals(0xffffff, ColourUtil.addRGBComponents(0xffffff, 10, 10, 10));
    }

    @Test
    void multiplyRGBComponentsScalesEachComponent() {
        assertEquals(0x402010, ColourUtil.multiplyRGBComponents(0x804020, 0.5f));
    }

    @Test
    void multiplyRGBComponentsClampsOverflowAt255() {
        assertEquals(0xffffff, ColourUtil.multiplyRGBComponents(0xffffff, 2.0f));
    }

    @Test
    void multiplyRGBComponentsByZeroIsBlack() {
        assertEquals(0, ColourUtil.multiplyRGBComponents(0x804020, 0.0f));
    }

    @Test
    void addRGBComponentsClampsNegativeComponentsAtZero() {
        assertEquals(0, ColourUtil.addRGBComponents(0x102030, -20, -40, -60));
        assertEquals(0x002030, ColourUtil.addRGBComponents(0x102030, -20, 0, 0));
    }

    @Test
    void multiplyRGBComponentsClampsNegativeFactorAtZero() {
        assertEquals(0, ColourUtil.multiplyRGBComponents(0x804020, -1.0f));
    }
}
