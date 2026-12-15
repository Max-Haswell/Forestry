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

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import forestry.api.farming.FarmDirection;
import forestry.api.farming.ICrop;
import forestry.api.farming.IFarmHousing;
import forestry.api.farming.IFarmable;
import forestry.core.utils.vect.MutableVect;
import forestry.core.utils.vect.Vect;
import forestry.core.utils.vect.VectUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLog;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.*;

public class FarmLogicCocoa extends FarmLogic
{

	private final IFarmable cocoa = new FarmableCocoa();

	public FarmLogicCocoa(IFarmHousing housing)
	{
		super(housing);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon()
	{
		return Items.dye.getIconFromDamage(3);
	}

	@Override
	public String getName()
	{
		return "Cocoa Plantation";
	}

	@Override
	public int getFertilizerConsumption()
	{
		return 120;
	}

	@Override
	public int getWaterConsumption(float hydrationModifier)
	{
		return (int) (20 * hydrationModifier);
	}

	@Override
	public boolean isAcceptedResource(ItemStack itemstack)
	{
		return false;
	}

	@Override
	public boolean isAcceptedGermling(ItemStack itemstack)
	{
		return this.cocoa.isGermling(itemstack);
	}

	@Override
	public boolean isAcceptedWindfall(ItemStack stack)
	{
		return false;
	}

	@Override
	public Collection<ItemStack> collect()
	{
		return null;
	}

	private final HashMap<Vect, Integer> lastExtentsCultivation = new HashMap<>();

	@Override
	public boolean cultivate(int x, int y, int z, FarmDirection direction, int extent)
	{
		Vect start = new Vect(x, y, z);
		if (!this.lastExtentsCultivation.containsKey(start))
			this.lastExtentsCultivation.put(start, 0);

		int lastExtent = this.lastExtentsCultivation.get(start);
		if (lastExtent > extent)
			lastExtent = 0;

		Vect position = this.translateWithOffset(x, y + 1, z, direction, lastExtent);
		boolean result = this.tryPlantingCocoa(position);

		lastExtent++;
		this.lastExtentsCultivation.put(start, lastExtent);

		return result;
	}

	private final HashMap<Vect, Integer> lastExtentsHarvest = new HashMap<>();

	@Override
	public Collection<ICrop> harvest(int x, int y, int z, FarmDirection direction, int extent)
	{
		Vect start = new Vect(x, y, z);
		if (!this.lastExtentsHarvest.containsKey(start))
			this.lastExtentsHarvest.put(start, 0);

		int lastExtent = this.lastExtentsHarvest.get(start);
		if (lastExtent > extent)
			lastExtent = 0;

		Vect position = this.translateWithOffset(x, y + 1, z, direction, lastExtent);
		Collection<ICrop> crops = this.getHarvestBlocks(position);
		lastExtent++;
		this.lastExtentsHarvest.put(start, lastExtent);

		return crops;
	}

	private boolean tryPlantingCocoa(Vect position)
	{
		World world = this.getWorld();

		// TODO gamerforEA code start
		if (!VectUtil.blockExists(world, position))
			return false;
		// TODO gamerforEA code end

		MutableVect current = new MutableVect(position);
		while (VectUtil.isWoodBlock(world, current) && BlockLog.func_150165_c(VectUtil.getBlockMeta(world, current)) == 3)
		{
			for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS)
			{
				if (direction == ForgeDirection.UP || direction == ForgeDirection.DOWN)
					continue;

				Vect candidate = new Vect(current.x + direction.offsetX, current.y, current.z + direction.offsetZ);
				if (VectUtil.isAirBlock(world, candidate))
					return this.housing.plantGermling(this.cocoa, world, candidate.x, candidate.y, candidate.z);
			}

			current.y++;
			if (current.y - position.y > 1)
				break;
		}

		return false;
	}

	private Collection<ICrop> getHarvestBlocks(Vect position)
	{
		World world = this.getWorld();

		// TODO gamerforEA code start
		if (!VectUtil.blockExists(world, position))
			return null;
		// TODO gamerforEA code end

		Set<Vect> seen = new HashSet<>();
		Stack<ICrop> crops = new Stack<>();

		// Determine what type we want to harvest.
		Block block = VectUtil.getBlock(world, position);

		ICrop crop = null;
		if (!block.isWood(world, position.x, position.y, position.z))
		{
			crop = this.cocoa.getCropAt(world, position.x, position.y, position.z);
			if (crop == null)
				return crops;
		}

		if (crop != null)
			crops.add(crop);

		ArrayList<Vect> candidates = this.processHarvestBlock(crops, seen, position, position);
		ArrayList<Vect> temp = new ArrayList<>();
		while (!candidates.isEmpty() && crops.size() < 20)
		{
			for (Vect candidate : candidates)
			{
				temp.addAll(this.processHarvestBlock(crops, seen, position, candidate));
			}
			candidates.clear();
			candidates.addAll(temp);
			temp.clear();
		}
		// Log.finest("Logic %s at %s/%s/%s has seen %s blocks.", getClass().getName(), position.x, position.y, position.z, seen.size());

		return crops;
	}

	private ArrayList<Vect> processHarvestBlock(Stack<ICrop> crops, Set<Vect> seen, Vect start, Vect position)
	{
		World world = this.getWorld();

		ArrayList<Vect> candidates = new ArrayList<>();

		// Get additional candidates to return
		for (int xOffset = -1; xOffset < 2; xOffset++)
		{
			for (int yOffset = 0; yOffset < 2; yOffset++)
			{
				for (int zOffset = -1; zOffset < 2; zOffset++)
				{
					Vect candidate = position.add(xOffset, yOffset, zOffset);
					if (candidate.equals(position))
						continue;
					if (Math.abs(candidate.x - start.x) > 5)
						continue;
					if (Math.abs(candidate.z - start.z) > 5)
						continue;

					// See whether the given position has already been processed
					if (seen.contains(candidate))
						continue;

					// TODO gamerforEA code start
					if (!VectUtil.blockExists(world, candidate))
						continue;
					// TODO gamerforEA code end

					ICrop crop = this.cocoa.getCropAt(world, candidate.x, candidate.y, candidate.z);
					if (crop != null)
					{
						crops.push(crop);
						candidates.add(candidate);
						seen.add(candidate);
					}
					else if (VectUtil.isWoodBlock(world, candidate))
					{
						candidates.add(candidate);
						seen.add(candidate);
					}
				}
			}
		}

		return candidates;
	}

}
