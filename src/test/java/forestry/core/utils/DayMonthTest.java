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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DayMonthTest {

    @Test
    void betweenIncludesBothEndpoints() {
        DayMonth start = new DayMonth(15, 6);
        DayMonth end = new DayMonth(20, 6);

        assertTrue(start.between(start, end));
        assertTrue(end.between(start, end));
    }

    @Test
    void betweenIncludesDaysInsideRange() {
        assertTrue(new DayMonth(18, 6).between(new DayMonth(15, 6), new DayMonth(20, 6)));
    }

    @Test
    void betweenExcludesDaysOutsideRange() {
        DayMonth start = new DayMonth(15, 6);
        DayMonth end = new DayMonth(20, 6);

        assertFalse(new DayMonth(14, 6).between(start, end));
        assertFalse(new DayMonth(21, 6).between(start, end));
    }

    @Test
    void betweenWrapsAroundTheYearEnd() {
        DayMonth start = new DayMonth(20, 12);
        DayMonth end = new DayMonth(10, 1);

        assertTrue(new DayMonth(25, 12).between(start, end));
        assertTrue(new DayMonth(5, 1).between(start, end));
        assertFalse(new DayMonth(15, 6).between(start, end));
        assertFalse(new DayMonth(15, 12).between(start, end));
    }

    @Test
    void beforeAndAfterCompareMonthFirstThenDay() {
        assertTrue(new DayMonth(1, 1).before(new DayMonth(2, 1)));
        assertTrue(new DayMonth(2, 1).after(new DayMonth(1, 1)));
        assertTrue(new DayMonth(31, 1).before(new DayMonth(1, 2)));
        assertTrue(new DayMonth(1, 2).after(new DayMonth(31, 1)));
        assertFalse(new DayMonth(1, 1).before(new DayMonth(1, 1)));
        assertFalse(new DayMonth(1, 1).after(new DayMonth(1, 1)));
    }

    @Test
    void equalDayMonthsAreEqualWithEqualHashCodes() {
        DayMonth first = new DayMonth(15, 6);
        DayMonth second = new DayMonth(15, 6);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
