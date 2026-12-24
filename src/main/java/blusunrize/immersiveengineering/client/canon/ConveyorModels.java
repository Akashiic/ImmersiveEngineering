package blusunrize.immersiveengineering.client.canon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntFunction;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import blusunrize.immersiveengineering.common.blocks.ICanonBlock;

/**
 * Builds the models of conveyors, like the canonical ModelConveyor and its renderers. The coordinates are those of a conveyor to the north.<br>
 * A look is <code>conveyor:type[facing=2,slope=0,active=true,left=true,right=true,dyed=false,cover=block/meta,...]</code>, with the walls that it has.
 */
class ConveyorModels
{
	static final String PREFIX = "conveyor:";
	static final String DISPLAY = "{\"gui\":{\"translation\":[0,0,0],\"rotation\":[28.919,-48.3466,1.2574],\"scale\":[0.625,0.625,0.625]},\"ground\":0.25,\"third_person\":0.3125,\"first_person\":0.5}";
	private static final String DOMAIN = "immersiveengineering:";
	private static final String[] TEXTURES = {"casing_top", "casing_side", "casing_walls", "casing_full", "colour", "conveyor", "off", "dropper", "dropper_off", "split", "split_off", "split_wall", "vertical", "vertical_off"};
	/** The types with a belt of their own */
	private static final Map<String, String> BELTS = new HashMap<String, String>();
	static final List<String> ICONS = new ArrayList<String>();
	static
	{
		for(String texture : TEXTURES)
			ICONS.add(DOMAIN+"conveyor/"+texture);
		Collections.addAll(ICONS, DOMAIN+"metal/storage_steel", DOMAIN+"wooden_device/turntable_bottom", DOMAIN+"stripcurtain", DOMAIN+"multiblocks/assembler");
		BELTS.put("dropper", "dropper");
		BELTS.put("splitter", "split");
		BELTS.put("vertical", "vertical");
	}

	private final Map<String, String> properties;
	private final int facing;
	private final List<CanonQuad> quads = new ArrayList<CanonQuad>();
	/** Where the points of a model go before it is turned to a side */
	private Function<double[], double[]> movement = null;
	private int side;
	private String part = "";

	private ConveyorModels(Map<String, String> properties)
	{
		this.properties = properties;
		this.facing = side = Integer.parseInt(properties.getOrDefault("facing", "2"));
	}

	static CanonQuad[][][] build(String look)
	{
		int split = look.indexOf('[');
		Map<String, String> properties = new HashMap<String, String>();
		for(String property : look.substring(split+1, look.length()-1).split(","))
			if(!property.isEmpty())
				properties.put(property.substring(0, property.indexOf('=')), property.substring(property.indexOf('=')+1));
		ConveyorModels model = new ConveyorModels(properties);
		String panel = model.build(look.substring(PREFIX.length(), split), look.indexOf("facing=")<0);
		CanonQuad[][][] parts = {{model.quads.toArray(new CanonQuad[0])}};
		if(panel==null)
			return parts;
		parts = Arrays.copyOf(parts, 2);
		parts[1] = CanonModels.getParts(panel)[0];
		return parts;
	}
	private boolean is(String property)
	{
		return Boolean.parseBoolean(properties.get(property));
	}
	/** @return the look of something else that belongs to it, or null */
	private String build(String type, boolean item)
	{
		boolean active = is("active");
		boolean left = item?!type.equals("splitter"): is("left"), right = item?left: is("right");
		int slope = Integer.parseInt(properties.getOrDefault("slope", "0"));
		boolean vertical = type.equals("vertical");
		String belt = BELTS.get(type);
		if(vertical)
			movement = point -> at(point[0], 1-point[2], point[1]);
		addBelt(1, slope, icon(belt==null?active?"conveyor": "off": active?belt: belt+"_off"), left, right, true, true);
		movement = null;
		switch(type)
		{
			case "extract":
				addExtractor(item?3: Integer.parseInt(properties.get("from")), item?0: Double.parseDouble(properties.get("extension")), active);
				break;
			case "splitter":
				addSplitter();
				break;
			case "vertical":
				if(is("bottom"))
					addBelt(.875, 0, icon(active?"conveyor": "off"), is("bottom_left"), is("bottom_right"), true, false);
				break;
			default:
		}
		if(properties.containsKey("cover"))
		{
			IntFunction<IIcon> cover = getCover(properties.get("cover"));
			if(vertical)
				addVerticalCover(cover);
			else
				addCover(cover, slope, left, right);
		}
		if(!type.equals("redstone"))
			return null;
		boolean panelLeft = "left".equals(properties.get("panel"));
		int direction = panelLeft?facing^1: facing;
		return "dynamic_conveyor_redstone_panel{panel"+(active?",lamp": "")+"}~.5,.5,.5,.5,.5,.5,0,"+(direction==3?180: direction==4?90: direction==5?-90: 0)+",0";
	}

