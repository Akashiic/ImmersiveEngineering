package blusunrize.immersiveengineering.client.render;

import com.google.gson.JsonObject;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import blusunrize.immersiveengineering.client.canon.CanonModels;
import blusunrize.immersiveengineering.common.blocks.ICanonBlock;

/** Draws the items of canonical blocks as big and turned as their models want it */
public class ItemRenderCanon implements IItemRenderer
{
	//What blocks have in general
	private static final float GROUND_SCALE = .25f;
	private static final float THIRD_PERSON_SCALE = .375f;
	private static final float FIRST_PERSON_SCALE = .4f;
	private final boolean always;
	/** What the item looks like if it is no block itself */
	private final ICanonBlock shown;

	/** @param always also for items without settings, because their looks depend on more than their damage */
	public ItemRenderCanon(boolean always)
	{
		this.always = always;
		this.shown = null;
	}
	/** For an item that looks like a block */
	public ItemRenderCanon(ICanonBlock shown)
	{
		this.always = true;
		this.shown = shown;
	}
	private ICanonBlock getBlock(ItemStack stack)
	{
		return shown==null?(ICanonBlock)Block.getBlockFromItem(stack.getItem()): shown;
	}
	private JsonObject getDisplay(ItemStack stack)
	{
		String look = getBlock(stack).getItemLook(stack, stack.getItemDamage());
		return look==null?null: CanonModels.getDisplay(look);
	}

	@Override
	public boolean handleRenderType(ItemStack stack, ItemRenderType type)
	{
		return type!=ItemRenderType.FIRST_PERSON_MAP&&(always||getDisplay(stack)!=null);
	}
	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper)
	{
		return type!=ItemRenderType.INVENTORY||getDisplay(stack)==null;
	}
	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data)
	{
		ICanonBlock block = getBlock(stack);
		JsonObject display = getDisplay(stack);
		GL11.glPushMatrix();
		if(type==ItemRenderType.EQUIPPED||type==ItemRenderType.EQUIPPED_FIRST_PERSON)
			GL11.glTranslatef(.5f, .5f, .5f);
		if(display!=null)
			if(type==ItemRenderType.INVENTORY)
				moveIntoSlot(display.getAsJsonObject("gui"));
			else
			{
				float scale = type==ItemRenderType.ENTITY?display.get("ground").getAsFloat()/GROUND_SCALE:
						type==ItemRenderType.EQUIPPED?display.get("third_person").getAsFloat()/THIRD_PERSON_SCALE:
						display.get("first_person").getAsFloat()/FIRST_PERSON_SCALE;
				GL11.glScalef(scale, scale, scale);
			}
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		BlockRenderCanon.renderItem(block, stack, stack.getItemDamage());
		GL11.glPopMatrix();
	}
	private static void moveIntoSlot(JsonObject gui)
	{
		float[] translation = getNumbers(gui, "translation");
		float[] rotation = getNumbers(gui, "rotation");
		float[] scale = getNumbers(gui, "scale");
		GL11.glTranslatef(8, 8, 10);
		GL11.glScalef(16, -16, 16);
		GL11.glTranslatef(translation[0]/16, translation[1]/16, translation[2]/16);
		GL11.glRotatef(rotation[0], 1, 0, 0);
		GL11.glRotatef(rotation[1], 0, 1, 0);
		GL11.glRotatef(rotation[2], 0, 0, 1);
		GL11.glScalef(scale[0], scale[1], scale[2]);
		//Undoes the turn of items in general
		GL11.glRotatef(180, 0, 1, 0);
	}
	private static float[] getNumbers(JsonObject json, String name)
	{
		float[] numbers = new float[3];
		for(int i=0; i<3; i++)
			numbers[i] = json.getAsJsonArray(name).get(i).getAsFloat();
		return numbers;
	}
}
