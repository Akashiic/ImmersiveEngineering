package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.common.items.BannerPattern;
import blusunrize.immersiveengineering.api.shader.IShaderItem;
import blusunrize.immersiveengineering.api.wires.CatenaryData;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;
import blusunrize.immersiveengineering.common.util.network.MessagePowerpackAntenna;
import cofh.api.energy.IEnergyContainerItem;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** The powerpack as an item, and on the back of someone with its wires */
public class PowerpackRenderer extends ToolRenderer
{
	private static final PowerpackRenderer INSTANCE = new PowerpackRenderer();
	private static final int COPPER = 0xeda044;
	private static final int STEEL = 0xa4afb0;
	/** Where the antennas of players are, by the ends of the wire */
	private static final Map<UUID, ChunkCoordinates[]> ATTACHED = new HashMap<UUID, ChunkCoordinates[]>();

	public PowerpackRenderer()
	{
		super("powerpack");
	}

	public static void setAttached(MessagePowerpackAntenna message)
	{
		if(message.remove)
			ATTACHED.remove(message.player);
		else
			ATTACHED.put(message.player, new ChunkCoordinates[]{message.from, message.to});
	}

	@Override
	protected void render(ItemStack stack, Place place, EntityLivingBase holder)
	{
		draw(stack, false);
	}
	private void draw(ItemStack stack, boolean hasPost)
	{
		NBTTagCompound upgrades = IEContent.itemPowerpack.getUpgrades(stack);
		List<String> parts = new ArrayList<String>(Arrays.asList("base", "chest"));
		if(upgrades.getBoolean("antenna"))
			parts.add("antenna");
		if(upgrades.getBoolean("induction"))
		{
			parts.add("induction");
			parts.add("induction_tubes");
		}
		if(upgrades.getBoolean("tesla"))
			parts.add("tesla_coil");
		if(hasPost)
			parts.add("banner_post");
		MachineRenderer.draw(model, parts.toArray(new String[0]));
	}

