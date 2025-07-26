package net.emahi.modules;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import net.emahi.EmahiClient;
import net.emahi.managers.ConfigManager;
import net.emahi.settings.Setting;
import net.emahi.utils.MilliTimer;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

public class Module {
    @Expose
    @SerializedName("name")
    public String name;

    @Expose
    @SerializedName("toggled")
    private boolean toggled;

    @Expose
    @SerializedName("keyCode")
    private int keycode;

    private final Category category;

    public boolean extended;
    @Expose
    @SerializedName("settings")
    public ConfigManager.ConfigSetting[] cfgSettings;

    private String[] description = null;

    private boolean devOnly;
    public final MilliTimer toggledTime;
    public final List<Setting> settings;
    public FlagType flagType;

    public Module(final String name, final int keycode, final Category category) {
        this.toggledTime = new MilliTimer();
        this.settings = new ArrayList<Setting>();
        this.name = name;
        this.keycode = keycode;
        this.category = category;
        this.flagType = FlagType.SAFE;
    }

    public Module(final String name, final Category category) {
        this(name, 0, category);
    }

    public boolean isToggled() {
        return this.toggled;
    }

    public String getName() {
        return this.name;
    }

    public Category getCategory() {
        return this.category;
    }

    public void toggle() {
        this.setToggled(!this.toggled);
    }

    public String getSuffix()
    {
        return "";
    }

    public void onEnable() {

    }

    public void assign()
    {

    }

    public void setFlagType(FlagType type)
    {
        this.flagType = type;
    }

    public FlagType getFlagType()
    {
        return this.flagType;
    }

    public void onSave() {

    }

    public String suffix()
    {
        return "";
    }

    public void addSetting(final Setting setting) {
        this.getSettings().add(setting);
    }

    public void addSetting(String category, final Setting setting)
    {
        setting.category = category;
        this.addSetting(setting);
    }

    public void addSettings(final Setting... settings) {
        for (final Setting setting : settings) {
            this.addSetting(setting);
        }
    }

    public void addSettings(String category, final Setting... settings) {
        for (final Setting setting : settings) {
            setting.category = category;
            this.addSetting(setting);
        }
    }

    public void setDescription(String... description)
    {
        this.description = description;
    }

    public String[] getDescription()
    {
        return this.description;
    }

    public boolean hasDescription()
    {
        return this.description != null;
    }

    public boolean isPressed() {
        return this.keycode != 0 && Keyboard.isKeyDown(this.keycode);
    }

    public int getKeycode() {
        return this.keycode;
    }

    public void setKeycode(final int keycode) {
        this.keycode = keycode;
    }

    public List<Setting> getSettings() {
        return this.settings;
    }

    public void setToggled(final boolean toggled) {
        if (this.toggled != toggled) {
            this.toggled = toggled;
            this.toggledTime.reset();
            if (toggled) {
                this.onEnable();
            }
            else {
                this.onDisable();
            }
        }
    }

    public boolean nullCheck()
    {
        return EmahiClient.mc.thePlayer == null || EmahiClient.mc.theWorld == null;
    }

    public void onDisable() {

    }

    public void setDevOnly(final boolean devOnly) {
        this.devOnly = devOnly;
    }

    public boolean isDevOnly() {
        return this.devOnly;
    }

    public enum Category
    {
        Dungeons("Dungeons"),
        Floor7("Floor 7"),
        Farming("Farming"),
        Mining("Mining"),
        Combat("Combat"),
        General("General"),
        Misc("Misc"),
        Render("Render"),
        Kuudra("Kuwudra");

        public String name;

        private Category(final String name) {
            this.name = name;
        }
    }

    public enum FlagType
    {
        SAFE,
        DETECTED
    }
}
