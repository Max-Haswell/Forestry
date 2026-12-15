/*******************************************************************************
 * Copyright (c) 2011-2014 SirSengir.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the GNU Lesser Public License v3
 * which accompanies this distribution, and is available at
 * http://www.gnu.org/licenses/lgpl-3.0.txt
 *
 * Various Contributors including, but not limited to:
 * SirSengir (original work), CovertJaguar, Player, Binnie, MysteriousAges
 ******************************************************************************/
package forestry.factory.tiles;

import com.gamerforea.forestry.EventConfig;
import forestry.core.inventory.InventoryAdapterTile;
import forestry.core.inventory.wrappers.InventoryMapper;
import forestry.core.network.DataInputStreamForestry;
import forestry.core.network.DataOutputStreamForestry;
import forestry.core.recipes.RecipeUtil;
import forestry.core.tiles.TileBase;
import forestry.core.utils.InventoryUtil;
import forestry.core.utils.ItemStackUtil;
import forestry.factory.gui.ContainerWorktable;
import forestry.factory.gui.GuiWorktable;
import forestry.factory.inventory.InventoryCraftingForestry;
import forestry.factory.inventory.InventoryGhostCrafting;
import forestry.factory.inventory.InventoryWorktable;
import forestry.factory.recipes.MemorizedRecipe;
import forestry.factory.recipes.RecipeMemory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;

import java.io.IOException;
import java.util.List;

public class TileWorktable extends TileBase implements ICrafterWorktable
{
	private final RecipeMemory recipeMemory;
	private final InventoryAdapterTile craftingDisplay;
	private MemorizedRecipe currentRecipe;

	public TileWorktable()
	{
		super("worktable");
		this.setInternalInventory(new InventoryWorktable(this));

		this.craftingDisplay = new InventoryGhostCrafting<>(this, 10);
		this.recipeMemory = new RecipeMemory();
	}

	/* LOADING & SAVING */
	@Override
	public void writeToNBT(NBTTagCompound nbttagcompound)
	{
		super.writeToNBT(nbttagcompound);

		this.craftingDisplay.writeToNBT(nbttagcompound);
		this.recipeMemory.writeToNBT(nbttagcompound);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbttagcompound)
	{
		super.readFromNBT(nbttagcompound);

		this.craftingDisplay.readFromNBT(nbttagcompound);
		this.recipeMemory.readFromNBT(nbttagcompound);
	}

	/* NETWORK */
	@Override
	public void writeData(DataOutputStreamForestry data) throws IOException
	{
		super.writeData(data);

		this.craftingDisplay.writeData(data);
		this.recipeMemory.writeData(data);
	}

	@Override
	public void readData(DataInputStreamForestry data) throws IOException
	{
		super.readData(data);

		this.craftingDisplay.readData(data);
		this.recipeMemory.readData(data);
	}

	@Override
	public void validate()
	{
		super.validate();
		this.recipeMemory.validate(this.worldObj);
	}

	/* Recipe Conflicts */
	public boolean hasRecipeConflict()
	{
		return this.currentRecipe != null && this.currentRecipe.hasRecipeConflict();
	}

	public void chooseNextConflictRecipe()
	{
		if (this.currentRecipe != null)
			this.currentRecipe.incrementRecipe();
	}

	public void choosePreviousConflictRecipe()
	{
		if (this.currentRecipe != null)
			this.currentRecipe.decrementRecipe();
	}

	/* ICrafterWorktable */
	@Override
	public boolean canTakeStack(int craftingSlotIndex)
	{
		if (craftingSlotIndex == InventoryGhostCrafting.SLOT_CRAFTING_RESULT)
			return this.canCraftCurrentRecipe();
		return true;
	}

	private boolean canCraftCurrentRecipe()
	{
		if (this.currentRecipe == null)
			return false;

		ItemStack[] recipeItems = InventoryUtil.getStacks(this.currentRecipe.getCraftMatrix());
		ItemStack[] inventory = InventoryUtil.getStacks(this);
		InventoryCraftingForestry crafting = RecipeUtil.getCraftRecipe(recipeItems, inventory, this.worldObj, this.currentRecipe.getRecipeOutput());
		return crafting != null;
	}

	@Override
	public boolean onCraftingStart(EntityPlayer player)
	{
		if (this.currentRecipe == null)
			return false;

		ItemStack[] recipeItems = InventoryUtil.getStacks(this.currentRecipe.getCraftMatrix());
		ItemStack[] inventory = InventoryUtil.getStacks(this);
		InventoryCraftingForestry crafting = RecipeUtil.getCraftRecipe(recipeItems, inventory, this.worldObj, this.currentRecipe.getRecipeOutput());
		if (crafting == null)
			return false;

		recipeItems = InventoryUtil.getStacks(crafting);

		// craft recipe should exactly match ingredients here, so no oreDict or tool matching
		ItemStack[] removed = InventoryUtil.removeSets(this, 1, recipeItems, player, false, false, false);
		if (removed == null)
			return false;

		// update crafting display to match the ingredients that were actually used
		this.setCraftingDisplay(crafting);
		return true;
	}

