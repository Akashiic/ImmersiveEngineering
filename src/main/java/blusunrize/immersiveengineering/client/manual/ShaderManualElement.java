package blusunrize.immersiveengineering.client.manual;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.crafting.IngredientStack;
import blusunrize.immersiveengineering.api.shader.IShaderEquipableItem;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry.ShaderRegistryEntry;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.network.MessageShaderManual;
import blusunrize.immersiveengineering.common.util.network.MessageShaderManual.MessageType;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualUtils;
import blusunrize.lib.manual.SpecialManualElements;
import blusunrize.lib.manual.gui.GuiButtonManual;
import blusunrize.lib.manual.gui.GuiButtonManualNavigation;
import blusunrize.lib.manual.gui.ManualButton;
import blusunrize.lib.manual.gui.ManualScreen;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** What there is to know about a shader. Those who have it can make another one here */
public class ShaderManualElement extends SpecialManualElements
{
	private static final String INFO = "desc.immersiveengineering.info.shader.";

	private final ShaderRegistryEntry shader;
	private final List<ItemStack> examples = new ArrayList<ItemStack>();
	private ItemStack shaderItem;
	private IngredientStack replicationCost;
	private int example;
	private boolean unlocked;
	private String name;
	private String text;

	public ShaderManualElement(ManualInstance manual, ShaderRegistryEntry shader)
	{
		super(manual);
		this.shader = shader;
	}

	@Override
	public int getPixelsTaken()
	{
		return 47;
	}

	@Override
	public void onOpened(ManualScreen gui, int x, int y, List<ManualButton> buttons)
	{
		EntityClientPlayerMP player = ManualUtils.mc().thePlayer;
		unlocked = ShaderRegistry.receivedShaders.get(player.getUniqueID()).contains(shader.getName());
		shaderItem = ShaderRegistry.makeShaderStack(shader.getName());
		replicationCost = shader.replicationCost.get();
		examples.clear();
		example = 0;
		name = EnumChatFormatting.BOLD+shaderItem.getDisplayName();
		StringBuilder info = new StringBuilder(bold(INFO+"level")).append(I18n.format(INFO+"rarity."+shader.rarity.name().toLowerCase(Locale.US)));
		if(unlocked)
		{
			for(ItemStack stack : ShaderRegistry.itemExamples)
			{
				ItemStack shaded = stack.copy();
				((IShaderEquipableItem)shaded.getItem()).setShader(shaded, shader.getName());
				examples.add(shaded);
			}
			if(examples.size()>1)
			{
				buttons.add(new GuiButtonManualNavigation(gui, x+50, y, 10, 16, 0, () -> example = (example+examples.size()-1)%examples.size()));
				buttons.add(new GuiButtonManualNavigation(gui, x+100, y, 10, 16, 1, () -> example = (example+1)%examples.size()));
			}
			addInfo(info, "set", shader.infoSet, " ");
			addInfo(info, "reference", shader.infoReference, "\n");
			addInfo(info, "details", shader.infoDetails, "\n");
			String cost = (canReplicate(player)?"": EnumChatFormatting.RED.toString())+replicationCost.getInputSize();
			buttons.add(new GuiButtonManual(gui, x+50, y+120, 70, 12, EnumChatFormatting.BOLD+I18n.format("ie.manual.entry.shaderList.order")+" "+cost+"x   ", () -> {
				if(canReplicate(player))
					ImmersiveEngineering.packetHandler.sendToServer(new MessageShaderManual(MessageType.SPAWN, shader.getName()));
				gui.fullInit();
			}).setTextColour(manual.getTextColour(), manual.getHighlightColour()));
		}
		else
		{
			info.append("\n\n").append(I18n.format("ie.manual.entry.shaderList.noInfo"));
			if(player.capabilities.isCreativeMode)
				buttons.add(new GuiButtonManual(gui, x+10, y+120, 100, 16, I18n.format("ie.manual.entry.shaderList.unlock"), () -> {
					ImmersiveEngineering.packetHandler.sendToServer(new MessageShaderManual(MessageType.UNLOCK, shader.getName()));
					ShaderRegistry.receivedShaders.put(player.getUniqueID(), shader.getName());
					gui.fullInit();
				}).setTextColour(manual.getTextColour(), manual.getHighlightColour()));
		}
		text = info.toString();
	}
	private boolean canReplicate(EntityClientPlayerMP player)
	{
		return player.capabilities.isCreativeMode||Utils.hasPlayerIngredient(player, replicationCost);
	}
	private static String bold(String key)
	{
		return EnumChatFormatting.BOLD+I18n.format(key)+EnumChatFormatting.RESET;
	}
	private static void addInfo(StringBuilder text, String kind, String value, String separator)
	{
		if(value!=null&&!value.isEmpty())
			text.append("\n").append(bold(INFO+kind)).append(separator).append(ManualUtils.attemptStringTranslation(INFO+kind+".%s", value));
	}

	@Override
	public void render(ManualScreen gui, int x, int y, int mouseX, int mouseY)
	{
		GL11.glPushMatrix();
		GL11.glTranslatef(x, y, 0);
		GL11.glScalef(2, 2, 2);
		ManualUtils.renderItemStack(shaderItem, examples.isEmpty()?22: 5, -4, false);
		if(!examples.isEmpty())
			ManualUtils.renderItemStack(examples.get(example), 31, -4, false);
		GL11.glScalef(.5f, .5f, .5f);
		if(unlocked)
		{
			List<ItemStack> costs = replicationCost.getSizedStackList();
			if(!costs.isEmpty())
				ManualUtils.renderItemStack(costs.get(ManualUtils.mc().thePlayer.ticksExisted/20%costs.size()), 102, 118, false);
		}
		drawWrapped(name, 60-manual.fontRenderer.getStringWidth(name)/2, 24);
		drawWrapped(text, 0, 38);
		GL11.glPopMatrix();
	}
	@SuppressWarnings("unchecked")
	private void drawWrapped(String text, int x, int y)
	{
		ManualUtils.drawLines(manual.fontRenderer, manual.fontRenderer.listFormattedStringToWidth(text, 120), x, y, manual.getTextColour());
	}
}