	private static IIcon icon(String texture)
	{
		return texture(DOMAIN+"conveyor/"+texture);
	}
	private static IIcon texture(String name)
	{
		return Minecraft.getMinecraft().getTextureMapBlocks().getTextureExtry(name);
	}
	private static double[] at(double x, double y, double z)
	{
		return new double[]{x, y, z};
	}
	/** @param points its corners. The first one gets the first u and v, and the third one the others. */
	private void add(IIcon icon, double u0, double v0, double u1, double v1, boolean invert, double[][] points)
	{
		double[] u = {u0, u0, u1, u1}, v = {v0, v1, v1, v0};
		float[] corners = new float[20];
		for(int i=0; i<4; i++)
		{
			int from = invert?3-i: i;
			double[] point = movement==null?points[from]: movement.apply(points[from]);
			double x = point[0], z = point[2];
			corners[i*5] = (float)(side==3?1-x: side==4?z: side==5?1-z: x);
			corners[i*5+1] = (float)point[1];
			corners[i*5+2] = (float)(side==3?1-z: side==4?1-x: side==5?x: z);
			corners[i*5+3] = (float)(u[from]/16);
			corners[i*5+4] = (float)(v[from]/16);
		}
		quads.add(new CanonQuad(corners, icon, part, -1, -1, true));
	}
	private void add(boolean stripes, IIcon icon, double u0, double v0, double u1, double v1, boolean invert, double[][] points)
	{
		if(stripes)
			part = "stripes";
		add(icon, u0, v0, u1, v1, invert, points);
		part = "";
	}
	/** @param icons for each side of a box that faces north; null for none */
	private void addBox(double x0, double y0, double z0, double x1, double y1, double z1, IntFunction<IIcon> icons)
	{
		if(icons.apply(0)!=null)
			add(icons.apply(0), x0*16, 16-z0*16, x1*16, 16-z1*16, true, new double[][]{at(x0, y0, z0), at(x0, y0, z1), at(x1, y0, z1), at(x1, y0, z0)});
		if(icons.apply(1)!=null)
			add(icons.apply(1), x0*16, z0*16, x1*16, z1*16, false, new double[][]{at(x0, y1, z0), at(x0, y1, z1), at(x1, y1, z1), at(x1, y1, z0)});
		if(icons.apply(2)!=null)
			add(icons.apply(2), x0*16, 16-y1*16, x1*16, 16-y0*16, false, new double[][]{at(x1, y1, z0), at(x1, y0, z0), at(x0, y0, z0), at(x0, y1, z0)});
		if(icons.apply(3)!=null)
			add(icons.apply(3), x1*16, 16-y1*16, x0*16, 16-y0*16, true, new double[][]{at(x1, y1, z1), at(x1, y0, z1), at(x0, y0, z1), at(x0, y1, z1)});
		if(icons.apply(4)!=null)
			add(icons.apply(4), z1*16, 16-y1*16, z0*16, 16-y0*16, true, new double[][]{at(x0, y1, z1), at(x0, y0, z1), at(x0, y0, z0), at(x0, y1, z0)});
		if(icons.apply(5)!=null)
			add(icons.apply(5), 16-z1*16, 16-y1*16, 16-z0*16, 16-y0*16, false, new double[][]{at(x1, y1, z1), at(x1, y0, z1), at(x1, y0, z0), at(x1, y1, z0)});
	}

