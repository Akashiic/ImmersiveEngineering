package blusunrize.immersiveengineering.common.util.compat.opencomputers;

import blusunrize.immersiveengineering.common.util.compat.IECompatModule;
import li.cil.oc.api.API;

public class OCHelper extends IECompatModule
{
	@Override
	public void preInit()
	{
	}
	@Override
	public void init()
	{
		API.driver.add(new IEDriver());
	}
	@Override
	public void postInit()
	{
	}
}
