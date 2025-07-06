package net.emahi.actions;

import net.emahi.modules.Module;
import net.emahi.settings.impl.KeybindSetting;
import net.emahi.settings.impl.ModeSetting;
import net.emahi.settings.impl.RunnableSetting;
import net.emahi.settings.impl.StringSetting;
import org.lwjgl.input.Keyboard;

public class ActionModule extends Module
{
    public StringSetting actionName = new StringSetting("Name", "New Action");
    public ModeSetting activeType = new ModeSetting("Activation Type", "Chat", "Chat", "Ring", "Keybind");
    public StringSetting chatActivate = new StringSetting("Chat Trigger", "", a -> !activeType.is("Chat"));
    public KeybindSetting keyActive = new KeybindSetting("Key Trigger", Keyboard.KEY_NONE, a -> !activeType.is("Keybind"));
    public RunnableSetting addAction = new RunnableSetting("Add Action", () -> {});
    public ActionModule()
    {
        super("New Action", Category.Actions);

        this.addSettings("General", actionName, activeType, chatActivate, keyActive);
    }

    @Override
    public String getName()
    {
        return actionName.getValue().isEmpty() ? "New Action" : actionName.getValue();

    }
}
