package blusunrize.immersiveengineering.client.canon;

import blusunrize.immersiveengineering.api.shader.ShaderLayer;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry.ShaderRegistryEntry;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.google.common.base.Charsets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidRegistry;
import blusunrize.immersiveengineering.client.render.MachineRenderer;
import blusunrize.immersiveengineering.client.render.RevolverRenderer;
import blusunrize.immersiveengineering.common.blocks.ICanonBlock;
import blusunrize.immersiveengineering.common.util.IELogger;
import blusunrize.immersiveengineering.common.util.chickenbones.Matrix4;
import blusunrize.immersiveengineering.common.util.inventory.CrateVariant;

/** Reads the models that tools/parity/bake_models.py made and finds the faces for the looks of {@link ICanonBlock} */
public class CanonModels
{
	private static final String FOLDER = "canon/";
	private static final JsonObject CONVEYOR_DISPLAY = new JsonParser().parse(ConveyorModels.DISPLAY).getAsJsonObject();
	private static final Map<String, JsonObject> states = new HashMap<String, JsonObject>();
	/** Textures that no model has of its own */
	private static final String[] TOOL_HEADS = {"drill_iron", "sawblade_blade", "rockcutter_blade", "grindingdisk_blade"};

	private static final Map<String, Model> models = new HashMap<String, Model>();
	private static final Map<String, CanonQuad[][][]> looks = new ConcurrentHashMap<String, CanonQuad[][][]>();

	/** Reads everything anew and puts the textures on the sheet of the blocks */
	public static void load(IIconRegister register)
	{
		states.clear();
		models.clear();
		looks.clear();
		MachineRenderer.clear();
		try
		{
			JsonObject index = read("index");
			for(JsonElement name : index.getAsJsonArray("states"))
				states.put(name.getAsString(), read("states/"+name.getAsString()));
			for(JsonElement name : index.getAsJsonArray("models"))
				models.put(name.getAsString(), new Model(read("models/"+name.getAsString()), register));
			for(String texture : CrateVariant.TEXTURES)
				register.registerIcon(texture);
			for(String texture : ConveyorModels.ICONS)
				register.registerIcon(texture);
			for(String texture : RevolverRenderer.getTextures())
				register.registerIcon(texture);
			for(String texture : TOOL_HEADS)
				register.registerIcon("immersiveengineering:item/"+texture);
			for(ShaderRegistryEntry shader : ShaderRegistry.shaderRegistry.values())
				for(ShaderCase shaderCase : shader.getCases())
					if(shaderCase.stitchIntoSheet())
						for(ShaderLayer layer : shaderCase.getLayers())
							if(layer.getTexture()!=null)
								register.registerIcon(layer.getTexture().toString());
		} catch(IOException e)
		{
			IELogger.error("The block models could not be read: "+e);
		}
	}

	private static JsonObject read(String name) throws IOException
	{
		Reader reader = new InputStreamReader(Minecraft.getMinecraft().getResourceManager()
				.getResource(new ResourceLocation("immersiveengineering", FOLDER+name+".json")).getInputStream(), Charsets.UTF_8);
		try
		{
			return new JsonParser().parse(reader).getAsJsonObject();
		} finally
		{
			reader.close();
		}
	}

	/** How the item of a block is shown, or null */
	public static JsonObject getDisplay(String look)
	{
		if(look.startsWith(ConveyorModels.PREFIX))
			return CONVEYOR_DISPLAY;
		JsonObject state = states.get(look);
		return state==null?null: state.getAsJsonObject("display");
	}
	/** How a tool is shown in each place, or null */
	public static JsonObject getToolDisplay(String model)
	{
		Model found = models.get(model);
		return found==null?null: found.display;
	}
	/** An icon for particles, and wherever else a block needs one */
	public static IIcon getIcon(String look)
	{
		for(CanonQuad[][] part : getParts(look))
			if(part[0].length>0)
				return part[0][0].icon;
		return null;
	}

