package blusunrize.immersiveengineering.client.canon;

import net.minecraft.util.IIcon;

/** A face of a {@link CanonModel}, placed in a block */
public class CanonQuad
{
	/** The tint of the first layer of a shader */
	public static final int LAYERS = 100;
	/** How much closer each layer is */
	private static final float LAYER_DISTANCE = .0005f;

	/** x, y, z, u, v of each corner */
	public final float[] corners;
	public final IIcon icon;
	public final String part;
	/** -1 for none */
	public final int tint;
	/** The side of the block that hides this when it is covered, or -1 */
	public final int cullSide;
	/** The side of the block that this lies on, or -1 */
	public final int borderSide;
	public final float normalX, normalY, normalZ;
	/** How bright this is by its direction */
	public final float shade;
	/** Whether the brightness depends on the direction */
	public final boolean shaded;

	public CanonQuad(float[] corners, IIcon icon, String part, int tint, int cullSide, boolean shaded)
	{
		this.corners = corners;
		this.icon = icon;
		this.part = part;
		this.tint = tint;
		this.shaded = shaded;
		this.cullSide = cullSide;
		//The diagonals span the face even where two corners are the same
		float ax = corners[10]-corners[0], ay = corners[11]-corners[1], az = corners[12]-corners[2];
		float bx = corners[15]-corners[5], by = corners[16]-corners[6], bz = corners[17]-corners[7];
		float nx = ay*bz-az*by, ny = az*bx-ax*bz, nz = ax*by-ay*bx;
		float length = (float)Math.sqrt(nx*nx+ny*ny+nz*nz);
		if(length>0)
		{
			nx /= length;
			ny /= length;
			nz /= length;
		}
		this.normalX = nx;
		this.normalY = ny;
		this.normalZ = nz;
		this.shade = shaded?Math.min(1, nx*nx*.6f+ny*ny*(3+ny)/4+nz*nz*.8f): 1;
		int border = -1;
		for(int side=0; side<6; side++)
		{
			int axis = side<2?1: side<4?2: 0;
			float direction = axis==0?nx: axis==1?ny: nz;
			boolean onBorder = (side&1)==1?direction>.99f: direction<-.99f;
			for(int i=0; i<4; i++)
				onBorder &= Math.abs(corners[i*5+axis]-(side&1))<1e-3f;
			if(onBorder)
				border = side;
		}
		this.borderSide = border;
	}
	/** @return this as one of several faces on top of each other */
	CanonQuad toLayer(int layer)
	{
		float[] moved = corners.clone();
		for(int i=0; i<20; i+=5)
		{
			moved[i] += normalX*layer*LAYER_DISTANCE;
			moved[i+1] += normalY*layer*LAYER_DISTANCE;
			moved[i+2] += normalZ*layer*LAYER_DISTANCE;
		}
		return new CanonQuad(moved, icon, part, LAYERS+layer, -1, shaded);
	}
}