	/** Is called where the model of the wearer has its neck, with y going down */
	static void renderWorn(ItemStack stack, EntityLivingBase wearer, ModelBiped biped, float partialTicks)
	{
		boolean crouches = biped.bipedBody.rotateAngleX!=0;
		ItemStack banner = IEContent.itemPowerpack.getBanner(stack);
		ClientUtils.bindAtlas(0);
		GL11.glPushMatrix();
		GL11.glRotatef(180, 1, 0, 0);
		if(crouches)
			GL11.glRotatef(28.65f, 1, 0, 0);
		GL11.glTranslatef(0, -.37f, -.187f);
		INSTANCE.applyDisplay(Place.FRAME);
		GL11.glTranslatef(-.5f, -.5f, -.5f);
		INSTANCE.draw(stack, banner!=null);
		if(banner!=null)
			drawBanner(banner);
		GL11.glPopMatrix();

		ClientUtils.bindAtlas(0);
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT|GL11.GL_LIGHTING_BIT|GL11.GL_CURRENT_BIT);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		ItemStack held = wearer.getHeldItem();
		if(held!=null&&held.getItem() instanceof IEnergyContainerItem)
		{
			GL11.glPushMatrix();
			GL11.glScalef(1, -1, 1);
			drawWire(CatenaryData.create(WireUtils.vec(-.484375, -.75, crouches?.625: .25), getHand(biped.bipedRightArm), crouches?1.25: 1.5), .015625, COPPER);
			GL11.glPopMatrix();
		}
		if(IEContent.itemPowerpack.getUpgrades(stack).getBoolean("antenna"))
			drawAntenna(wearer, partialTicks);
		GL11.glPopAttrib();
		GL11.glColor4f(1, 1, 1, 1);
	}
	private static Vec3 getHand(ModelRenderer arm)
	{
		Vec3 hand = WireUtils.vec(-.0625, -.625, 0);
		hand.rotateAroundX(-arm.rotateAngleX);
		hand.rotateAroundY(arm.rotateAngleY);
		hand.rotateAroundZ(-arm.rotateAngleZ);
		return hand.addVector(arm.rotationPointX/16, -arm.rotationPointY/16, arm.rotationPointZ/16);
	}
	private static void drawWire(CatenaryData catenary, double radius, int colour)
	{
		int light = (int)OpenGlHelper.lastBrightnessY<<16|(int)OpenGlHelper.lastBrightnessX;
		int[] lights = new int[Connection.RENDER_POINTS_PER_WIRE+1];
		Arrays.fill(lights, light);
		Tessellator tes = Tessellator.instance;
		tes.startDrawingQuads();
		WireRenderer.addWire(tes, catenary, radius, colour, lights);
		tes.draw();
	}
	private static void drawAntenna(EntityLivingBase wearer, float partialTicks)
	{
		float yaw = wearer.prevRenderYawOffset+(wearer.renderYawOffset-wearer.prevRenderYawOffset)*partialTicks;
		Vec3 base = WireUtils.vec(-.09375, -.3125, .21875);
		base.rotateAroundY((float)Math.toRadians(-yaw));
		Vec3 tip = base.addVector(0, -2.5, 0);
		double slack = 1;
		Connection connection = findConnection(wearer);
		if(connection!=null)
		{
			double x = wearer.lastTickPosX+(wearer.posX-wearer.lastTickPosX)*partialTicks-connection.getEndA().getX();
			double y = wearer.lastTickPosY+(wearer.posY-wearer.lastTickPosY)*partialTicks-wearer.yOffset-connection.getEndA().getY();
			double z = wearer.lastTickPosZ+(wearer.posZ-wearer.lastTickPosZ)*partialTicks-connection.getEndA().getZ();
			Vec3 delta = connection.getCatenaryData().delta, offset = connection.getEndAOffset();
			double along = ((x-offset.xCoord)*delta.xCoord+(y+2.5-offset.yCoord)*delta.yCoord+(z-offset.zCoord)*delta.zCoord)/delta.dotProduct(delta);
			Vec3 point = connection.getPoint(Math.max(0, Math.min(1, along)), connection.getEndA());
			tip = WireUtils.vec((x-point.xCoord)*1.02, (y+1.25-point.yCoord)*1.02, (z-point.zCoord)*1.02);
			slack += point.distanceTo(WireUtils.vec(x, y+2.5, z))*.005;
		}
		GL11.glPushMatrix();
		GL11.glRotatef(-yaw, 0, 1, 0);
		GL11.glScalef(-1, 1, 1);
		drawWire(CatenaryData.create(base, tip, slack), .03125, STEEL);
		GL11.glPopMatrix();
	}
	private static Connection findConnection(EntityLivingBase wearer)
	{
		ChunkCoordinates[] ends = ATTACHED.get(wearer.getUniqueID());
		if(ends==null)
			return null;
		GlobalWireNetwork net = GlobalWireNetwork.getNetwork(wearer.worldObj);
		for(ConnectionPoint point : net.getAllConnectorsIn(ends[0].posX>>4, ends[0].posZ>>4))
			if(point.position.equals(ends[0]))
			{
				LocalWireNetwork local = net.getNullableLocalNet(point);
				if(local!=null)
					for(Connection connection : local.getConnections(point))
						if(!connection.isInternal()&&connection.getEndA().equals(point)&&connection.getEndB().position.equals(ends[1]))
							return connection;
			}
		return null;
	}

	/** The big cloth of the model, with the texture coordinates that it has there */
	private static final double[][][] CLOTH = {
			{{-.25, 1.0625, -1, .015625, .015625}, {-.25, 1.0625, -.375, .328125, .015625}, {-.25, -.1875, -.375, .328125, .640625}, {-.25, -.1875, -1, .015625, .640625}},
			{{-.3125, 1.0625, -1, .015625, .015625}, {-.3125, -.1875, -1, .015625, .640625}, {-.3125, -.1875, -.375, .328125, .640625}, {-.3125, 1.0625, -.375, .328125, .015625}},
			{{-.25, 1.0625, -1, .015625, .015625}, {-.25, -.1875, -1, .015625, .640625}, {-.3125, -.1875, -1, .03125, .640625}, {-.3125, 1.0625, -1, .03125, .015625}},
			{{-.25, -.1875, -.375, .3125, .640625}, {-.25, 1.0625, -.375, .3125, .015625}, {-.3125, 1.0625, -.375, .328125, .015625}, {-.3125, -.1875, -.375, .328125, .640625}},
			{{-.25, -.1875, -.375, .328125, .625}, {-.3125, -.1875, -.375, .328125, .640625}, {-.3125, -.1875, -1, .015625, .640625}, {-.25, -.1875, -1, .015625, .625}}
	};
	private static final float[][] CLOTH_NORMALS = {{1, 0, 0}, {-1, 0, 0}, {0, 0, -1}, {0, 0, 1}, {0, -1, 0}};
	/** The textures of the patterns by the short names that items have for them */
	private static final Map<String, String> PATTERNS = new HashMap<String, String>();

	static
	{
		for(String pattern : ("bl square_bottom_left,br square_bottom_right,tl square_top_left,tr square_top_right,bs stripe_bottom,ts stripe_top,ls stripe_left,rs stripe_right,"
				+"cs stripe_center,ms stripe_middle,drs stripe_downright,dls stripe_downleft,ss small_stripes,cr cross,sc straight_cross,bt triangle_bottom,tt triangle_top,"
				+"bts triangles_bottom,tts triangles_top,ld diagonal_left,rd diagonal_up_right,lud diagonal_up_left,rud diagonal_right,mc circle,mr rhombus,vh half_vertical,"
				+"hh half_horizontal,vhr half_vertical_right,hhb half_horizontal_bottom,bo border,cbo curly_border,cre creeper,gra gradient,gru gradient_up,bri bricks,sku skull,"
				+"flo flower,moj mojang").split(","))
			PATTERNS.put(pattern.split(" ")[0], pattern.split(" ")[1]);
		for(BannerPattern pattern : BannerPattern.values())
			PATTERNS.put(pattern.id, pattern.texture);
	}

	/** Draws the cloth with the textures of the mod that the banner is from */
	private static void drawBanner(ItemStack banner)
	{
		if(banner.getItem() instanceof IShaderItem)
		{
			if(ShaderTexture.bindBanner(((IShaderItem)banner.getItem()).getShaderName(banner)))
				drawCloth();
			return;
		}
		NBTTagCompound tag = banner.hasTagCompound()?banner.getTagCompound(): new NBTTagCompound();
		if(tag.hasKey("BlockEntityTag"))
			tag = tag.getCompoundTag("BlockEntityTag");
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT|GL11.GL_COLOR_BUFFER_BIT|GL11.GL_DEPTH_BUFFER_BIT);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glDepthFunc(GL11.GL_LEQUAL);
		drawCloth("base", tag.hasKey("Base")?tag.getInteger("Base"): banner.getItemDamage());
		NBTTagList patterns = tag.getTagList("Patterns", 10);
		for(int i = 0; i < patterns.tagCount(); i++)
		{
			String texture = PATTERNS.get(patterns.getCompoundTagAt(i).getString("Pattern"));
			if(texture!=null)
				drawCloth(texture, patterns.getCompoundTagAt(i).getInteger("Color"));
		}
		GL11.glPopAttrib();
		GL11.glColor4f(1, 1, 1, 1);
	}
	private static void drawCloth(String texture, int dye)
	{
		ClientUtils.bindTexture("textures/entity/banner/"+texture+".png");
		int colour = RedstoneChannels.getColour(dye&15);
		GL11.glColor4f((colour>>16&255)/255f, (colour>>8&255)/255f, (colour&255)/255f, 1);
		drawCloth();
	}
	private static void drawCloth()
	{
		Tessellator tes = Tessellator.instance;
		tes.startDrawingQuads();
		for(int face = 0; face < CLOTH.length; face++)
		{
			tes.setNormal(CLOTH_NORMALS[face][0], CLOTH_NORMALS[face][1], CLOTH_NORMALS[face][2]);
			for(double[] corner : CLOTH[face])
				tes.addVertexWithUV(corner[0], corner[1], corner[2], corner[3], corner[4]);
		}
		tes.draw();
	}
}