	private void addBelt(double length, int slope, IIcon belt, boolean left, boolean right, boolean backCorners, boolean frontCorners)
	{
		IIcon casing1 = icon("casing_side"), casing2 = icon("casing_walls");
		boolean stripes = is("dyed");
		IIcon top = stripes?icon("colour"): casing2;
		// Establish all the vertices we will use
		double zLength = 1-length;
		double[][] bottom = {at(0, 0, zLength), at(0, 0, 1), at(1, 0, 1), at(1, 0, zLength)};
		double[][] bottomBelt = {at(.0625, 0, zLength), at(.0625, 0, 1), at(.9375, 0, 1), at(.9375, 0, zLength)};
		double[][] upper = {at(0, .125, zLength), at(0, .125, 1), at(1, .125, 1), at(1, .125, zLength)};
		double[][] topBelt = {at(.0625, .125, zLength), at(.0625, .125, 1), at(.9375, .125, 1), at(.9375, .125, zLength)};
		double[][] corner = {at(0, .1875, zLength), at(0, .1875, 1), at(1, .1875, 1), at(1, .1875, zLength)};
		double[][] cornerBelt = {at(.0625, .1875, zLength), at(.0625, .1875, 1), at(.9375, .1875, 1), at(.9375, .1875, zLength)};
		double zLengthWall = zLength+.0625;
		double[][] wallOuter = {at(0, .125, zLengthWall), at(0, .125, .9375), at(1, .125, .9375), at(1, .125, zLengthWall)};
		double[][] wallInner = {at(.0625, .125, zLengthWall), at(.0625, .125, .9375), at(.9375, .125, .9375), at(.9375, .125, zLengthWall)};
		double[][] wallOuterTop = {at(0, .1875, zLengthWall), at(0, .1875, .9375), at(1, .1875, .9375), at(1, .1875, zLengthWall)};
		double[][] wallInnerTop = {at(.0625, .1875, zLengthWall), at(.0625, .1875, .9375), at(.9375, .1875, .9375), at(.9375, .1875, zLengthWall)};
		//Handle sloping
		if(slope!=0)
		{
			int[] raised = slope>0?new int[]{0, 3}: new int[]{1, 2};
			for(int i : raised)
				for(double[][] array : new double[][][]{bottom, bottomBelt, upper, topBelt, corner, cornerBelt})
					array[i] = at(array[i][0], array[i][1]+length, array[i][2]);
			for(double[][] array : new double[][][]{wallOuter, wallInner, wallOuterTop, wallInnerTop})
				for(int i=0; i<array.length; i++)
				{
					double f = (i==0 || i==3)?(slope>0?length-.0625: .0625): (slope>0?.0625: length-.0625);
					array[i] = at(array[i][0], array[i][1]+f, array[i][2]);
				}
		}
		// basic shape
		add(belt, 1, 0, 15, length*16, true, bottomBelt);
		add(casing2, 0, 0, 16, length*16, true, bottom);
		add(belt, 0, length*16, 16, 0, false, upper);
		add(casing1, 0, 0, 2, length*16, false, new double[][]{bottom[0], bottom[1], upper[1], upper[0]});
		add(casing1, 0, 0, 2, length*16, false, new double[][]{bottom[2], bottom[3], upper[3], upper[2]});
		double frontUMax = (1-length)*16;
		add(belt, 1, frontUMax+2, 15, frontUMax, false, new double[][]{bottomBelt[0], topBelt[0], topBelt[3], bottomBelt[3]});
		add(casing2, 0, 2, 16, 0, false, new double[][]{bottom[0], upper[0], upper[3], bottom[3]});
		add(belt, 1, 0, 15, 2, true, new double[][]{bottomBelt[1], topBelt[1], topBelt[2], bottomBelt[2]});
		add(casing2, 0, 0, 16, 2, true, new double[][]{bottom[1], upper[1], upper[2], bottom[2]});
		// back corners
		if(backCorners)
		{
			// top
			add(stripes, top, 0, 1, 1, 0, false, new double[][]{wallOuterTop[1], corner[1], cornerBelt[1], wallInnerTop[1]});
			add(stripes, top, 15, 1, 16, 0, true, new double[][]{wallOuterTop[2], corner[2], cornerBelt[2], wallInnerTop[2]});
			// front & back
			add(casing2, 0, 2, 1, 3, true, new double[][]{upper[1], corner[1], cornerBelt[1], topBelt[1]});
			add(casing2, 15, 2, 16, 3, false, new double[][]{upper[2], corner[2], cornerBelt[2], topBelt[2]});
			add(casing2, 0, 2, 1, 3, false, new double[][]{wallOuter[1], wallOuterTop[1], wallInnerTop[1], wallInner[1]});
			add(casing2, 15, 2, 16, 3, true, new double[][]{wallOuter[2], wallOuterTop[2], wallInnerTop[2], wallInner[2]});
			// sides
			add(casing1, 0, 2, 1, 3, false, new double[][]{wallOuter[1], upper[1], corner[1], wallOuterTop[1]});
			add(casing1, 15, 2, 16, 3, true, new double[][]{wallInner[1], topBelt[1], cornerBelt[1], wallInnerTop[1]});
			add(casing1, 15, 2, 16, 3, false, new double[][]{upper[2], wallOuter[2], wallOuterTop[2], corner[2]});
			add(casing1, 0, 2, 1, 3, true, new double[][]{topBelt[2], wallInner[2], wallInnerTop[2], cornerBelt[2]});
		}
		// front corners
		if(frontCorners)
		{
			// top
			add(stripes, top, 0, 16, 1, 15, false, new double[][]{wallOuterTop[3], corner[3], cornerBelt[3], wallInnerTop[3]});
			add(stripes, top, 15, 16, 16, 15, true, new double[][]{wallOuterTop[0], corner[0], cornerBelt[0], wallInnerTop[0]});
			// front & back
			add(casing2, 0, 2, 1, 3, true, new double[][]{upper[3], corner[3], cornerBelt[3], topBelt[3]});
			add(casing2, 15, 2, 16, 3, false, new double[][]{upper[0], corner[0], cornerBelt[0], topBelt[0]});
			add(casing2, 0, 2, 1, 3, false, new double[][]{wallOuter[3], wallOuterTop[3], wallInnerTop[3], wallInner[3]});
			add(casing2, 15, 2, 16, 3, true, new double[][]{wallOuter[0], wallOuterTop[0], wallInnerTop[0], wallInner[0]});
			// sides
			add(casing1, 0, 2, 1, 3, false, new double[][]{wallOuter[3], upper[3], corner[3], wallOuterTop[3]});
			add(casing1, 15, 2, 16, 3, true, new double[][]{wallInner[3], topBelt[3], cornerBelt[3], wallInnerTop[3]});
			add(casing1, 15, 2, 16, 3, false, new double[][]{upper[0], wallOuter[0], wallOuterTop[0], corner[0]});
			add(casing1, 0, 2, 1, 3, true, new double[][]{topBelt[0], wallInner[0], wallInnerTop[0], cornerBelt[0]});
		}
		// left wall
		if(left)
		{
			add(stripes, top, 0, 15, 1, 1, false, new double[][]{wallOuterTop[0], wallOuterTop[1], wallInnerTop[1], wallInnerTop[0]});
			add(casing1, 2, 15, 3, 1, false, new double[][]{wallOuter[0], wallOuter[1], wallOuterTop[1], wallOuterTop[0]});
			add(casing1, 2, 15, 3, 1, true, new double[][]{wallInner[0], wallInner[1], wallInnerTop[1], wallInnerTop[0]});
		}
		// right wall
		if(right)
		{
			add(stripes, top, 15, 15, 16, 1, false, new double[][]{wallOuterTop[2], wallOuterTop[3], wallInnerTop[3], wallInnerTop[2]});
			add(casing1, 2, 15, 3, 1, false, new double[][]{wallInner[3], wallInner[2], wallInnerTop[2], wallInnerTop[3]});
			add(casing1, 2, 15, 3, 1, true, new double[][]{wallOuter[3], wallOuter[2], wallOuterTop[2], wallOuterTop[3]});
		}
	}

