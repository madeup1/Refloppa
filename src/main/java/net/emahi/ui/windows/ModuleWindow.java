package net.emahi.ui.windows;

import net.minecraft.util.ChatAllowedCharacters;
import net.emahi.EmahiClient;
import net.emahi.modules.ClientSettings;
import net.emahi.modules.Module;
import net.emahi.settings.Setting;
import net.emahi.settings.impl.*;
import net.emahi.themes.ITheme;
import net.emahi.ui.EmahiGui;
import net.emahi.ui.components.*;
import net.emahi.utils.MouseUtils;
import net.emahi.utils.animation.AnimationUtils;
import net.emahi.utils.font.Fonts;
import net.emahi.utils.render.RenderUtils;
import net.emahi.utils.render.StencilUtils;
import org.lwjgl.input.Keyboard;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static net.minecraft.client.gui.GuiScreen.getClipboardString;

public class ModuleWindow extends Window {
    public static AnimationUtils scrollAnimation = new AnimationUtils(0.0);
    public static double scrollY;
    public static double scrollYsettings;
    public List<Module> modulesInCategory;
    public static String lastSettingCategory = "";
    public static Module selectedModule;
    public static StringSetting selectedString = null;
    public static NumberSetting selectedNumber = null;
    public static KeybindSetting selectedKeybind = null;
    public static Module changeBind = null;
    public static AnimationUtils settingsAnimation = new AnimationUtils(0.0);

    public ModuleWindow(Module.Category moduleCategory) {
        super(moduleCategory.name);
        this.modulesInCategory = EmahiClient.moduleManager.getModules(moduleCategory).stream().sorted(Comparator.comparingDouble(c -> Fonts.getPrimary().getStringWidth(c.getName()))).collect(Collectors.toList());
        Collections.reverse(this.modulesInCategory);
    }

    @Override
    public void initGui() {
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        MouseUtils.Scroll scroll;
        int offset = 30;

        ITheme theme = EmahiClient.themes.getActiveTheme();

        if (!EmahiGui.settingsOpened) {
            for (Module module : this.modulesInCategory) {
                if(!EmahiGui.searchValue.isEmpty() && !module.getName().toLowerCase().contains(EmahiGui.searchValue.toLowerCase())) {
                    continue;
                }

                if (module.getFlagType() == Module.FlagType.DETECTED)
                {
                    if (ClientSettings.hideBlatant.isEnabled())
                        continue;
                }

                RenderUtils.drawBorderedRoundedRect((float)(EmahiGui.getX() + 95.0), (float)(EmahiGui.getY() + (double)offset + this.scrollAnimation.getValue()), EmahiGui.getWidth() - 100.0f, 20.0f, 3.0f, 2.0f, module.isToggled() ? theme.getSecondaryColor().getRGB() : theme.getPrimaryColor().getRGB(), theme.getSecondaryColor().getRGB());

                int shift = 105;

                if (module.getFlagType() == Module.FlagType.DETECTED)
                {
                    shift += 10;

                    Fonts.newIcons.drawString("A", EmahiGui.getX() + 100, EmahiGui.getY() + (double) offset + this.scrollAnimation.getValue() + 6.0, Color.YELLOW.getRGB());
                }

                Fonts.getPrimary().drawString(module.getName(), EmahiGui.getX() + shift, EmahiGui.getY() + (double)offset + this.scrollAnimation.getValue() + 7.0, Color.WHITE.getRGB());
                if (!module.getSettings().isEmpty()) {
                    Fonts.icon.drawString("C", EmahiGui.getX() + (double) EmahiGui.getWidth() - 21.0, EmahiGui.getY() + (double)offset + this.scrollAnimation.getValue() + 8.0, Color.WHITE.getRGB());
                }

                if (changeBind == module)
                {
                    String keyname = "[...]";
                    int length = (int) Fonts.getPrimary().getStringWidth(keyname);
                    Fonts.getPrimary().drawString(keyname, EmahiGui.getX() + (double) EmahiGui.getWidth() - 30 - length, EmahiGui.getY() + (double)offset + this.scrollAnimation.getValue() + 7.0, Color.WHITE.getRGB());
                }
                else if (module.getKeycode() != 0)
                {
                    String keyname = "[" + ((module.getKeycode() >= 256) ? "  " : Keyboard.getKeyName(module.getKeycode()).replaceAll("NONE", "  ")) + "]";
                    int length = (int) Fonts.getPrimary().getStringWidth(keyname);
                    Fonts.getPrimary().drawString(keyname, EmahiGui.getX() + (double) EmahiGui.getWidth() - 30 - length, EmahiGui.getY() + (double)offset + this.scrollAnimation.getValue() + 7.0, Color.WHITE.getRGB());
                }
                else
                {
                    String keyname = "[NONE]";
                    int length = (int) Fonts.getPrimary().getStringWidth(keyname);
                    Fonts.getPrimary().drawString(keyname, EmahiGui.getX() + (double) EmahiGui.getWidth() - 30 - length, EmahiGui.getY() + (double)offset + this.scrollAnimation.getValue() + 7.0, Color.WHITE.getRGB());
                }
                offset += 25;
            }
        } else if (selectedModule != null) {
            Fonts.getPrimary().drawString(selectedModule.getName(), EmahiGui.getX() + 95.0, 30.0, Color.WHITE.getRGB());

            for (Comp comp : updateComps(selectedModule.getSettings())) {
                comp.drawScreen(mouseX, mouseY, partialTicks);
            }
        }
        scroll = MouseUtils.scroll();
        if (scroll != null && !EmahiGui.settingsOpened) {
            switch (scroll) {
                case DOWN: {
                    if (!(scrollY > (double)(-(this.modulesInCategory.size() - 8) * 25))) break;
                    scrollY -= 25.0;
                    break;
                }
                case UP: {
                    if (scrollY < -10.0) {
                        scrollY += 25.0;
                        break;
                    }
                    if (this.modulesInCategory.size() <= 8) break;
                    scrollY = 0.0;
                }
            }
        }
        else if (scroll != null && EmahiGui.settingsOpened)
        {
            switch (scroll)
            {
                case DOWN: {
                    if ((scrollYsettings > (EmahiGui.getHeight()) - settingsHeight))
                        scrollYsettings -= 10;
                    break;
                }
                case UP: {
                    scrollYsettings += 10;
                    if (scrollYsettings >= 0)
                    {
                        scrollYsettings = 0;
                    }
                    if (settingsHeight < (EmahiGui.getHeight() - 25))
                        scrollYsettings = 0.0;
                }
            }
        }
        this.scrollAnimation.setAnimation(scrollY, 16.0);
        settingsAnimation.setAnimation(scrollYsettings, 16);
        StencilUtils.disableStencilBuffer();
    }