	/** The faces of a look: of each entry, one version is to be shown */
	public static CanonQuad[][][] getParts(String look)
	{
		CanonQuad[][][] parts = looks.get(look);
		// some mods ask for icons before there are any
		if(parts==null && models.isEmpty())
			return new CanonQuad[0][][];
		if(parts==null)
		{
			try
			{
				parts = find(look);
			} catch(RuntimeException e)
			{
				IELogger.error("There is no model for "+look+": "+e);
				parts = new CanonQuad[0][][];
			}
			looks.put(look, parts);
		}
		return parts;
	}

	private static final String COVER = "cover:";
	private static CanonQuad[][][] find(String look)
	{
		if(look.startsWith(ConveyorModels.PREFIX))
			return ConveyorModels.build(look);
		int split = look.indexOf('+');
		if(look.startsWith(COVER) && split<0)
			return new CanonQuad[][][]{{buildCover(look.substring(COVER.length()))}};
		if(split>=0)
		{
			CanonQuad[][][] first = find(look.substring(0, split)), others = find(look.substring(split+1));
			CanonQuad[][][] all = Arrays.copyOf(first, first.length+others.length);
			System.arraycopy(others, 0, all, first.length, others.length);
			return all;
		}
		split = look.indexOf('#');
		if(split>=0)
		{
			int layer = Integer.parseInt(look.substring(split+1));
			CanonQuad[][][] parts = find(look.substring(0, split));
			for(CanonQuad[][] part : parts)
				for(CanonQuad[] quads : part)
					for(int i=0; i<quads.length; i++)
						quads[i] = quads[i].toLayer(layer);
			return parts;
		}
		split = look.indexOf('~');
		if(split>=0)
		{
			CanonQuad[][][] parts = find(look.substring(0, split));
			Movement movement = new Movement(look.substring(split+1).split(","));
			for(CanonQuad[][] part : parts)
				for(CanonQuad[] quads : part)
					for(int i=0; i<quads.length; i++)
						quads[i] = movement.apply(quads[i]);
			return parts;
		}
		split = look.indexOf('^');
		if(split>=0)
			return turn(find(look.substring(0, split)), look.substring(look.indexOf("facing=")+7), Double.parseDouble(look.substring(split+1)));
		String cell = null;
		//The parts that show, each with the texture that it has instead of its own
		Map<String, String> visible = null;
		String rest = look;
		split = rest.indexOf('@');
		if(split>=0)
		{
			cell = rest.substring(split);
			rest = rest.substring(0, split);
		}
		split = rest.indexOf('{');
		if(split>=0)
		{
			visible = new HashMap<String, String>();
			for(String part : rest.substring(split+1, rest.length()-1).split(","))
			{
				int texture = part.indexOf('=');
				visible.put(texture<0?part: part.substring(0, texture), texture<0?null: part.substring(texture+1));
			}
			rest = rest.substring(0, split);
		}
		split = rest.indexOf('[');
		if(split<0)
		{
			//Moving parts have no states
			JsonElement item = states.containsKey(rest)?states.get(rest).get("item"): null;
			Model model = models.get(item==null||item.isJsonNull()?rest: item.getAsString());
			return new CanonQuad[][][]{{model.place(0, 0, false, visible, cell)}};
		}

		Map<String, String> properties = new HashMap<String, String>();
		for(String property : rest.substring(split+1, rest.length()-1).split(","))
			if(!property.isEmpty())
				properties.put(property.substring(0, property.indexOf('=')), property.substring(property.indexOf('=')+1));
		List<CanonQuad[][]> parts = new ArrayList<CanonQuad[][]>();
		for(JsonElement e : states.get(rest.substring(0, split)).getAsJsonArray("parts"))
		{
			JsonObject part = e.getAsJsonObject();
			boolean matches = false;
			for(JsonElement condition : part.getAsJsonArray("when"))
				matches |= matches(condition.getAsJsonObject(), properties);
			if(!matches)
				continue;
			JsonArray versions = part.getAsJsonArray("models");
			CanonQuad[][] quads = new CanonQuad[versions.size()][];
			for(int i=0; i<quads.length; i++)
			{
				JsonObject version = versions.get(i).getAsJsonObject();
				quads[i] = models.get(version.get("name").getAsString())
						.place(getInt(version, "x"), getInt(version, "y"), version.has("uvlock"), visible, cell);
			}
			parts.add(quads);
		}
		return parts.toArray(new CanonQuad[parts.size()][][]);
	}

