package net.refloppa.modules.render;

import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.refloppa.ReFloppaClient;
import net.refloppa.modules.Module;
import net.refloppa.themes.ITheme;
import net.refloppa.utils.BlurUtils;
import net.refloppa.utils.font.Fonts;
import net.refloppa.utils.render.RenderUtils;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.List;

public class ModuleList extends Module
{
    public ModuleList()
    {
        super("Module List", Category.Render);

        this.setDescription("Shows activated modules.");
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post event)
    {
        if (event.type == RenderGameOverlayEvent.ElementType.CROSSHAIRS && this.isToggled())
        {
            ITheme theme = ReFloppaClient.themes.getActiveTheme();

            List<Module> modules = ReFloppaClient.moduleManager.getModules();
            float y = 2.0f;
            for (int i = modules.size()-1; i >= 0; i--)
            {
                final ScaledResolution resolution = new ScaledResolution(ReFloppaClient.mc);
                Module module = modules.get(i);

                GL11.glPushMatrix();
                String moduleName = module.getName() + " | " + module.getSuffix();
                if (module.getSuffix().isEmpty())
                {
                    moduleName = module.getName();
                }

                final float width = (float)(Fonts.getPrimary().getStringWidth(moduleName) + 5.0);
                final float translatedWidth = width * Math.max(Math.min(module.isToggled() ? ((250.0f - module.toggledTime.getTimePassed()) / 250.0f) : (module.toggledTime.getTimePassed() / 250.0f), 1.0f), 0.0f);
                GL11.glTranslated((double)translatedWidth, 0.0, 0.0);
                final float height = (float)(Fonts.getPrimary().getHeight() + 5);

                for (float iz = 0.0f; iz < 3.0f; iz += 0.5f) {
                    RenderUtils.drawRect(resolution.getScaledWidth() - 1 - width - iz, y + iz, (float)resolution.getScaledWidth(), y + (Fonts.getPrimary().getHeight() + 5.0f) * Math.max(Math.min(module.isToggled() ? (module.toggledTime.getTimePassed() / 250.0f) : ((250.0f - module.toggledTime.getTimePassed()) / 250.0f), 1.0f), 0.0f) + iz, new Color(20, 20, 20, 40).getRGB());
                }
                BlurUtils.renderBlurredBackground(10.0f, resolution.getScaledWidth() - translatedWidth, (float)resolution.getScaledHeight(), resolution.getScaledWidth() - 1 - width, y, width, height);
                RenderUtils.drawRect(resolution.getScaledWidth() - 1 - width, y, (float)(resolution.getScaledWidth() - 1), y + height, new Color(19, 19, 19, 70).getRGB());


                Fonts.getPrimary().drawSmoothCenteredString(moduleName, resolution.getScaledWidth() - 1 - width / 2.0f + 0.4f, y + height / 2.0f - Fonts.getPrimary().getHeight() / 2.0f + 0.5f, new Color(20, 20, 20).getRGB());
                Fonts.getPrimary().drawSmoothCenteredString(moduleName, resolution.getScaledWidth() - 1 - width / 2.0f, y + height / 2.0f - Fonts.getPrimary().getHeight() / 2.0f, theme.getSecondaryColor(i).getRGB(), theme.getSecondaryColor(i - 1).getRGB());
                y += (Fonts.getPrimary().getHeight() + 5) * Math.max(Math.min(module.isToggled() ? (module.toggledTime.getTimePassed() / 250.0f) : ((250.0f - module.toggledTime.getTimePassed()) / 250.0f), 1.0f), 0.0f);
                GL11.glPopMatrix();
            }
        }
    }
}
