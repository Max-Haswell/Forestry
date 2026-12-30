/*******************************************************************************
 * Copyright (c) 2011-2014 SirSengir. All rights reserved. This program and the accompanying materials are made
 * available under the terms of the GNU Lesser Public License v3 which accompanies this distribution, and is available
 * at http://www.gnu.org/licenses/lgpl-3.0.txt
 *
 * Various Contributors including, but not limited to: SirSengir (original work), CovertJaguar, Player, Binnie,
 * MysteriousAges
 ******************************************************************************/
package forestry.api.farming;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

class FarmDirectionTest {

    @Test
    void fromOrdinalReturnsMatchingValue() {
        assertEquals(FarmDirection.NORTH, FarmDirection.fromOrdinal(0));
        assertEquals(FarmDirection.EAST, FarmDirection.fromOrdinal(1));
        assertEquals(FarmDirection.SOUTH, FarmDirection.fromOrdinal(2));
        assertEquals(FarmDirection.WEST, FarmDirection.fromOrdinal(3));
    }

    @Test
    void fromOrdinalMatchesForgeDirection() {
        assertEquals(ForgeDirection.NORTH, FarmDirection.fromOrdinal(0).getForgeDirection());
        assertEquals(ForgeDirection.EAST, FarmDirection.fromOrdinal(1).getForgeDirection());
        assertEquals(ForgeDirection.SOUTH, FarmDirection.fromOrdinal(2).getForgeDirection());
        assertEquals(ForgeDirection.WEST, FarmDirection.fromOrdinal(3).getForgeDirection());
    }

    @Test
    void fromOrdinalFallsBackToNorthForOutOfRange() {
        assertEquals(FarmDirection.NORTH, FarmDirection.fromOrdinal(-1));
        assertEquals(FarmDirection.NORTH, FarmDirection.fromOrdinal(4));
        assertEquals(FarmDirection.NORTH, FarmDirection.fromOrdinal(Integer.MAX_VALUE));
    }
}
