package com.gamerforea.forestry;

import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public final class SlotNoFMP extends Slot
{
	public SlotNoFMP(IInventory inventory, int slotIndex, int x, int y)
	{
		super(inventory, slotIndex, x, y);
	}

	@Override
	public boolean isItemValid(ItemStack stack)
	{
		return super.isItemValid(stack) && !ModUtils.isMultipart(stack);
	}
}
