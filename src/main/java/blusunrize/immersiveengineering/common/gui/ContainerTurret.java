package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.InventoryPlayer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTurret;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTurretGun;

public class ContainerTurret extends ContainerMachine<TileEntityTurret>
{
	public ContainerTurret(InventoryPlayer player, TileEntityTurret turret)
	{
		super(turret);
		if(turret instanceof TileEntityTurretGun)
		{
			addSlotToContainer(new IESlot.Restricted(this, turret, TileEntityTurretGun.BULLETS, 134, 13, TileEntityTurretGun::isBullet));
			addSlotToContainer(new IESlot.Output(this, turret, TileEntityTurretGun.CASINGS, 134, 49));
		}
		addPlayerSlots(player, 8, 109);
	}
}
