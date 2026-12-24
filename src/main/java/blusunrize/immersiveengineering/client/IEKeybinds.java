package blusunrize.immersiveengineering.client;

import cpw.mods.fml.client.registry.ClientRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.tool.IScrollwheel;
import blusunrize.immersiveengineering.api.tool.ZoomHandler;
import blusunrize.immersiveengineering.api.tool.ZoomHandler.IZoomTool;
import blusunrize.immersiveengineering.common.items.ItemShield;
import blusunrize.immersiveengineering.common.util.network.MessageMagnetEquip;
import blusunrize.immersiveengineering.common.util.network.MessageScrollwheelItem;

public class IEKeybinds
{
	private static final String CATEGORY = "key.categories.immersiveengineering";
	private static final int MIDDLE_MOUSE = -98;
	public static final SharedKey railgunZoom = new SharedKey("key.immersiveengineering.railgunZoom", MIDDLE_MOUSE);

	/** Does the same as turning the mouse wheel */
	public static final SharedKey chemthrowerSwitch = new SharedKey("key.immersiveengineering.chemthrowerSwitch", Keyboard.KEY_NONE);

	/** Pressed twice, it pulls a shield into the hand or puts it back */
	public static final SharedKey magnetEquip = new SharedKey("key.immersiveengineering.magnetEquip", Keyboard.KEY_S);
	private static final int DOUBLE_TAP_TIME = 7;
	private static int lastMagnetTap = -DOUBLE_TAP_TIME;

	public static void register()
	{
		ClientRegistry.registerKeyBinding(magnetEquip);
		ClientRegistry.registerKeyBinding(chemthrowerSwitch);
		ClientRegistry.registerKeyBinding(railgunZoom);
	}

	/** Called every tick */
	static void update(Minecraft mc)
	{
		EntityPlayer player = mc.thePlayer;
		ItemStack held = player==null?null: player.getCurrentEquippedItem();
		if(chemthrowerSwitch.wasPressed(mc)&&held!=null&&held.getItem() instanceof IScrollwheel)
			ImmersiveEngineering.packetHandler.sendToServer(new MessageScrollwheelItem(true));
		if(magnetEquip.wasPressed(mc)&&player!=null)
		{
			int time = player.ticksExisted-lastMagnetTap;
			lastMagnetTap = player.ticksExisted;
			if(time >= 0&&time <= DOUBLE_TAP_TIME)
				useMagnet(player);
		}
		if(railgunZoom.wasPressed(mc)&&getZoomSteps(player)!=null)
		{
			ZoomHandler.isZooming = !ZoomHandler.isZooming;
			float[] steps = getZoomSteps(player);
			if(ZoomHandler.isZooming&&steps.length > 0)
				ZoomHandler.fovZoom = steps[ZoomHandler.getCurrentZoomStep(steps)];
		}
	}

	private static void useMagnet(EntityPlayer player)
	{
		ItemStack held = player.getCurrentEquippedItem();
		if(held!=null&&held.getItem() instanceof ItemShield)
		{
			if(ItemShield.getPreviousSlot(held) >= 0)
				ImmersiveEngineering.packetHandler.sendToServer(new MessageMagnetEquip(-1));
			return;
		}
		for(int i = 0; i < player.inventory.mainInventory.length; i++)
		{
			ItemStack stack = player.inventory.mainInventory[i];
			if(stack!=null&&stack.getItem() instanceof ItemShield&&((ItemShield)stack.getItem()).isMagnetic(stack))
			{
				ImmersiveEngineering.packetHandler.sendToServer(new MessageMagnetEquip(i));
				return;
			}
		}
	}

	/** @return the steps of what the player holds, or null if it can't zoom */
	static float[] getZoomSteps(EntityPlayer player)
	{
		ItemStack held = player==null?null: player.getCurrentEquippedItem();
		if(held==null||!(held.getItem() instanceof IZoomTool)||!((IZoomTool)held.getItem()).canZoom(held, player))
			return null;
		float[] steps = ((IZoomTool)held.getItem()).getZoomSteps(held, player);
		return steps==null?new float[0]: steps;
	}

	/**
	 * In this version only one binding gets the presses of a key, and the default keys here are also those for picking
	 * blocks and walking backwards. So the game doesn't get to know the key, and this looks at the keyboard and mouse itself.
	 */
	public static class SharedKey extends KeyBinding
	{
		private final int defaultKey;
		private int key;
		private boolean wasDown = false;

		SharedKey(String name, int key)
		{
			super(name, Keyboard.KEY_NONE, CATEGORY);
			this.defaultKey = this.key = key;
		}

		@Override
		public int getKeyCode()
		{
			return key;
		}
		@Override
		public void setKeyCode(int key)
		{
			this.key = key;
		}
		@Override
		public int getKeyCodeDefault()
		{
			return defaultKey;
		}

		public boolean isDown(Minecraft mc)
		{
			if(key==Keyboard.KEY_NONE||mc.currentScreen!=null)
				return false;
			return key < 0?Mouse.isButtonDown(key+100): Keyboard.isKeyDown(key);
		}
		/** Has to be asked once per tick */
		boolean wasPressed(Minecraft mc)
		{
			boolean down = isDown(mc);
			boolean pressed = down&&!wasDown;
			wasDown = down;
			return pressed;
		}
	}
}
