package com.gamerforea.forestry;

import forestry.core.gui.slots.SlotFiltered;
import forestry.core.tiles.IFilterSlotDelegate;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

/**
 * @author Pa4ok
 */
public class TimeOutSlotFiltered extends SlotFiltered
{
	private long lastClick;
	
	public <T extends IInventory & IFilterSlotDelegate> TimeOutSlotFiltered(T inventory, int slotIndex, int xPos, int yPos)
	{
		super(inventory, slotIndex, xPos, yPos);
	}
	
	@Override
	public void onSlotChanged() 
	{
		super.onSlotChanged();
		
		if(System.currentTimeMillis() - lastClick >= 1000)
		{
			lastClick = System.currentTimeMillis();
		}
	}
	
	@Override
	public boolean isItemValid(ItemStack itemstack) 
	{
		if(System.currentTimeMillis() - lastClick < 1000)
		{
			return false;
		}
		
		return super.isItemValid(itemstack);
	}
}