    public static List<Comp> updateComps(List<Setting> settings) {
        List<Comp> comps = new ArrayList<>();
        int settingOffset = 30 + (int) settingsAnimation.getValue();
        boolean lastBool = false;

        if (selectedModule != null)
        {
            if (selectedModule.getDescription() == null)
            {
                CompTextBlock block = new CompTextBlock(95, settingOffset, new TextBlockSetting(selectedModule.name));
                comps.add(block);

                settingOffset += block.getHeight();
            }
            else
            {
                String[] desc = new String[selectedModule.getDescription().length + 1];

                desc[0] = selectedModule.name;

                for (int i = 1; i < desc.length; i++)
                    desc[i] = selectedModule.getDescription()[i - 1];

                CompTextBlock block = new CompTextBlock(95, settingOffset, new TextBlockSetting(desc));
                comps.add(block);

                settingOffset += block.getHeight();
            }
        }

        for (Setting s : settings) {
            if (s.isHidden()) continue;

            if (!(s instanceof BooleanSetting) && lastBool) {
                lastBool = false;
                settingOffset += 15;
            }

            if(!lastSettingCategory.equals(s.category)) {
                lastSettingCategory = s.category;
                if(!lastSettingCategory.isEmpty()) {
                    if (s instanceof BooleanSetting && lastBool)
                    {
                        lastBool = false;
                        settingOffset += 15;
                        comps.add(new CompSettingSpacer(95.0, settingOffset, s.category));
                        settingOffset += 15;
                    } else if(lastBool) {
                        lastBool = false;
                        settingOffset += 15;
                        comps.add(new CompSettingSpacer(95.0, settingOffset, s.category));
                    } else {
                        comps.add(new CompSettingSpacer(95.0, settingOffset, s.category));
                        settingOffset += 15;
                    }
                }
            }

            if (s instanceof BooleanSetting && !lastBool) {
                comps.add(new CompBoolSetting(95.0, settingOffset, (BooleanSetting)s));
                lastBool = true;
            }
            else if (s instanceof BooleanSetting && lastBool)
            {
                comps.add(new CompBoolSetting(95.0f + (EmahiGui.getWidth() - 95.0f) / 2.0f, settingOffset, (BooleanSetting)s));
                settingOffset += 15;
                lastBool = false;
            }
            else if (s instanceof ModeSetting)
            {
                comps.add(new CompModeSetting(95, settingOffset, (ModeSetting) s));
                settingOffset += 20;
            }
            else if (s instanceof EnumSetting)
            {
                comps.add(new CompEnumSetting(95, settingOffset, (EnumSetting<?>) s));
                settingOffset += 20;
            }
            else if (s instanceof StringSetting)
            {
                comps.add(new CompStringSetting(95, settingOffset, (StringSetting) s));
                settingOffset += 20;
            }
            else if (s instanceof RunnableSetting)
            {
                comps.add(new CompRunnableSetting(95, settingOffset, (RunnableSetting) s));
                settingOffset += 20;
            }
            else if (s instanceof NumberSetting)
            {
                comps.add(new CompSliderSetting(95, settingOffset, (NumberSetting) s));
                settingOffset += 25;
            }
            else if (s instanceof KeybindSetting)
            {
                comps.add(new CompKeybindSetting(95, settingOffset, (KeybindSetting) s));
                settingOffset += 20;
            }
            else if (s instanceof TextBlockSetting)
            {
                CompTextBlock block = new CompTextBlock(95, settingOffset, (TextBlockSetting) s);
                comps.add(block);

                settingOffset += block.getHeight();
            }
        }

        settingsHeight = settingOffset - (int) (settingsAnimation.getValue());
        return comps;
    }