	private void addExtractor(int from, double extension, boolean active)
	{
		IIcon steel = texture(DOMAIN+"metal/storage_steel"), casing = texture(DOMAIN+"wooden_device/turntable_bottom");
		IIcon curtain = texture(DOMAIN+"stripcurtain"), assembler = texture(DOMAIN+"multiblocks/assembler");
		side = from;
		IntFunction<IIcon> casingIcons = s -> s>>1==1?steel: casing;
		movement = point -> at(point[0], point[1]-.25, point[2]-.625-extension);
		addBox(.0625, .375, .625, .1875, 1, 1, casingIcons);
		addBox(.8125, .375, .625, .9375, 1, 1, casingIcons);
		addBox(.1875, .875, .625, .8125, 1, 1, casingIcons);
		if(extension>0)
		{
			addBox(.0625, .25, .625, .9375, .375, .625+extension, s -> s<2?null: s<4?steel: casing);
			movement = null;
			IIcon belt = icon(active?"conveyor": "off");
			add(belt, 15, extension*16, 1, 0, true, new double[][]{at(.0625, 0, -extension), at(.0625, 0, 0), at(.9375, 0, 0), at(.9375, 0, -extension)});
			add(belt, 15, (1-extension)*16, 1, 16, false, new double[][]{at(.0625, .125, -extension), at(.0625, .125, 0), at(.9375, .125, 0), at(.9375, .125, -extension)});
		}
		movement = point -> at(point[0], point[1], point[2]-extension);
		for(int i=0; i<2; i++)
		{
			double z = i==0?.03125: .0625;
			add(assembler, i==0?15.25: 12.75, 13.25, i==0?12.75: 15.25, 15.25, i==1, new double[][]{at(.8125, .625, z), at(.8125, .125, z), at(.1875, .125, z), at(.1875, .625, z)});
		}
		for(int i=0; i<5; i++)
			addBox(.203125+i*.125, .1875, .09375, .296875+i*.125, .625, .125, s -> curtain);
		movement = null;
		side = facing;
	}

