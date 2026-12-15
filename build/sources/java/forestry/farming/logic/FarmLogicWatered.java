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
import forestry.core.fluids.Fluids;
import forestry.core.utils.BlockUtil;
import forestry.core.utils.ItemStackUtil;
import forestry.core.utils.vect.Vect;
import forestry.core.utils.vect.VectUtil;
import forestry.farming.FarmHelper;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public abstract class FarmLogicWatered extends FarmLogic
{

	protected final ItemStack ground;
	private final ItemStack resource;

	private static final FluidStack STACK_WATER = Fluids.WATER.getFluid(1000);

	List<ItemStack> produce = new ArrayList<>();

	protected FarmLogicWatered(IFarmHousing housing, ItemStack resource, ItemStack ground)
	{
		super(housing);
		this.ground = ground;
		this.resource = resource;
	}

	@Override
	public int getFertilizerConsumption()
	{
		return 5;
	}

	@Override
	public int getWaterConsumption(float hydrationModifier)
	{
		return (int) (20 * hydrationModifier);
	}

	protected boolean isAcceptedGround(ItemStack ground)
	{
		return ItemStackUtil.isIdenticalItem(this.ground, ground);
	}

	@Override
	public boolean isAcceptedResource(ItemStack itemstack)
	{
		return this.resource.isItemEqual(itemstack);
	}

	@Override
	public Collection<ItemStack> collect()
	{
		Collection<ItemStack> products = this.produce;
		this.produce = new ArrayList<>();
		return products;
	}

	@Override
	public boolean cultivate(int x, int y, int z, FarmDirection direction, int extent)
	{
		if (this.maintainSoil(x, y, z, direction, extent))
			return true;

		if (!this.isManual && this.maintainWater(x, y, z, direction, extent))
			return true;

		return this.maintainCrops(x, y + 1, z, direction, extent);
	}

	private boolean maintainSoil(int x, int y, int z, FarmDirection direction, int extent)
	{
		World world = this.getWorld();
		ItemStack[] resources = { this.resource };

		for (int i = 0; i < extent; i++)
		{
			Vect position = this.translateWithOffset(x, y, z, direction, i);

			// TODO gamerforEA code start
			if (!VectUtil.blockExists(world, position))
				break;
			// TODO gamerforEA code end

			Block soil = VectUtil.getBlock(world, position);

			ItemStack soilStack = VectUtil.getAsItemStack(world, position);
			if (this.isAcceptedGround(soilStack) || !this.housing.getFarmInventory().hasResources(resources))
				continue;

			Vect platformPosition = position.add(0, -1, 0);
			Block platformBlock = VectUtil.getBlock(world, platformPosition);
			if (!FarmHelper.bricks.contains(platformBlock))
				break;

			if (!this.isAirBlock(soil) && !BlockUtil.isReplaceableBlock(soil))
			{
				this.produce.addAll(BlockUtil.getBlockDrops(this.getWorld(), position));
				this.setBlock(position, Blocks.air, 0);
				return this.trySetSoil(position);
			}

			if (this.isManual || this.isWaterSourceBlock(world, position))
				continue;

			if (this.trySetWater(world, position))
				return true;

			return this.trySetSoil(position);
		}

		return false;
	}

	private boolean maintainWater(int x, int y, int z, FarmDirection direction, int extent)
	{
		// Still not done, check water then
		World world = this.getWorld();
		for (int i = 0; i < extent; i++)
		{
			Vect position = this.translateWithOffset(x, y, z, direction, i);

			// TODO gamerforEA code start
			if (!VectUtil.blockExists(world, position))
				break;
			// TODO gamerforEA code end

			Vect platformPosition = position.add(0, -1, 0);
			Block platformBlock = VectUtil.getBlock(world, platformPosition);
			if (!FarmHelper.bricks.contains(platformBlock))
				break;

			if (this.trySetWater(world, position))
				return true;
		}

		return false;
	}

	protected boolean maintainCrops(int x, int y, int z, FarmDirection direction, int extent)
	{
		return false;
	}

	private boolean trySetSoil(Vect position)
	{
		ItemStack[] resources = { this.resource };
		if (!this.housing.getFarmInventory().hasResources(resources))
			return false;
		this.setBlock(position, ItemStackUtil.getBlock(this.ground), this.ground.getItemDamage());
		this.housing.getFarmInventory().removeResources(resources);
		return true;
	}

	private boolean trySetWater(World world, Vect position)
	{
		if (this.isWaterSourceBlock(world, position) || !this.canPlaceWater(world, position))
			return false;

		if (!this.housing.hasLiquid(STACK_WATER))
			return false;

		this.produce.addAll(BlockUtil.getBlockDrops(world, position));
		this.setBlock(position, Blocks.water, 0);
		this.housing.removeLiquid(STACK_WATER);
		return true;
	}

	private boolean canPlaceWater(World world, Vect position)
	{
		// don't place water close to other water
		for (int xOffset = -2; xOffset <= 2; xOffset++)
		{
			for (int zOffset = -2; zOffset <= 2; zOffset++)
			{
				Vect offsetPosition = position.add(xOffset, 0, zOffset);

				// TODO gamerforEA code start
				if (!VectUtil.blockExists(world, offsetPosition))
					continue;
				// TODO gamerforEA code end

				if (this.isWaterSourceBlock(world, offsetPosition))
					return false;
			}
		}

		// don't place water if it can flow into blocks next to it
		for (int xOffset = -1; xOffset <= 1; xOffset++)
		{
			Vect offsetPosition = position.add(xOffset, 0, 0);

			// TODO gamerforEA code start
			if (!VectUtil.blockExists(world, offsetPosition))
				continue;
			// TODO gamerforEA code end

			if (VectUtil.isAirBlock(world, offsetPosition))
				return false;
		}
		for (int zOffset = -1; zOffset <= 1; zOffset++)
		{
			Vect offsetPosition = position.add(0, 0, zOffset);

			// TODO gamerforEA code start
			if (!VectUtil.blockExists(world, offsetPosition))
				continue;
			// TODO gamerforEA code end

			if (VectUtil.isAirBlock(world, offsetPosition))
				return false;
		}

		return true;
	}

}
