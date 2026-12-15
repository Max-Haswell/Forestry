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
package forestry.factory.recipes;

import forestry.api.core.INBTTagable;
import forestry.core.network.DataInputStreamForestry;
import forestry.core.network.DataOutputStreamForestry;
import forestry.core.network.IStreamable;
import forestry.core.recipes.RecipeUtil;
import forestry.core.utils.InventoryUtil;
import forestry.core.utils.ItemStackUtil;
import forestry.factory.inventory.InventoryCraftingForestry;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class MemorizedRecipe implements INBTTagable, IStreamable
{
	private final InventoryCraftingForestry craftMatrix = new InventoryCraftingForestry();
	private final List<ItemStack> recipeOutputs = new ArrayList<>();

	// TODO gamerforEA code start
	/* private final List<IRecipe> cachedRecipes = new ArrayList<>();

	private boolean validateRecipeCache()
	{
		if (this.recipeOutputs.size() != this.cachedRecipes.size())
		{
			this.cachedRecipes.clear();
			// TODO
			return false;
		}
		return true;
	} */
	// TODO gamerforEA code end

	private int selectedRecipe;
	private long lastUsed;
	private boolean locked;

	public MemorizedRecipe()
	{
		// required for IStreamable serialization
	}

	public MemorizedRecipe(InventoryCraftingForestry craftMatrix, List<ItemStack> recipeOutputs)
	{
		InventoryUtil.deepCopyInventoryContents(craftMatrix, this.craftMatrix);
		this.recipeOutputs.addAll(recipeOutputs);

		// TODO gamerforEA code start
		/* this.validateRecipeCache();
		for (int i = 0, size = recipeOutputs.size(); i < size; i++)
		{
			this.cachedRecipes.add(null);
		} */
		// TODO gamerforEA code end
	}

	public InventoryCraftingForestry getCraftMatrix()
	{
		return this.craftMatrix;
	}

	public void calculateRecipeOutput(World world)
	{
		this.recipeOutputs.clear();

		// TODO gamerforEA code start
		// this.cachedRecipes.clear();
		// TODO gamerforEA code end

		List<ItemStack> matching = RecipeUtil.findMatchingRecipes(this.craftMatrix, world);
		this.recipeOutputs.addAll(matching);

		// TODO gamerforEA code start
		// this.cachedRecipes.addAll();
		// TODO gamerforEA code end

		if (this.selectedRecipe >= this.recipeOutputs.size())
			this.selectedRecipe = 0;
		if (this.hasRecipeConflict())
			this.removeRecipeConflicts();
	}

	public void incrementRecipe()
	{
		this.selectedRecipe++;
		if (this.selectedRecipe >= this.recipeOutputs.size())
			this.selectedRecipe = 0;
	}

	public void decrementRecipe()
	{
		this.selectedRecipe--;
		if (this.selectedRecipe < 0)
			this.selectedRecipe = this.recipeOutputs.size() - 1;
	}

	public boolean hasRecipeConflict()
	{
		return this.recipeOutputs.size() > 1;
	}

	public void removeRecipeConflicts()
	{
		ItemStack recipeOutput = this.getRecipeOutput();

		// TODO gamerforEA code start
		// IRecipe cachedRecipe = this.getCachedRecipe();
		// TODO gamerforEA code end

		this.recipeOutputs.clear();
		this.recipeOutputs.add(recipeOutput);

		// TODO gamerforEA code start
		/* this.cachedRecipes.clear();
		this.cachedRecipes.add(cachedRecipe); */
		// TODO gamerforEA code end

		this.selectedRecipe = 0;
	}

	// TODO gamerforEA code start
	/* public IRecipe getCachedRecipe()
	{
		return ModUtils.tryGet(this.cachedRecipes, this.selectedRecipe);
	} */
	// TODO gamerforEA code end

	public ItemStack getRecipeOutput()
	{
		return this.recipeOutputs.isEmpty() ? null : this.recipeOutputs.get(this.selectedRecipe);
	}

	public boolean hasRecipeOutput(ItemStack output)
	{
		return ItemStackUtil.containsItemStack(this.recipeOutputs, output);
	}

	public void updateLastUse(long lastUsed)
	{
		this.lastUsed = lastUsed;
	}

	public long getLastUsed()
	{
		return this.lastUsed;
	}

	public void toggleLock()
	{
		this.locked = !this.locked;
	}

	public boolean isLocked()
	{
		return this.locked;
	}

	/* INBTTagable */
	@Override
	public final void readFromNBT(NBTTagCompound nbttagcompound)
	{
		InventoryUtil.readFromNBT(this.craftMatrix, nbttagcompound);
		this.lastUsed = nbttagcompound.getLong("LastUsed");
		this.locked = nbttagcompound.getBoolean("Locked");

		if (nbttagcompound.hasKey("SelectedRecipe"))
			this.selectedRecipe = nbttagcompound.getInteger("SelectedRecipe");
	}

	@Override
	public void writeToNBT(NBTTagCompound nbttagcompound)
	{
		InventoryUtil.writeToNBT(this.craftMatrix, nbttagcompound);
		nbttagcompound.setLong("LastUsed", this.lastUsed);
		nbttagcompound.setBoolean("Locked", this.locked);
		nbttagcompound.setInteger("SelectedRecipe", this.selectedRecipe);
	}

	/* IStreamable */
	@Override
	public void writeData(DataOutputStreamForestry data) throws IOException
	{
		data.writeInventory(this.craftMatrix);
		data.writeBoolean(this.locked);
		data.writeItemStacks(this.recipeOutputs);
		data.writeVarInt(this.selectedRecipe);
	}

	@Override
	public void readData(DataInputStreamForestry data) throws IOException
	{
		data.readInventory(this.craftMatrix);
		this.locked = data.readBoolean();
		data.readItemStacks(this.recipeOutputs);
		this.selectedRecipe = data.readVarInt();

		// TODO gamerforEA code start
		// this.cachedRecipes.clear();
		// TODO gamerforEA code end
	}
}