	/** The corners of each side of a block, from the upper left one on, anticlockwise, as seen from outside */
	private static final int[][][] CORNERS = {
			{{0, 0, 1}, {0, 0, 0}, {1, 0, 0}, {1, 0, 1}}, {{0, 1, 0}, {0, 1, 1}, {1, 1, 1}, {1, 1, 0}},
			{{1, 1, 0}, {1, 0, 0}, {0, 0, 0}, {0, 1, 0}}, {{0, 1, 1}, {0, 0, 1}, {1, 0, 1}, {1, 1, 1}},
			{{0, 1, 0}, {0, 0, 0}, {0, 0, 1}, {0, 1, 1}}, {{1, 1, 1}, {1, 0, 1}, {1, 0, 0}, {1, 1, 0}}
	};
	/** A whole block around something else, with its inside like the canonical scaffoldings */
	private static CanonQuad[] buildCover(String name)
	{
		int split = name.indexOf('/');
		Block block = Block.getBlockFromName(name.substring(0, split));
		int meta = Integer.parseInt(name.substring(split+1));
		CanonQuad[] quads = new CanonQuad[12];
		for(int side=0; side<6; side++)
			for(int inside=0; inside<2; inside++)
			{
				float[] corners = new float[20];
				for(int i=0; i<4; i++)
				{
					int[] corner = CORNERS[side][inside==0?i: 3-i];
					for(int axis=0; axis<3; axis++)
						corners[i*5+axis] = inside==0?corner[axis]: corner[axis]==0?.0009765625f: .9990234375f;
					corners[i*5+3] = (inside==0?i>1: i<2)?1: 0;
					corners[i*5+4] = i==1||i==2?1: 0;
				}
				quads[side*2+inside] = new CanonQuad(corners, block.getIcon(side, meta), "cover", -1, -1, true);
			}
		return quads;
	}
	/** Turns models by the axis away from the side that they face */
	private static CanonQuad[][][] turn(CanonQuad[][][] parts, String facing, double angle)
	{
		ForgeDirection side = ForgeDirection.UNKNOWN;
		for(ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS)
			if(facing.startsWith(dir.name().toLowerCase(Locale.ENGLISH)))
				side = dir;
		Matrix4 matrix = new Matrix4();
		matrix.translate(.5, .5, .5).rotate(Math.toRadians(angle), -side.offsetX, -side.offsetY, -side.offsetZ).translate(-.5, -.5, -.5);
		for(CanonQuad[][] part : parts)
			for(CanonQuad[] quads : part)
				for(int i=0; i<quads.length; i++)
					quads[i] = transform(matrix, quads[i]);
		return parts;
	}
	private static CanonQuad transform(Matrix4 matrix, CanonQuad quad)
	{
		float[] corners = quad.corners.clone();
		for(int i=0; i<20; i+=5)
		{
			Vec3 corner = Vec3.createVectorHelper(corners[i], corners[i+1], corners[i+2]);
			matrix.apply(corner);
			corners[i] = (float)corner.xCoord;
			corners[i+1] = (float)corner.yCoord;
			corners[i+2] = (float)corner.zCoord;
		}
		return new CanonQuad(corners, quad.icon, quad.part, quad.tint, -1, quad.shaded);
	}

