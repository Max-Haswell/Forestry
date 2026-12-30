/*******************************************************************************
 * Copyright (c) 2011-2014 SirSengir. All rights reserved. This program and the accompanying materials are made
 * available under the terms of the GNU Lesser Public License v3 which accompanies this distribution, and is available
 * at http://www.gnu.org/licenses/lgpl-3.0.txt
 *
 * Various Contributors including, but not limited to: SirSengir (original work), CovertJaguar, Player, Binnie,
 * MysteriousAges
 ******************************************************************************/
package forestry.core.access;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EnumAccessTest {

    @Test
    void fromOrdinalReturnsMatchingValue() {
        assertEquals(EnumAccess.SHARED, EnumAccess.fromOrdinal(0));
        assertEquals(EnumAccess.VIEWABLE, EnumAccess.fromOrdinal(1));
        assertEquals(EnumAccess.PRIVATE, EnumAccess.fromOrdinal(2));
    }

    @Test
    void fromOrdinalFallsBackToSharedForNegative() {
        assertEquals(EnumAccess.SHARED, EnumAccess.fromOrdinal(-1));
        assertEquals(EnumAccess.SHARED, EnumAccess.fromOrdinal(Integer.MIN_VALUE));
    }

    @Test
    void fromOrdinalFallsBackToSharedForTooLarge() {
        assertEquals(EnumAccess.SHARED, EnumAccess.fromOrdinal(3));
        assertEquals(EnumAccess.SHARED, EnumAccess.fromOrdinal(Integer.MAX_VALUE));
    }
}
