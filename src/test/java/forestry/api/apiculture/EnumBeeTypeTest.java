/*******************************************************************************
 * Copyright (c) 2011-2014 SirSengir. All rights reserved. This program and the accompanying materials are made
 * available under the terms of the GNU Lesser Public License v3 which accompanies this distribution, and is available
 * at http://www.gnu.org/licenses/lgpl-3.0.txt
 *
 * Various Contributors including, but not limited to: SirSengir (original work), CovertJaguar, Player, Binnie,
 * MysteriousAges
 ******************************************************************************/
package forestry.api.apiculture;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EnumBeeTypeTest {

    @Test
    void fromOrdinalReturnsMatchingValue() {
        assertEquals(EnumBeeType.DRONE, EnumBeeType.fromOrdinal(0));
        assertEquals(EnumBeeType.PRINCESS, EnumBeeType.fromOrdinal(1));
        assertEquals(EnumBeeType.QUEEN, EnumBeeType.fromOrdinal(2));
        assertEquals(EnumBeeType.LARVAE, EnumBeeType.fromOrdinal(3));
        assertEquals(EnumBeeType.NONE, EnumBeeType.fromOrdinal(4));
    }

    @Test
    void fromOrdinalFallsBackToNoneForOutOfRange() {
        assertEquals(EnumBeeType.NONE, EnumBeeType.fromOrdinal(-1));
        assertEquals(EnumBeeType.NONE, EnumBeeType.fromOrdinal(5));
        assertEquals(EnumBeeType.NONE, EnumBeeType.fromOrdinal(Integer.MAX_VALUE));
    }
}