	private void addSplitter()
	{
		IIcon wall = icon("split_wall"), casing = icon("casing_side");
		//Other bottom and front
		CanonQuad last;
		add(icon("casing_full"), 1, 0, 15, 16, true, new double[][]{at(.0625, 0, 0), at(.0625, 0, 1), at(.9375, 0, 1), at(.9375, 0, 0)});
		last = quads.remove(quads.size()-1);
		quads.set(0, last);
		add(casing, 1, 16, 15, 13, false, new double[][]{at(.0625, 0, 0), at(.0625, .1875, 0), at(.9375, .1875, 0), at(.9375, 0, 0)});
		last = quads.remove(quads.size()-1);
		quads.set(5, last);
		add(wall, 1, 16, 15, 0, false, new double[][]{at(.0625, .1875, 0), at(.0625, .1875, 1), at(.9375, .1875, 1), at(.9375, .1875, 0)});
		for(int i=0; i<8; i++)
		{
			double z = (i+1)*.0625;
			add(wall, 1, 15-i, 15, 16-i, true, new double[][]{at(.0625, .125, z), at(.0625, .1875, z), at(.9375, .1875, z), at(.9375, .125, z)});
			if(i<7)
				for(int right=0; right<2; right++)
				{
					double x = right==0?.5+z: .5-z;
					add(wall, 7-i, 16, 8-i, 8, right==0, new double[][]{at(x, .125, 0), at(x, .125, .5), at(x, .1875, .5), at(x, .1875, 0)});
				}
		}
	}

