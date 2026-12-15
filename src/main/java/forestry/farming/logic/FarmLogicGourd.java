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
import forestry.api.farming.*;
import forestry.core.utils.vect.Vect;
import forestry.core.utils.vect.VectUtil;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import java.util.Collection;
import java.util.Stack;

public class FarmLogicGourd extends FarmLogic
{

	private final IFarmable[] seeds;

	public FarmLogicGourd(IFarmHousing housing)
	{
		super(housing);
		Collection<IFarmable> farmables = Farmables.farmables.get("farmGourd");
		this.seeds = farmables.toArray(new IFarmable[0]);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon()
	{
		return Items.melon.getIconFromDamage(0);
	}

	@Override
	public String getName()
	{
		return "Gourd Farm";
	}

	@Override
	public int getFertilizerConsumption()
	{
		return 10;
	}

	@Override
	public int getWaterConsumption(float hydrationModifier)
	{
		return (int) (40 * hydrationModifier);
	}

	@Override
	public boolean isAcceptedResource(ItemStack itemstack)
	{
		return false;
	}

	@Override
	public boolean isAcceptedGermling(ItemStack itemstack)
	{
		return false;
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

	@Override
	public boolean cultivate(int x, int y, int z, FarmDirection direction, int extent)
	{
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
