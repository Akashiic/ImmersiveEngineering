package blusunrize.immersiveengineering.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.client.canon.CanonModels;

/** Shows an item with a canonical model of its own, moved and turned in each place like the model says */
public class ToolRenderer implements IItemRenderer
{
	/** Where an item is shown, by the names that the models have for it */
	protected enum Place
	{
		GUI("gui"), GROUND("ground"), FRAME("fixed"), THIRD_PERSON("thirdperson_righthand"), FIRST_PERSON("firstperson_righthand");

		final String name;

		Place(String name)
		{
			this.name = name;
		}
		public boolean isHeld()
		{
			return this==THIRD_PERSON||this==FIRST_PERSON;
		}
	}

	protected final String model;

	/** @param name of the canonical item */
	public ToolRenderer(String name)
	{
		this.model = "tool_"+name;
	}

	/** Moves the item as a whole, on top of what its model says */
	protected void pose(ItemStack stack, Place place, EntityLivingBase holder)
	{
	}
	/** Draws the item like it stands in its model. The sheet of the blocks is bound. */
	protected void render(ItemStack stack, Place place, EntityLivingBase holder)
	{
		MachineRenderer.draw(model);
	}

	@Override
	public boolean handleRenderType(ItemStack stack, ItemRenderType type)
	{
		return type!=ItemRenderType.FIRST_PERSON_MAP;
	}
	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper)
	{
		//Without the last one, the game gets out of the way of items that lie around or hang in a frame
		return type!=ItemRenderType.INVENTORY && !(type==ItemRenderType.ENTITY&&helper==ItemRendererHelper.BLOCK_3D);
	}
	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data)
	{
		Place place = type==ItemRenderType.INVENTORY?Place.GUI: type==ItemRenderType.EQUIPPED?Place.THIRD_PERSON:
				type==ItemRenderType.EQUIPPED_FIRST_PERSON?Place.FIRST_PERSON: RenderItem.renderInFrame?Place.FRAME: Place.GROUND;
		EntityLivingBase holder = place.isHeld()&&data.length>1&&data[1] instanceof EntityLivingBase?(EntityLivingBase)data[1]: null;
		JsonObject display = CanonModels.getToolDisplay(model);
		display = display==null?null: display.getAsJsonObject(place.name);

		GL11.glPushMatrix();
		undoGame(place, display, stack, holder);
		if(display!=null)
			apply(display);
		pose(stack, place, holder);
		draw(stack, place, holder, type!=ItemRenderType.INVENTORY);
		GL11.glPopMatrix();
	}
	/** Goes from the end of an arm of a biped to where the canonical game starts with the display of what is in the hand */
	protected static void moveToHand(boolean left)
	{
		GL11.glRotatef(-90, 1, 0, 0);
		GL11.glRotatef(180, 0, 1, 0);
		GL11.glTranslatef(left?-.0625f: .0625f, .125f, -.625f);
	}
	/** Draws the model around the current position */
	protected void draw(ItemStack stack, Place place, EntityLivingBase holder, boolean rescales)
	{
		GL11.glTranslatef(-.5f, -.5f, -.5f);
		boolean culls = GL11.glIsEnabled(GL11.GL_CULL_FACE);
		boolean blends = GL11.glIsEnabled(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glColor4f(1, 1, 1, 1);
		ClientUtils.bindAtlas(0);
		render(stack, place, holder);
		GL11.glColor4f(1, 1, 1, 1);
		if(rescales)
			GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		if(!blends)
			GL11.glDisable(GL11.GL_BLEND);
		if(culls)
			GL11.glEnable(GL11.GL_CULL_FACE);
	}

	/** Goes from where this version of the game puts an item to where the canonical one starts with the display of its model */
	private static void undoGame(Place place, JsonObject display, ItemStack stack, EntityLivingBase holder)
	{
		switch(place)
		{
			case GUI:
				GL11.glTranslatef(8, 8, 10);
				GL11.glScalef(16, -16, 16);
				break;
			case GROUND:
				GL11.glScalef(2, 2, 2);
				GL11.glTranslatef(0, .25f*(display!=null&&display.has("scale")?display.getAsJsonArray("scale").get(1).getAsFloat(): 1), 0);
				break;
			case FRAME:
				GL11.glTranslatef(0, .08f, 0);
				GL11.glRotatef(180, 0, 1, 0);
				break;
			case THIRD_PERSON:
				GL11.glTranslatef(.5f, .5f, .5f);
				GL11.glScalef(-1/.375f, -1/.375f, 1/.375f);
				GL11.glRotatef(-45, 0, 1, 0);
				GL11.glRotatef(-20, 1, 0, 0);
				GL11.glTranslatef(0, -.1875f, .3125f);
				GL11.glTranslatef(.0625f, -.4375f, -.0625f);
				moveToHand(false);
				break;
			case FIRST_PERSON:
				GL11.glTranslatef(.5f, .5f, .5f);
				if(stack.getItemUseAction()==EnumAction.block&&holder instanceof EntityPlayer&&((EntityPlayer)holder).isUsingItem())
				{
					GL11.glRotatef(-60, 0, 1, 0);
					GL11.glRotatef(80, 1, 0, 0);
					GL11.glRotatef(-30, 0, 1, 0);
					GL11.glTranslatef(.5f, -.2f, 0);
				}
				GL11.glScalef(2.5f, 2.5f, 2.5f);
				GL11.glRotatef(-45, 0, 1, 0);
				break;
		}
	}
	/** Moves and turns the item like its model wants it in this place */
	protected void applyDisplay(Place place)
	{
		JsonObject display = CanonModels.getToolDisplay(model);
		if(display!=null&&display.has(place.name))
			apply(display.getAsJsonObject(place.name));
	}
	private static void apply(JsonObject display)
	{
		float[] translation = getNumbers(display, "translation", 0);
		GL11.glTranslatef(translation[0]/16, translation[1]/16, translation[2]/16);
		rotate(getNumbers(display, "rotation", 0));
		float[] scale = getNumbers(display, "scale", 1);
		GL11.glScalef(scale[0], scale[1], scale[2]);
		rotate(getNumbers(display, "right_rotation", 0));
	}
	private static void rotate(float[] angles)
	{
		GL11.glRotatef(angles[0], 1, 0, 0);
		GL11.glRotatef(angles[1], 0, 1, 0);
		GL11.glRotatef(angles[2], 0, 0, 1);
	}
	private static float[] getNumbers(JsonObject json, String name, float standard)
	{
		if(!json.has(name))
			return new float[]{standard, standard, standard};
		JsonArray numbers = json.getAsJsonArray(name);
		return new float[]{numbers.get(0).getAsFloat(), numbers.get(1).getAsFloat(), numbers.get(2).getAsFloat()};
	}
}
