/*******************************************************************************
 * Copyright (c) 2011-2014 SirSengir. All rights reserved. This program and the accompanying materials are made
 * available under the terms of the GNU Lesser Public License v3 which accompanies this distribution, and is available
 * at http://www.gnu.org/licenses/lgpl-3.0.txt
 *
 * Various Contributors including, but not limited to: SirSengir (original work), CovertJaguar, Player, Binnie,
 * MysteriousAges
 ******************************************************************************/
package forestry.core.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.util.Properties;

import org.junit.jupiter.api.Test;

class FontColourTest {

    @Test
    void getReturnsDefaultColourForUnknownKey() {
        FontColour fontColour = new FontColour(null);

        assertEquals(0xd67fff, fontColour.get("nonexistent.key"));
    }

    @Test
    void getReturnsDefaultColourForInvalidHexValue() throws Exception {
        FontColour fontColour = new FontColour(null);
        Field mappingsField = FontColour.class.getDeclaredField("mappings");
        mappingsField.setAccessible(true);
        ((Properties) mappingsField.get(fontColour)).put("invalid.colour", "not-a-hex-colour");

        assertEquals(0xd67fff, fontColour.get("invalid.colour"));
    }
}