	private void addCover(IntFunction<IIcon> icons, int slope, boolean left, boolean right)
	{
		IntFunction<IIcon> sides = s -> s<2?null: icons.apply(s);
		Function<double[], double[]> sloped = slope==0?null: point -> at(point[0], point[1]+(point[2]==(slope>0?0: 1)?1: 0), point[2]);
		movement = sloped;
		addBox(0, .75, 0, 1, 1, 1, icons);
		for(int i=0; i<2; i++)
		{
			double x = i*.9375;
			if(i==0?left: right)
			{
				movement = sloped;
				addBox(x, .1875, 0, x+.0625, .75, 1, sides);
			}
			else
			{
				movement = null;
				addBox(x, .1875, 0, x+.0625, .75, .0625, sides);
				addBox(x, .1875, .9375, x+.0625, .75, 1, sides);
			}
		}
		movement = null;
		part = "";
	}
	private void addVerticalCover(IntFunction<IIcon> icons)
	{
		if(!is("bottom"))
		{
			addBox(0, 0, .75, 1, 1, 1, icons);
			addBox(0, 0, .1875, .0625, 1, .75, icons);
			addBox(.9375, 0, .1875, 1, 1, .75, icons);
			return;
		}
		addBox(.0625, .9375, .75, .9375, 1, .9375, icons);
		if(!is("inward"))
			addBox(0, .1875, .9375, 1, 1, 1, icons);
		else
		{
			addBox(0, .75, .9375, 1, 1, 1, icons);
			addBox(0, .1875, .9375, .0625, .75, 1, icons);
			addBox(.9375, .1875, .9375, 1, .75, 1, icons);
		}
		addBox(0, is("bottom_left")?.1875: .75, .1875, .0625, 1, .9375, icons);
		addBox(.9375, is("bottom_right")?.1875: .75, .1875, 1, 1, .9375, icons);
	}
	/** @return the textures of the sides of a block */
	private IntFunction<IIcon> getCover(String name)
	{
		int split = name.indexOf('/');
		Block block = Block.getBlockFromName(name.substring(0, split));
		int meta = Integer.parseInt(name.substring(split+1));
		IIcon[] icons = new IIcon[6];
		if(block instanceof ICanonBlock)
		{
			IIcon any = null;
			for(int pass=0; pass<2; pass++)
				for(CanonQuad[][] parts : CanonModels.getParts(((ICanonBlock)block).getItemLook(new ItemStack(block, 1, meta), meta)))
					for(CanonQuad quad : parts[0])
					{
						if(any==null)
							any = quad.icon;
						if((quad.cullSide<0)==(pass==1))
							icons[quad.normalY<-.7?0: quad.normalY>.7?1: quad.normalZ<-.7?2: quad.normalZ>.7?3: quad.normalX<0?4: 5] = quad.icon;
					}
			for(int i=0; i<6; i++)
				if(icons[i]==null)
					icons[i] = any;
		}
		else
			for(int i=0; i<6; i++)
				icons[i] = block.getIcon(i, meta);
		boolean glass = block.getRenderBlockPass()==1 && !(block instanceof ICanonBlock);
		//The part stays the same for all that is added after this
		if(glass)
			part = "glass";
		//The sides of a model that is turned are those of the block
		return s -> icons[s];
	}
}
