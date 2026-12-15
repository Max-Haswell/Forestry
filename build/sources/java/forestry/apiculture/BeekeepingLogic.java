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
package forestry.apiculture;

import forestry.api.apiculture.*;
import forestry.api.core.IErrorLogic;
import forestry.api.core.IErrorState;
import forestry.api.genetics.IEffectData;
import forestry.api.genetics.IIndividual;
import forestry.apiculture.network.packets.PacketBeeLogicActive;
import forestry.apiculture.network.packets.PacketBeeLogicActiveEntity;
import forestry.core.config.Constants;
import forestry.core.errors.EnumErrorCode;
import forestry.core.network.DataInputStreamForestry;
import forestry.core.network.DataOutputStreamForestry;
import forestry.core.network.IStreamable;
import forestry.core.proxy.Proxies;
import forestry.core.utils.Log;
import forestry.plugins.PluginApiculture;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import java.io.IOException;
import java.util.*;

public class BeekeepingLogic implements IBeekeepingLogic, IStreamable
{

	private static final int totalBreedingTime = Constants.APIARY_BREEDING_TIME;

	private final IBeeHousing housing;
	private final IBeeModifier beeModifier;
	private final IBeeListener beeListener;

	private int beeProgress;
	private int beeProgressMax;

	private int queenWorkCycleThrottle;
	private IEffectData[] effectData = new IEffectData[2];

	private final Stack<ItemStack> spawn = new Stack<>();

	private final HasFlowersCache hasFlowersCache = new HasFlowersCache();
	private final QueenCanWorkCache queenCanWorkCache = new QueenCanWorkCache();
	private final PollenHandler pollenHandler = new PollenHandler();

	// Client
	private boolean active;
	private IBee queen;
	private ItemStack queenStack; // used to detect server changes and sync clientQueen

	// TODO gamerforEA code start
	private static final int MAX_BUFFER_SIZE = 32;
	// TODO gamerforEA code end

	public BeekeepingLogic(IBeeHousing housing)
	{
		this.housing = housing;
		this.beeModifier = BeeManager.beeRoot.createBeeHousingModifier(housing);
		this.beeListener = BeeManager.beeRoot.createBeeHousingListener(housing);
	}