	private static boolean matches(JsonObject condition, Map<String, String> properties)
	{
		for(Map.Entry<String, JsonElement> entry : condition.entrySet())
			if(!Arrays.asList(entry.getValue().getAsString().split("\\|")).contains(properties.get(entry.getKey())))
				return false;
		return true;
	}

	private static int getInt(JsonObject object, String name)
	{
		return object.has(name)?object.get(name).getAsInt(): 0;
	}

	/** The end of a look after "~": a point of the model, the place in the block that it goes to, and turns around it in degrees */
	private static class Movement
	{
		private final float[] numbers = new float[9];
		private final Matrix4 matrix = new Matrix4();

		Movement(String[] numbers)
		{
			for(int i=0; i<9; i++)
				this.numbers[i] = Float.parseFloat(numbers[i]);
			matrix.translate(this.numbers[3], this.numbers[4], this.numbers[5]);
			matrix.rotate(Math.toRadians(this.numbers[7]), 0, 1, 0);
			matrix.rotate(Math.toRadians(this.numbers[8]), 0, 0, 1);
			matrix.rotate(Math.toRadians(this.numbers[6]), 1, 0, 0);
			matrix.translate(-this.numbers[0], -this.numbers[1], -this.numbers[2]);
		}

		CanonQuad apply(CanonQuad quad)
		{
			return transform(matrix, quad);
		}
	}

	/** @return how a part of a model gets the texture of a layer, for the looks */
	public static String getPart(String part, ShaderLayer layer, String ownTexture)
	{
		String texture = layer.getTexture()==null?ownTexture: layer.getTexture().toString();
		if(texture==null)
			return part;
		StringBuilder builder = new StringBuilder(part).append('=').append(texture);
		if(layer.getTexture()!=null && layer.getTextureBounds()!=null)
		{
			for(double bound : layer.getTextureBounds())
				builder.append(';').append(bound);
			if(layer.getCutoutBounds()!=null)
				for(double bound : layer.getCutoutBounds())
					builder.append(';').append(bound);
		}
		return builder.toString();
	}
	/**
	 * Puts a texture that is only for a part of the sheet onto a face
	 * @param bounds the part of the sheet that the texture is for, and maybe the part of the texture that goes there
	 * @return whether the face is in that part
	 */
	private static boolean fit(float[] corners, float[] bounds)
	{
		for(int i=0; i<20; i+=5)
			if(corners[i+3]<bounds[0] || corners[i+3]>bounds[2] || corners[i+4]<bounds[1] || corners[i+4]>bounds[3])
				return false;
		for(int i=0; i<20; i+=5)
			for(int axis=0; axis<2; axis++)
			{
				float pos = (corners[i+3+axis]-bounds[axis])/(bounds[axis+2]-bounds[axis]);
				corners[i+3+axis] = bounds.length<8?pos: bounds[axis+4]+pos*(bounds[axis+6]-bounds[axis+4]);
			}
		return true;
	}

	/** @param texture its name, "top:" and a block with its damage value, or "fluid:" and a fluid */
	public static IIcon findIcon(String texture)
	{
		if(texture.startsWith("top:"))
		{
			int split = texture.lastIndexOf('/');
			return Block.getBlockFromName(texture.substring(4, split)).getIcon(1, Integer.parseInt(texture.substring(split+1)));
		}
		if(texture.startsWith("fluid:"))
			return FluidRegistry.getFluid(texture.substring(6)).getStillIcon();
		return Minecraft.getMinecraft().getTextureMapBlocks().getTextureExtry(texture);
	}

	private static class Model
	{
		private final IIcon[] icons;
		/** Only tools have one */
		private final JsonObject display;
		private final Map<String, float[][]> parts = new HashMap<String, float[][]>();

