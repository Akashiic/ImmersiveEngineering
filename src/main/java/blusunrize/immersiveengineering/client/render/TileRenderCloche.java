package blusunrize.immersiveengineering.client.render;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.crafting.ClocheRecipe;
import blusunrize.immersiveengineering.api.crafting.ClocheRenderFunction.Plant;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCloche;

/** Draws what grows below the glass */
public class TileRenderCloche extends TileEntitySpecialRenderer
{
	private final PlantView view = new PlantView();

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks)
	{
		TileEntityCloche cloche = (TileEntityCloche)tile;
		World world = tile.getWorldObj();
		ClocheRecipe recipe = cloche.dummy!=0||world==null?null: cloche.getRecipe();
		if(recipe==null || recipe.renderFunction==null)
			return;
		ItemStack seed = cloche.getStackInSlot(TileEntityCloche.SEED);
		float growth = cloche.getShownGrowth(recipe);
		float scale = recipe.renderFunction.getScale(seed, growth);
		int light = world.getLightBrightnessForSkyBlocks(tile.xCoord, tile.yCoord+1, tile.zCoord, 0);
		float lightX = OpenGlHelper.lastBrightnessX, lightY = OpenGlHelper.lastBrightnessY;
		GL11.glPushMatrix();
		GL11.glTranslated(x, y+1.0625, z);
		GL11.glTranslatef((1-scale)/2, 0, (1-scale)/2);
		GL11.glScalef(scale, scale, scale);
		ClientUtils.bindAtlas(0);
		RenderHelper.disableStandardItemLighting();
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_CULL_FACE);
		for(Plant plant : recipe.renderFunction.getPlants(seed, growth))
		{
			if(plant.scale<=0)
				continue;
			GL11.glPushMatrix();
			GL11.glTranslatef(plant.x, plant.y, plant.z);
			GL11.glScalef(plant.scale, plant.scale, plant.scale);
			view.draw(plant, world.getBiomeGenForCoords(tile.xCoord, tile.zCoord), light);
			GL11.glPopMatrix();
		}
		GL11.glEnable(GL11.GL_CULL_FACE);
		RenderHelper.enableStandardItemLighting();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
		GL11.glPopMatrix();
	}
}
