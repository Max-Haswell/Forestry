package com.gamerforea.forestry;

import com.gamerforea.eventhelper.fake.FakePlayerContainer;
import com.gamerforea.eventhelper.nexus.ModNexus;
import com.gamerforea.eventhelper.nexus.ModNexusFactory;
import com.gamerforea.eventhelper.nexus.NexusUtils;
import com.mojang.authlib.GameProfile;
import forestry.api.apiculture.IBeeHousing;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import java.util.List;

@ModNexus(name = "Forestry", uuid = "e558d499-f094-4463-bcb8-160e479ba71a")
public final class ModUtils
{
	public static final ModNexusFactory NEXUS_FACTORY = NexusUtils.getFactory();

	public static boolean isMultipart(ItemStack stack)
	{
		if (stack != null)
		{
			Item item = stack.getItem();
			if (item != null)
			{
				if (item instanceof ItemBlock && ((ItemBlock) item).field_150939_a.getClass().getName().startsWith("codechicken.multipart."))
					return true;
				String className = item.getClass().getName();
				return className.startsWith("codechicken.multipart.") || className.startsWith("codechicken.microblock.");
			}
		}

		return false;
	}

	public static FakePlayerContainer getFakePlayerContainer(IBeeHousing beeHousing)
	{
		FakePlayerContainer fake;
		if (beeHousing instanceof TileEntity)
			fake = NEXUS_FACTORY.wrapFake((TileEntity) beeHousing);
		else if (beeHousing instanceof Entity)
			fake = NEXUS_FACTORY.wrapFake((Entity) beeHousing);
		else
			fake = NEXUS_FACTORY.wrapFake(beeHousing.getWorld());
		GameProfile ownerProfile = beeHousing.getOwner();
		if (ownerProfile != null && ownerProfile.isComplete())
			fake.setProfile(ownerProfile);
		return fake;
	}

	public static <T> T tryGet(List<T> list, int index)
	{
		if (list == null || index < 0)
			return null;
		int size = list.size();
		return index < size ? list.get(index) : null;
	}
}