    public static int settingsHeight;
    public void close()
    {
        selectedModule = null;
        settingsHeight = 0;
        scrollYsettings = 0;
        settingsAnimation.setAnimation(0, 0);
        EmahiGui.settingsOpened = false;
        selectedString = null;
        selectedNumber = null;
        selectedKeybind = null;
        changeBind = null;
        EmahiClient.configManager.saveConfig();
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        int offset = 30;
        if (selectedModule == null) {
            for (Module module : this.modulesInCategory) {
                if(!EmahiGui.searchValue.isEmpty() && !module.getName().toLowerCase().contains(EmahiGui.searchValue.toLowerCase())) {
                    continue;
                }

                if (this.isHovered(mouseX, mouseY, EmahiGui.getX() + 95.0, EmahiGui.getY() + (double) offset + this.scrollAnimation.getValue(), EmahiGui.getWidth() - 100.0f, 20.0)) {
                    switch (mouseButton) {
                        case 0: {
                            if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT))
                            {
                                changeBind = module;
                                return;
                            }
                            else
                            {
                                module.toggle();
                            }
                            break;
                        }
                        case 1: {
                            if (module.getSettings().isEmpty()) {
                                return;
                            }
                            else {
                                close();
                                selectedModule = module;
                                EmahiGui.settingsOpened = true;
                            }
                            break;
                        }
                        case 2: {
                            changeBind = module;
                            break;
                        }
                    }
                }
                offset += 25;
            }
        }
        else
        {
            for (Comp comp : updateComps(selectedModule.getSettings()))
            {
                if (CompStringSetting.in)
                {
                    CompStringSetting.in = false;
                    break;
                }
                comp.mouseClicked(mouseX, mouseY, mouseButton);
            }
        }

        changeBind = null;
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int mouseButton) {
        EmahiClient.configManager.saveConfig();
        if (selectedModule == null) return;

        for (Comp comp : updateComps(selectedModule.getSettings()))
        {
            comp.mouseReleased(mouseX, mouseY, mouseButton);
        }

        if (selectedNumber != null)
        {
            selectedNumber = null;
        }
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) {
        if (keyCode == EmahiClient.clickGui.getKeycode())
        {
            if (changeBind != null)
            {
                changeBind.setKeycode(0);
                changeBind = null;
            }
        }
        else if (keyCode == Keyboard.KEY_LSHIFT)
        {
            if (changeBind != null) return;
        }

        if (changeBind != null && keyCode != 1)
        {
            changeBind.setKeycode(keyCode);
            changeBind = null;
        }
        if (selectedModule == null) return;

        if (selectedKeybind != null)
        {
            if (keyCode == 1)
                return;
            selectedKeybind.setKeyCode(keyCode);
            selectedKeybind = null;
            return;
        }

        if (selectedString != null) {
            if (keyCode == 28) {
                selectedString = null;
            }
            else if (keyCode == 47 && (Keyboard.isKeyDown(157) || Keyboard.isKeyDown(29))) {
                selectedString.setValue(this.selectedString.getValue() + getClipboardString());
            }
            else if (keyCode != 14) {
                selectedString.setValue(ChatAllowedCharacters.filterAllowedCharacters(this.selectedString.getValue() + typedChar));
            }
            else {
                selectedString.setValue(this.selectedString.getValue().substring(0, Math.max(0, this.selectedString.getValue().length() - 1)));
            }
        }

        EmahiClient.configManager.saveConfig();
    }

    static {
        selectedModule = null;
    }
}