	@Override
	public void onCraftingComplete(EntityPlayer player)
	{
		IInventory craftingInventory = this.getCraftingDisplay();
		for (int i = 0; i < craftingInventory.getSizeInventory(); ++i)
		{
			ItemStack itemStack = craftingInventory.getStackInSlot(i);
			if (itemStack == null)
				continue;

			ItemStack container = null;

			if (itemStack.getItem().hasContainerItem(itemStack))
				container = itemStack.getItem().getContainerItem(itemStack);
			else if (itemStack.stackSize > 1)
			{
				// TerraFirmaCraft's crafting event handler does some tricky stuff with its tools.
				// It sets the tool's stack size to 2 instead of using a container.
				container = ItemStackUtil.createSplitStack(itemStack, itemStack.stackSize - 1);
				itemStack.stackSize = 1;
			}

			if (container == null)
				continue;

			if (container != null && container.isItemStackDamageable() && container.getItemDamage() > container.getMaxDamage())
			{
				MinecraftForge.EVENT_BUS.post(new PlayerDestroyItemEvent(player, container));
				continue;
			}

			if (!InventoryUtil.tryAddStack(this, container, true))
				player.dropPlayerItemWithRandomChoice(container, false);
		}

		if (!this.worldObj.isRemote)
			this.recipeMemory.memorizeRecipe(this.worldObj.getTotalWorldTime(), this.currentRecipe);
	}

	@Override
	public ItemStack getResult()
	{
		if (this.currentRecipe == null)
			return null;

		ItemStack result = this.currentRecipe.getRecipeOutput();
		if (result != null)
			result = result.copy();
		return result;
	}

	/* Crafting Container methods */
	public RecipeMemory getMemory()
	{
		return this.recipeMemory;
	}

	public void chooseRecipeMemory(int recipeIndex)
	{
		MemorizedRecipe recipe = this.recipeMemory.getRecipe(recipeIndex);
		this.setCurrentRecipe(recipe);
	}

	private void setCraftingDisplay(IInventory craftMatrix)
	{
		if (craftMatrix == null)
			return;

		for (int slot = 0; slot < craftMatrix.getSizeInventory(); slot++)
		{
			this.craftingDisplay.setInventorySlotContents(slot, craftMatrix.getStackInSlot(slot));
		}
	}

	public IInventory getCraftingDisplay()
	{
		return new InventoryMapper(this.craftingDisplay, InventoryGhostCrafting.SLOT_CRAFTING_1, InventoryGhostCrafting.SLOT_CRAFTING_COUNT);
	}

	public void clearCraftMatrix()
	{
		for (int slot = 0; slot < this.craftingDisplay.getSizeInventory(); slot++)
		{
			this.craftingDisplay.setInventorySlotContents(slot, null);
		}
	}

	public void setCurrentRecipe(InventoryCraftingForestry crafting)
	{
		// TODO gamerforEA code start
		/* if (EventConfig.cacheRecipes)
			todo(); */
		// TODO gamerforEA code end

		List<ItemStack> recipeOutputs = RecipeUtil.findMatchingRecipes(crafting, this.worldObj);
		MemorizedRecipe recipe = recipeOutputs.isEmpty() ? null : new MemorizedRecipe(crafting, recipeOutputs);

		if (this.currentRecipe != null && recipe != null)
			if (recipe.hasRecipeOutput(this.currentRecipe.getRecipeOutput()))
			{
				ItemStack[] stacks = InventoryUtil.getStacks(crafting);
				ItemStack[] currentStacks = InventoryUtil.getStacks(this.currentRecipe.getCraftMatrix());
				if (ItemStackUtil.equalSets(stacks, currentStacks))
					return;
			}

		this.setCurrentRecipe(recipe);
	}

	/* Network Sync with PacketWorktableRecipeUpdate */
	public MemorizedRecipe getCurrentRecipe()
	{
		return this.currentRecipe;
	}

	public void setCurrentRecipe(MemorizedRecipe recipe)
	{
		// TODO gamerforEA code start
		if (recipe != null && EventConfig.worktableBlackList.contains(recipe.getRecipeOutput()))
			recipe = null;
		// TODO gamerforEA code end

		this.currentRecipe = recipe;
		if (this.currentRecipe != null)
			this.setCraftingDisplay(this.currentRecipe.getCraftMatrix());
	}

	@Override
	public Object getGui(EntityPlayer player, int data)
	{
		return new GuiWorktable(player, this);
	}

	@Override
	public Object getContainer(EntityPlayer player, int data)
	{
		return new ContainerWorktable(player, this);
	}
}