		Model(JsonObject json, IIconRegister register)
		{
			display = json.getAsJsonObject("display");
			JsonArray textures = json.getAsJsonArray("textures");
			icons = new IIcon[textures.size()];
			for(int i=0; i<icons.length; i++)
				icons[i] = register.registerIcon(textures.get(i).getAsString());
			for(Map.Entry<String, JsonElement> part : json.getAsJsonObject("parts").entrySet())
			{
				JsonArray list = part.getValue().getAsJsonArray();
				float[][] quads = new float[list.size()][24];
				for(int i=0; i<quads.length; i++)
					for(int j=0; j<24; j++)
						quads[i][j] = list.get(i).getAsJsonArray().get(j).getAsFloat();
				parts.put(part.getKey(), quads);
			}
		}

		/**
		 * @param rotX, rotY as in a canonical state: around x and then around y, clockwise
		 * @param uvLock whether the textures stay as they are while the model turns
		 */
		CanonQuad[] place(int rotX, int rotY, boolean uvLock, Map<String, String> visible, String cell)
		{
			List<CanonQuad> quads = new ArrayList<CanonQuad>();
			for(Map.Entry<String, float[][]> entry : parts.entrySet())
			{
				String name = entry.getKey();
				int split = name.indexOf('@');
				String part = split<0?name: name.substring(0, split);
				if(cell!=null && split>=0 && !name.endsWith(cell) || visible!=null && !visible.containsKey(part))
					continue;
				String texture = visible==null?null: visible.get(part);
				float[] bounds = null;
				if(texture!=null && texture.indexOf(';')>=0)
				{
					String[] numbers = texture.split(";");
					texture = numbers[0];
					bounds = new float[numbers.length-1];
					for(int i=0; i<bounds.length; i++)
						bounds[i] = Float.parseFloat(numbers[i+1]);
				}
				IIcon icon = texture==null?null: findIcon(texture);
				for(float[] quad : entry.getValue())
				{
					float[] corners = Arrays.copyOfRange(quad, 4, 24);
					if(bounds!=null && !fit(corners, bounds))
						continue;
					if(cell!=null && split>=0)
					{
						String[] offset = cell.substring(1).split(",");
						for(int i=0; i<20; i++)
							if(i%5<3)
								corners[i] -= Integer.parseInt(offset[i%5]);
					}
					int cullSide = (int)quad[2];
					//Faces that look up or down turn their texture against the turn of the model
					boolean lock = uvLock && rotX==0 && isHorizontal(corners);
					for(int turn=0; turn<(rotX/90&3); turn++)
					{
						for(int i=0; i<20; i+=5)
						{
							float y = corners[i+1];
							corners[i+1] = corners[i+2];
							corners[i+2] = 1-y;
						}
						cullSide = TURNED_X[cullSide+1];
					}
					for(int turn=0; turn<(rotY/90&3); turn++)
					{
						for(int i=0; i<20; i+=5)
						{
							float x = corners[i];
							corners[i] = 1-corners[i+2];
							corners[i+2] = x;
							if(lock)
							{
								boolean up = new CanonQuad(corners, null, part, -1, -1, true).normalY>0;
								float u = corners[i+3];
								corners[i+3] = up?1-corners[i+4]: corners[i+4];
								corners[i+4] = up?u: 1-u;
							}
						}
						cullSide = TURNED_Y[cullSide+1];
					}
					quads.add(new CanonQuad(corners, icon==null?icons[(int)quad[0]]: icon, part, (int)quad[1], cullSide, quad[3]!=0));
				}
			}
			return quads.toArray(new CanonQuad[quads.size()]);
		}

		private static boolean isHorizontal(float[] corners)
		{
			return Math.abs(corners[1]-corners[6])<1e-4 && Math.abs(corners[1]-corners[11])<1e-4 && Math.abs(corners[1]-corners[16])<1e-4;
		}
		/** Where each side, from -1 on, goes with a turn */
		private static final int[] TURNED_X = {-1, 3, 2, 0, 1, 4, 5};
		private static final int[] TURNED_Y = {-1, 0, 1, 5, 4, 2, 3};
	}
}
