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
import forestry.api.farming.IFarmHousing;
import forestry.api.farming.IFarmable;
import forestry.core.utils.BlockUtil;
import forestry.core.utils.ItemStackUtil;
import forestry.core.utils.vect.Vect;
import forestry.core.utils.vect.VectUtil;
import forestry.farming.FarmHelper;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public abstract class FarmLogicHomogeneous extends FarmLogic
{

	private final ItemStack resource;
	private final ItemStack soilBlock;
	protected final List<IFarmable> germlings;

	List<ItemStack> produce = new ArrayList<>();

	protected FarmLogicHomogeneous(IFarmHousing housing, ItemStack resource, ItemStack soilBlock, Iterable<IFarmable> germlings)
	{
		super(housing);
		this.resource = resource;
		this.soilBlock = soilBlock;
		this.germlings = new ArrayList<>();
		for (IFarmable germling : germlings)
		{
			this.germlings.add(germling);
		}
	}

	protected boolean isAcceptedSoil(ItemStack itemStack)
	{
		return ItemStackUtil.isIdenticalItem(this.soilBlock, itemStack);
	}

	@Override
	public boolean isAcceptedResource(ItemStack itemstack)
	{
		return this.resource.isItemEqual(itemstack);
	}

	@Override
	public boolean isAcceptedGermling(ItemStack itemstack)
	{
		for (IFarmable germling : this.germlings)
		{
			if (germling.isGermling(itemstack))
				return true;
		}
		return false;
	}

	@Override
	public boolean isAcceptedWindfall(ItemStack itemstack)
	{
		for (IFarmable germling : this.germlings)
		{
			if (germling.isWindfall(itemstack))
				return true;
		}
		return false;
	}

	@Override
	public boolean cultivate(int x, int y, int z, FarmDirection direction, int extent)
	{
		if (this.maintainSoil(x, y, z, direction, extent))
			return true;

		return this.maintainGermlings(x, y + 1, z, direction, extent);
	}

	private boolean maintainSoil(int x, int yGround, int z, FarmDirection direction, int extent)
	{
		ItemStack[] resources = { this.resource };
		if (!this.housing.getFarmInventory().hasResources(resources))
			return false;

		World world = this.getWorld();

		for (int i = 0; i < extent; i++)
		{
			Vect position = this.translateWithOffset(x, yGround, z, direction, i);

			// TODO gamerforEA code start
			if (!VectUtil.blockExists(world, position))
				break;
			// TODO gamerforEA code end

			Block soil = VectUtil.getBlock(world, position);

			if (FarmHelper.bricks.contains(soil))
				break;

			ItemStack soilStack = VectUtil.getAsItemStack(world, position);
			if (this.isAcceptedSoil(soilStack))
				continue;

			Vect platformPosition = position.add(0, -1, 0);
			Block platformBlock = VectUtil.getBlock(world, platformPosition);

			if (!FarmHelper.bricks.contains(platformBlock))
				break;

			this.produce.addAll(BlockUtil.getBlockDrops(world, position));

			this.setBlock(position, ItemStackUtil.getBlock(this.soilBlock), this.soilBlock.getItemDamage());
			this.housing.getFarmInventory().removeResources(resources);
			return true;
		}

		return false;
	}

	protected abstract boolean maintainGermlings(int x, int ySaplings, int z, FarmDirection direction, int extent);
}
