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
package forestry.farming.logic;

import forestry.api.farming.FarmDirection;
import forestry.api.farming.ICrop;
import forestry.api.farming.IFarmHousing;
import forestry.api.farming.IFarmable;
import forestry.core.utils.BlockUtil;
import forestry.core.utils.ItemStackUtil;
import forestry.core.utils.vect.IVect;
import forestry.core.utils.vect.Vect;
import forestry.core.utils.vect.VectUtil;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import java.util.Collection;
import java.util.Stack;

public abstract class FarmLogicCrops extends FarmLogicWatered
{
	private static final ItemStack farmland = new ItemStack(Blocks.farmland, 1, OreDictionary.WILDCARD_VALUE);
	private final Iterable<IFarmable> seeds;

	protected FarmLogicCrops(IFarmHousing housing, Iterable<IFarmable> seeds)
	{
		super(housing, new ItemStack(Blocks.dirt), new ItemStack(Blocks.farmland));

		this.seeds = seeds;
	}

	@Override
	public boolean isAcceptedGround(ItemStack itemStack)
	{
		return super.isAcceptedGround(itemStack) || ItemStackUtil.isIdenticalItem(farmland, itemStack);
	}

	@Override
	public boolean isAcceptedGermling(ItemStack itemstack)
	{
		for (IFarmable germling : this.seeds)
		{
			if (germling.isGermling(itemstack))
				return true;
		}
		return false;
	}

	@Override
	public boolean isAcceptedWindfall(ItemStack itemstack)
	{
		for (IFarmable germling : this.seeds)
		{
			if (germling.isWindfall(itemstack))
				return true;
		}
		return false;
	}

	@Override
	public Collection<ItemStack> collect()
	{
		Collection<ItemStack> products = this.produce;
		this.produce = this.collectEntityItems(false);
		return products;
	}

	@Override
	protected boolean maintainCrops(int x, int y, int z, FarmDirection direction, int extent)
	{
		World world = this.getWorld();

		for (int i = 0; i < extent; i++)
		{
			Vect position = this.translateWithOffset(x, y, z, direction, i);

			// TODO gamerforEA code start
			if (!VectUtil.blockExists(world, position))
				break;
			// TODO gamerforEA code end

			if (!VectUtil.isAirBlock(world, position) && !BlockUtil.isReplaceableBlock(this.getWorld(), position.x, position.y, position.z))
				continue;

			ItemStack below = VectUtil.getAsItemStack(world, position.add(0, -1, 0));
			if (this.ground.getItem() != below.getItem())
				continue;
			if (below.getItemDamage() <= 0)
				continue;

			return this.trySetCrop(position);
		}

		return false;
	}

	private boolean trySetCrop(IVect position)
	{
		World world = this.getWorld();

		for (IFarmable candidate : this.seeds)
		{
			if (this.housing.plantGermling(candidate, world, position.getX(), position.getY(), position.getZ()))
				return true;
		}

		return false;
	}

	@Override
	public Collection<ICrop> harvest(int x, int y, int z, FarmDirection direction, int extent)
	{
		World world = this.getWorld();

		Stack<ICrop> crops = new Stack<>();
		for (int i = 0; i < extent; i++)
		{
			Vect position = this.translateWithOffset(x, y + 1, z, direction, i);

			// TODO gamerforEA code start
			if (!VectUtil.blockExists(world, position))
				break;
			// TODO gamerforEA code end

			for (IFarmable seed : this.seeds)
			{
				ICrop crop = seed.getCropAt(world, position.x, position.y, position.z);
				if (crop != null)
					crops.push(crop);
			}
		}
		return crops;
	}

}