	// / SAVING & LOADING
	@Override
	public void readFromNBT(NBTTagCompound nbttagcompound)
	{
		this.beeProgress = nbttagcompound.getInteger("BreedingTime");
		this.queenWorkCycleThrottle = nbttagcompound.getInteger("Throttle");

		NBTTagCompound queenNBT = nbttagcompound.getCompoundTag("queen");
		this.queenStack = ItemStack.loadItemStackFromNBT(queenNBT);
		this.queen = BeeManager.beeRoot.getMember(this.queenStack);

		this.setActive(nbttagcompound.getBoolean("Active"));

		this.hasFlowersCache.readFromNBT(nbttagcompound);

		NBTTagList nbttaglist = nbttagcompound.getTagList("Offspring", 10);
		for (int i = 0; i < nbttaglist.tagCount(); i++)
		{
			this.spawn.add(ItemStack.loadItemStackFromNBT(nbttaglist.getCompoundTagAt(i)));

			// TODO gamerforEA code start
			if (this.spawn.size() >= MAX_BUFFER_SIZE)
				break;
			// TODO gamerforEA code end
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbttagcompound)
	{
		nbttagcompound.setInteger("BreedingTime", this.beeProgress);
		nbttagcompound.setInteger("Throttle", this.queenWorkCycleThrottle);

		if (this.queenStack != null)
		{
			NBTTagCompound queenNBT = new NBTTagCompound();
			this.queenStack.writeToNBT(queenNBT);
			nbttagcompound.setTag("queen", queenNBT);
		}

		nbttagcompound.setBoolean("Active", this.active);

		this.hasFlowersCache.writeToNBT(nbttagcompound);

		Stack<ItemStack> spawnCopy = new Stack<>();
		spawnCopy.addAll(this.spawn);
		NBTTagList nbttaglist = new NBTTagList();
		while (!spawnCopy.isEmpty())
		{
			NBTTagCompound nbttagcompound1 = new NBTTagCompound();
			spawnCopy.pop().writeToNBT(nbttagcompound1);
			nbttaglist.appendTag(nbttagcompound1);
		}
		nbttagcompound.setTag("Offspring", nbttaglist);
	}

	@Override
	public void writeData(DataOutputStreamForestry data) throws IOException
	{
		data.writeBoolean(this.active);
		if (this.active)
			data.writeItemStack(this.queenStack);
	}

	@Override
	public void readData(DataInputStreamForestry data) throws IOException
	{
		boolean active = data.readBoolean();
		this.setActive(active);
		if (active)
		{
			this.queenStack = data.readItemStack();
			this.queen = BeeManager.beeRoot.getMember(this.queenStack);
		}
	}

	/* Activatable */
	private void setActive(boolean active)
	{
		if (this.active == active)
			return;
		this.active = active;

		this.syncToClient();
	}

	/* UPDATING */

	@Override
	public boolean canWork()
	{

		IErrorLogic errorLogic = this.housing.getErrorLogic();
		errorLogic.clearErrors();

		IBeeHousingInventory beeInventory = this.housing.getBeeInventory();

		boolean hasSpace = addPendingProducts(beeInventory, this.spawn);
		errorLogic.setCondition(!hasSpace, EnumErrorCode.NO_SPACE_INVENTORY);

		ItemStack queenStack = beeInventory.getQueen();
		EnumBeeType beeType = BeeManager.beeRoot.getType(queenStack);
		// check if we're breeding
		if (beeType == EnumBeeType.PRINCESS)
		{
			boolean hasDrone = BeeManager.beeRoot.isDrone(beeInventory.getDrone());
			errorLogic.setCondition(!hasDrone, EnumErrorCode.NO_DRONE);

			this.setActive(false); // not active (no bee FX) when we are breeding
			return !errorLogic.hasErrors();
		}

		if (beeType == EnumBeeType.QUEEN)
		{
			if (!isQueenAlive(queenStack))
			{
				IBee dyingQueen = BeeManager.beeRoot.getMember(queenStack);
				Collection<ItemStack> spawned = killQueen(dyingQueen, this.housing, this.beeListener);
				this.spawn.addAll(spawned);

				// TODO gamerforEA code start
				int size = this.spawn.size();
				if (size > MAX_BUFFER_SIZE)
				{
					List<ItemStack> list = new ArrayList<>(this.spawn.subList(size - MAX_BUFFER_SIZE, size));
					this.spawn.clear();
					this.spawn.addAll(list);
				}
				// TODO gamerforEA code end

				queenStack = null;
			}
		}
		else
			queenStack = null;

		if (!ItemStack.areItemStacksEqual(this.queenStack, queenStack))
		{
			this.queen = BeeManager.beeRoot.getMember(queenStack);
			this.queenStack = queenStack;
		}

		if (errorLogic.setCondition(this.queen == null, EnumErrorCode.NO_QUEEN))
		{
			this.setActive(false);
			this.beeProgress = 0;
			return false;
		}

		Set<IErrorState> queenErrors = this.queenCanWorkCache.queenCanWork(this.queen, this.housing);
		for (IErrorState errorState : queenErrors)
		{
			errorLogic.setCondition(true, errorState);
		}

		boolean hasFlowers = this.hasFlowersCache.hasFlowers(this.queen, this.housing);
		errorLogic.setCondition(!hasFlowers, EnumErrorCode.NO_FLOWER);

		boolean canWork = !errorLogic.hasErrors();
		this.setActive(canWork);
		return canWork;
	}

	@Override
	public void doWork()
	{
		IBeeHousingInventory beeInventory = this.housing.getBeeInventory();
		ItemStack queenStack = beeInventory.getQueen();
		EnumBeeType beeType = BeeManager.beeRoot.getType(queenStack);
		if (beeType == EnumBeeType.PRINCESS)
			this.tickBreed();
		else
			this.queenWorkTick(this.queen);
	}

	private void queenWorkTick(IBee queen)
	{
		if (queen == null)
			return;

		// Effects only fire when queen can work.
		this.effectData = queen.doEffect(this.effectData, this.housing);

		// Work cycles are throttled, rather than occurring every game tick.
		this.queenWorkCycleThrottle++;
		if (this.queenWorkCycleThrottle >= PluginApiculture.ticksPerBeeWorkCycle)
		{
			this.queenWorkCycleThrottle = 0;

			doProduction(queen, this.housing, this.beeListener);
			queen.plantFlowerRandom(this.housing);
			this.pollenHandler.doPollination(queen, this.housing, this.beeListener);

			// Age the queen
			float lifespanModifier = this.beeModifier.getLifespanModifier(queen.getGenome(), queen.getMate(), 1.0f);
			queen.age(this.housing.getWorld(), lifespanModifier);

			// Write the changed queen back into the item stack.
			NBTTagCompound nbttagcompound = new NBTTagCompound();
			queen.writeToNBT(nbttagcompound);
			this.housing.getBeeInventory().getQueen().setTagCompound(nbttagcompound);
		}

		this.beeProgress = queen.getHealth();
		this.beeProgressMax = queen.getMaxHealth();
	}

	private static void doProduction(IBee queen, IBeeHousing beeHousing, IBeeListener beeListener)
	{
		// Produce and add stacks
		ItemStack[] products = queen.produceStacks(beeHousing);
		if (products == null)
			return;
		beeListener.wearOutEquipment(1);

		IBeeHousingInventory beeInventory = beeHousing.getBeeInventory();

		for (ItemStack stack : products)
		{
			beeInventory.addProduct(stack, false);
		}
	}

	private static boolean addPendingProducts(IBeeHousingInventory beeInventory, Stack<ItemStack> spawn)
	{
		boolean housingHasSpace = true;

		while (!spawn.isEmpty())
		{
			ItemStack next = spawn.peek();
			if (beeInventory.addProduct(next, true))
				spawn.pop();
			else
			{
				housingHasSpace = false;
				break;
			}
		}

		return housingHasSpace;
	}

	/**
	 * Checks if a queen is alive. Much faster than reading the whole bee nbt
	 */
	private static boolean isQueenAlive(ItemStack queenStack)
	{
		if (queenStack == null)
			return false;
		NBTTagCompound nbtTagCompound = queenStack.getTagCompound();
		if (nbtTagCompound == null)
			return false;
		int health = nbtTagCompound.getInteger("Health");
		return health > 0;
	}

	// / BREEDING
	private void tickBreed()
	{
		this.beeProgressMax = totalBreedingTime;

		IBeeHousingInventory beeInventory = this.housing.getBeeInventory();

		ItemStack droneStack = beeInventory.getDrone();
		ItemStack princessStack = beeInventory.getQueen();

		EnumBeeType droneType = BeeManager.beeRoot.getType(droneStack);
		EnumBeeType princessType = BeeManager.beeRoot.getType(princessStack);
		if (droneType != EnumBeeType.DRONE || princessType != EnumBeeType.PRINCESS)
		{
			this.beeProgress = 0;
			return;
		}

		if (this.beeProgress < totalBreedingTime)
			this.beeProgress++;
		if (this.beeProgress < totalBreedingTime)
			return;

		// Mate and replace princess with queen
		IBee princess = BeeManager.beeRoot.getMember(princessStack);
		IBee drone = BeeManager.beeRoot.getMember(droneStack);
		princess.mate(drone);

		NBTTagCompound nbttagcompound = new NBTTagCompound();
		princess.writeToNBT(nbttagcompound);
		this.queenStack = new ItemStack(PluginApiculture.items.beeQueenGE);
		this.queenStack.setTagCompound(nbttagcompound);

		beeInventory.setQueen(this.queenStack);

		// Register the new queen with the breeding tracker
		BeeManager.beeRoot.getBreedingTracker(this.housing.getWorld(), this.housing.getOwner()).registerQueen(princess);

		// Remove drone
		beeInventory.getDrone().stackSize--;
		if (beeInventory.getDrone().stackSize <= 0)
			beeInventory.setDrone(null);

		// Reset breeding time
		this.queen = princess;
		this.beeProgress = princess.getHealth();
		this.beeProgressMax = princess.getMaxHealth();
	}

	private static Collection<ItemStack> killQueen(IBee queen, IBeeHousing beeHousing, IBeeListener beeListener)
	{
		if (queen == null)
			return Collections.emptySet();

		IBeeHousingInventory beeInventory = beeHousing.getBeeInventory();

		Collection<ItemStack> spawn;

		if (queen.canSpawn())
		{
			spawn = spawnOffspring(queen, beeHousing);
			beeListener.onQueenDeath();
			beeInventory.getQueen().stackSize = 0;
			beeInventory.setQueen(null);
		}
		else
		{
			Log.warning("Tried to spawn offspring off an unmated queen. Devolving her to a princess.");

			ItemStack convert = new ItemStack(PluginApiculture.items.beePrincessGE);
			NBTTagCompound nbttagcompound = new NBTTagCompound();
			queen.writeToNBT(nbttagcompound);
			convert.setTagCompound(nbttagcompound);

			spawn = Collections.singleton(convert);
			beeInventory.setQueen(null);
		}

		return spawn;
	}

	/**
	 * Creates the succeeding princess and between one and three drones.
	 */
	private static Collection<ItemStack> spawnOffspring(IBee queen, IBeeHousing beeHousing)
	{

		World world = beeHousing.getWorld();

		Stack<ItemStack> offspring = new Stack<>();
		IApiaristTracker breedingTracker = BeeManager.beeRoot.getBreedingTracker(world, beeHousing.getOwner());

		// Princess
		boolean secondPrincess = world.rand.nextInt(10000) < PluginApiculture.getSecondPrincessChance() * 100;
		int count = secondPrincess ? 2 : 1;
		while (count > 0)
		{
			count--;
			IBee heiress = queen.spawnPrincess(beeHousing);
			if (heiress != null)
			{
				ItemStack princess = BeeManager.beeRoot.getMemberStack(heiress, EnumBeeType.PRINCESS.ordinal());
				breedingTracker.registerPrincess(heiress);
				offspring.push(princess);
			}
		}

		// Drones
		IBee[] drones = queen.spawnDrones(beeHousing);
		for (IBee drone : drones)
		{
			ItemStack droneStack = BeeManager.beeRoot.getMemberStack(drone, EnumBeeType.DRONE.ordinal());
			breedingTracker.registerDrone(drone);
			offspring.push(droneStack);
		}

		IBeeHousingInventory beeInventory = beeHousing.getBeeInventory();

		Collection<ItemStack> spawn = new ArrayList<>();

		while (!offspring.isEmpty())
		{
			ItemStack spawned = offspring.pop();
			if (!beeInventory.addProduct(spawned, true))
				spawn.add(spawned);
		}

		return spawn;
	}

	/* CLIENT */

	@Override
	public void syncToClient()
	{
		World world = this.housing.getWorld();
		if (world != null && !world.isRemote)
			if (this.housing instanceof Entity)
				Proxies.net.sendNetworkPacket(new PacketBeeLogicActiveEntity(this.housing, (Entity) this.housing), world);
			else
				Proxies.net.sendNetworkPacket(new PacketBeeLogicActive(this.housing), world);
	}

	@Override
	public void syncToClient(EntityPlayerMP player)
	{
		World world = this.housing.getWorld();
		if (world != null && !world.isRemote)
			if (this.housing instanceof TileEntity)
				Proxies.net.sendToPlayer(new PacketBeeLogicActive(this.housing), player);
			else if (this.housing instanceof Entity)
				Proxies.net.sendToPlayer(new PacketBeeLogicActiveEntity(this.housing, (Entity) this.housing), player);
	}

	@Override
	public int getBeeProgressPercent()
	{
		if (this.beeProgressMax == 0)
			return 0;

		return Math.round(this.beeProgress * 100f / this.beeProgressMax);
	}

	@Override
	public boolean canDoBeeFX()
	{
		return this.active;
	}

	@Override
	public void doBeeFX()
	{
		if (this.queen != null)
			this.queen.doFX(this.effectData, this.housing);
	}

	private static class QueenCanWorkCache
	{
		private static final int ticksPerCheckQueenCanWork = 10;

		private Set<IErrorState> queenCanWorkCached = Collections.emptySet();
		private int queenCanWorkCooldown = 0;

		public Set<IErrorState> queenCanWork(IBee queen, IBeeHousing beeHousing)
		{
			if (this.queenCanWorkCooldown <= 0)
			{
				this.queenCanWorkCached = queen.getCanWork(beeHousing);
				this.queenCanWorkCooldown = ticksPerCheckQueenCanWork;
			}
			else
				this.queenCanWorkCooldown--;

			return this.queenCanWorkCached;
		}
	}

	private static class PollenHandler
	{
		private static final int MAX_POLLINATION_ATTEMPTS = 20;

		private IIndividual pollen;
		private int attemptedPollinations = 0;

		public void doPollination(IBee queen, IBeeHousing beeHousing, IBeeListener beeListener)
		{
			// Get pollen if none available yet
			if (this.pollen == null)
			{
				this.attemptedPollinations = 0;
				this.pollen = queen.retrievePollen(beeHousing);
				if (this.pollen != null)
					if (beeListener.onPollenRetrieved(this.pollen))
						this.pollen = null;
			}

			if (this.pollen != null)
			{
				this.attemptedPollinations++;
				if (queen.pollinateRandom(beeHousing, this.pollen) || this.attemptedPollinations >= MAX_POLLINATION_ATTEMPTS)
					this.pollen = null;
			}
		}
	}

}
