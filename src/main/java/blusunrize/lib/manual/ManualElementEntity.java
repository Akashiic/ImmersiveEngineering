package blusunrize.lib.manual;

import blusunrize.lib.manual.gui.ManualScreen;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

/** A creature that looks at the mouse */
public class ManualElementEntity extends SpecialManualElements
{
	private final Supplier<EntityLivingBase> entity;

	public ManualElementEntity(ManualInstance manual, Supplier<EntityLivingBase> entity)
	{
		super(manual);
		this.entity = Suppliers.memoize(entity);
	}

	private float getEntitySize()
	{
		return Math.max(entity.get().width, entity.get().height);
	}

	@Override
	public void render(ManualScreen gui, int x, int y, int mouseX, int mouseY)
	{
		float size = getEntitySize();
		int scale = (int)(size<=1?36: size<=3?28: 26-size);
		int yOff = getPixelsTaken()-4;
		GL11.glPushMatrix();
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GuiInventory.func_147046_a(x+60, y+yOff, scale, 60-mouseX, yOff/2f-mouseY, entity.get());
		GL11.glPopMatrix();
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glEnable(GL11.GL_BLEND);
	}

	@Override
	public int getPixelsTaken()
	{
		return getEntitySize()<=2?60: 90;
	}
}
