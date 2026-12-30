/*******************************************************************************
 * Copyright (c) 2011-2014 SirSengir. All rights reserved. This program and the accompanying materials are made
 * available under the terms of the GNU Lesser Public License v3 which accompanies this distribution, and is available
 * at http://www.gnu.org/licenses/lgpl-3.0.txt
 *
 * Various Contributors including, but not limited to: SirSengir (original work), CovertJaguar, Player, Binnie,
 * MysteriousAges
 ******************************************************************************/
package forestry.core.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;

import org.junit.jupiter.api.Test;

import forestry.api.farming.FarmDirection;

class DataInputStreamForestryTest {

    private static FarmDirection readFarmDirection(int... bytes) throws Exception {
        byte[] data = new byte[bytes.length];
        for (int i = 0; i < bytes.length; i++) {
            data[i] = (byte) bytes[i];
        }
        DataInputStreamForestry stream = new DataInputStreamForestry(new ByteArrayInputStream(data));
        return stream.readEnum(FarmDirection.VALUES);
    }

    @Test
    void readEnumReturnsMatchingValue() throws Exception {
        assertEquals(FarmDirection.NORTH, readFarmDirection(0));
        assertEquals(FarmDirection.SOUTH, readFarmDirection(2));
        assertEquals(FarmDirection.WEST, readFarmDirection(3));
    }

    @Test
    void readEnumFallsBackForTooLargeOrdinal() throws Exception {
        assertEquals(FarmDirection.NORTH, readFarmDirection(100));
    }

    @Test
    void readEnumFallsBackForNegativeOrdinal() throws Exception {
        assertEquals(FarmDirection.NORTH, readFarmDirection(0xFF));
    }
}
