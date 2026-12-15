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
package forestry.apiculture.genetics.alleles;

import com.gamerforea.eventhelper.util.EventUtils;
import com.gamerforea.forestry.EventConfig;
import forestry.api.apiculture.IBeeGenome;
import forestry.api.apiculture.IBeeHousing;
import forestry.api.genetics.IEffectData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;

import java.util.List;

public class AlleleEffectExploration extends AlleleEffectThrottled
{
	public AlleleEffectExploration()
	{
		super("exploration", false, 80, true, false);
	}

	@Override
	public IEffectData doEffectThrottled(IBeeGenome genome, IEffectData storedData, IBeeHousing housing)
	{
		// TODO gamerforEA code start
		if (!EventConfig.enableExploration)
			return storedData;
		ChunkCoordinates coords = housing.getCoordinates();
		// TODO gamerforEA code end

		List<EntityPlayer> players = getEntitiesInRange(genome, housing, EntityPlayer.class);
		for (EntityPlayer player : players)
		{
			// TODO gamerforEA code start
			if (EventConfig.eventExploration && coords != null && EventUtils.cantBreak(player, coords.posX, coords.posY, coords.posZ))
				continue;
			// TODO gamerforEA code end

			player.addExperience(2);
		}

		return storedData;
	}

}
