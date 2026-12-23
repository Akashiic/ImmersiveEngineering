package blusunrize.immersiveengineering.api.tool;

import blusunrize.immersiveengineering.common.util.MineableBlocks;
import net.minecraft.block.Block;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraft.util.ChunkCoordinates;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

/**
 * @author BluSunrize - 28.05.2015
 *
 * An interface for items to make custom drill heads
 */
public interface IDrillHead
{
	/**Called before a block is broken by the head
	 * Return true to prevent the block from being broken
	 */
	public boolean beforeBlockbreak(ItemStack drill, ItemStack head, EntityPlayer player);
	
	/**Called after a block is broken by the head
	 * Damage should not be applied here but in the specific method.
	 */
	public void afterBlockbreak(ItemStack drill, ItemStack head, EntityPlayer player);
	
	/**@return The diameter (NOT radius) that this drill will be able to dig
	 */
	public int getMiningSize(ItemStack head);
	
	/**@return The depth of blocks that this drill will be able to dig
	 */
	public int getMiningDepth(ItemStack head);
	
	/**@return The mining level of the drill
	 */
	public int getMiningLevel(ItemStack head);
	
	/**@return The speed of the drill
	 */
	public float getMiningSpeed(ItemStack head);
	
	/**@return The damage the head does when equipped on the drill
	 */
	public float getAttackDamage(ItemStack head);

	/**@return The current damage of the drill head
	 * Used to determine whether the head can be used
	 */
	public int getHeadDamage(ItemStack head);
	/**@return The maximum damage of the dril head
	 * Used to determine whether the head can be used
	 */
	public int getMaximumHeadDamage(ItemStack head);
	
	/**Apply damage to the drill head here
	 */
	public void damageHead(ItemStack head, int damage);
	
	/**Return the texture of the drill head
	 * Look at IE's default texture for the UV layout
	 * This IIcon should be stitched in the item sheet
	 */
	public IIcon getDrillTexture(ItemStack drill, ItemStack head);

	/**@return The blocks that are dug together with the one that the player looks at
	 */
	public default List<ChunkCoordinates> getExtraBlocksDug(ItemStack head, World world, EntityPlayer player, MovingObjectPosition target)
	{
		List<ChunkCoordinates> extra = new ArrayList<ChunkCoordinates>();
		if(target.typeOfHit!=MovingObjectPosition.MovingObjectType.BLOCK)
			return extra;
		int side = target.sideHit;
		int diameter = getMiningSize(head);
		int depth = getMiningDepth(head);
		int startX = target.blockX, startY = target.blockY, startZ = target.blockZ;
		Block block = world.getBlock(startX, startY, startZ);
		float maxHardness = 1;
		if(!block.isAir(world, startX, startY, startZ))
			maxHardness = Math.max(0, block.getPlayerRelativeBlockHardness(player, world, startX, startY, startZ)*.4f);
		if(diameter%2==0)
		{
			if(side < 4&&target.hitVec.xCoord-target.blockX < .5)
				startX -= diameter/2;
			if(side > 1&&target.hitVec.yCoord-target.blockY < .5)
				startY -= diameter/2;
			if((side < 2||side > 3)&&target.hitVec.zCoord-target.blockZ < .5)
				startZ -= diameter/2;
		}
		else
		{
			startX -= side > 3?0: diameter/2;
			startY -= side < 2?0: diameter/2;
			startZ -= side==2||side==3?0: diameter/2;
		}
		for(int dd = 0; dd < depth; dd++)
			for(int dw = 0; dw < diameter; dw++)
				for(int dh = 0; dh < diameter; dh++)
				{
					int x = startX+(side > 3?dd: dw);
					int y = startY+(side < 2?dd: dh);
					int z = startZ+(side < 2?dh: side > 3?dw: dd);
					if(x==target.blockX&&y==target.blockY&&z==target.blockZ||world.isAirBlock(x, y, z))
						continue;
					block = world.getBlock(x, y, z);
					int meta = world.getBlockMetadata(x, y, z);
					if(block.canHarvestBlock(player, meta)&&MineableBlocks.isForDrill(block, meta)&&block.getPlayerRelativeBlockHardness(player, world, x, y, z) >= maxHardness)
						extra.add(new ChunkCoordinates(x, y, z));
				}
		return extra;
	}
}
