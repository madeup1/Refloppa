package net.emahi.modules.misc;

import net.emahi.EmahiClient;
import net.emahi.managers.ScriptManager;
import net.emahi.modules.Module;
import net.emahi.scripting.Action;
import net.emahi.scripting.EmahiScriptContext;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Scripting extends Module
{
    public Scripting()
    {
        super("Scripting", Category.Misc);


    }

    @SubscribeEvent
    public void onFrame(RenderWorldLastEvent event)
    {
        if (!isToggled())
            return;

        EmahiScriptContext ctx = ScriptManager.context;

        if (ctx == null)
            return;

        Action action = ctx.get();

        if (action == null)
        {
            ctx.script.reset();
            ScriptManager.context = null;

            EmahiClient.sendMessage("Finished executing script!");

            return;
        }

        action.execute();

        EmahiClient.debug("Executed " + action.getName());

        if (action.isDone())
        {
            ctx.advance();

            EmahiClient.debug("Advancing.");
        }
    }
}
