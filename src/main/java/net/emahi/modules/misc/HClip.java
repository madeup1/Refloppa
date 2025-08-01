package net.emahi.modules.misc;

import net.emahi.EmahiClient;
import net.emahi.modules.Module;
import net.emahi.settings.impl.BooleanSetting;
import net.emahi.settings.impl.KeybindSetting;
import net.emahi.utils.ChatUtils;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

import java.util.Random;

public class HClip extends Module
{
    public static String[] diddyQuotes = {
            "Diddy’s hustle turns dreams into reality.",
            "Born to lead, built to last — Diddy.",
            "From beats to business — that’s Diddy.",
            "Diddy’s grind never sleeps.",
            "Success is Diddy’s middle name.",
            "Power moves, Diddy style.",
            "Diddy makes history daily.",
            "The king of reinvention: Diddy.",
            "Vision sharp, hustle harder — Diddy.",
            "Diddy’s legacy is unstoppable.",
            "More than music — Diddy’s empire.",
            "Diddy’s drive fuels legends.",
            "Hustle like Diddy, win like Diddy.",
            "Diddy’s vibe changes the game.",
            "Lead, create, elevate — Diddy’s mantra.",
            "Diddy’s ambition knows no bounds.",
            "Born to shine, built to inspire — Diddy.",
            "Hustle hard, Diddy harder.",
            "Diddy’s passion is his power.",
            "Making moves, breaking molds — Diddy.",
            "Diddy’s grind writes success stories.",
            "No limits, only Diddy.",
            "Diddy’s energy fuels greatness.",
            "From the streets to the stars — Diddy.",
            "Diddy’s vision moves mountains.",
            "Work hard, dream big — Diddy style.",
            "Diddy redefines the hustle.",
            "Success is Diddy’s daily routine.",
            "Diddy’s legacy inspires millions.",
            "Keep pushing, keep winning — Diddy.",
            "Diddy turns challenges into chances.",
            "Lead with heart, hustle with soul — Diddy.",
            "Diddy’s empire was built with sweat.",
            "Dream big, grind bigger — Diddy.",
            "Diddy makes the impossible possible.",
            "Hustle smart, hustle like Diddy.",
            "Diddy’s mindset shapes destiny.",
            "Power, passion, and Diddy.",
            "The hustle never quits — Diddy knows.",
            "Diddy’s journey is pure inspiration.",
            "Rise, grind, repeat — Diddy’s formula.",
            "From humble roots to global fame — Diddy.",
            "Diddy’s success is self-made.",
            "Dream it, do it — Diddy’s way.",
            "Diddy’s legacy is legendary.",
            "Hustle in silence, roar like Diddy.",
            "Diddy leads with vision and strength.",
            "Every move counts — Diddy knows.",
            "Diddy turns passion into profit.",
            "Work hard, stay humble — Diddy’s code.",
            "Diddy’s spirit never surrenders.",
            "Master the hustle, master life — Diddy.",
            "Diddy’s drive fuels the future.",
            "Make your mark, Diddy style.",
            "Hustle is art, and Diddy’s the artist.",
            "Diddy’s hustle inspires generations.",
            "Keep grinding, keep shining — Diddy.",
            "Diddy’s legacy lives forever.",
            "Success is a journey — Diddy leads.",
            "Diddy’s passion powers dreams.",
            "Stay focused, stay Diddy.",
            "Diddy’s hustle breaks barriers.",
            "Lead with courage — learn from Diddy.",
            "Diddy’s success speaks volumes.",
            "Grind hard, win easy — Diddy’s motto.",
            "Diddy’s vision creates empires.",
            "Dream bold, hustle harder — Diddy.",
            "The hustle is real — so is Diddy.",
            "Diddy’s spirit is unbreakable.",
            "From struggle to strength — Diddy’s story.",
            "Make every moment count — Diddy style.",
            "Diddy’s energy drives change.",
            "Hustle with heart — Diddy’s legacy.",
            "Diddy knows no limits.",
            "Create your path — Diddy’s advice.",
            "Diddy’s grind never fades.",
            "Passion plus hustle equals Diddy.",
            "Rise up and hustle — Diddy’s call.",
            "Diddy’s journey inspires hope.",
            "Hustle like a king — hustle like Diddy.",
            "Diddy’s success is relentless.",
            "Lead the way — Diddy’s example.",
            "Dream, hustle, repeat — Diddy’s mantra.",
            "Diddy’s legacy is motivation.",
            "Stay hungry, stay Diddy.",
            "Hustle hard, stay humble — Diddy.",
            "Diddy’s empire is built on grind.",
            "Make power moves — make Diddy moves.",
            "Diddy’s vision changes worlds.",
            "Keep pushing forward — Diddy style.",
            "Hustle strong, hustle smart — Diddy.",
            "Diddy’s success inspires all.",
            "Dream big, grind harder — Diddy.",
            "Diddy’s legacy is unstoppable.",
            "The hustle never ends — neither does Diddy.",
            "Lead with passion — learn from Diddy.",
            "Diddy’s journey is pure hustle.",
            "Make your dreams real — Diddy’s way.",
            "Diddy’s hustle is legendary.",
            "Stay driven, stay Diddy."
    };

    public KeybindSetting keybind = new KeybindSetting("H Clip Key", Keyboard.KEY_NONE);
    public BooleanSetting amLag = new BooleanSetting("Am Lag", false);
    public BooleanSetting toggleQuotes = new BooleanSetting("Quotes", true);

    public HClip()
    {
        super("H Clip", Category.Misc);

        this.addSettings(keybind, amLag, toggleQuotes);

        this.setDescription("H Clip on key", "Sends funny msg too");
    }

    private boolean wasKeyPressed = false;
    private boolean clipped = false;

    @SubscribeEvent
    public void frame(RenderWorldLastEvent event)
    {
        if (EmahiClient.mc.currentScreen != null)
            return;
        
        boolean isPressed = keybind.isPressed();

        if (isPressed && !wasKeyPressed)
        {
            // Key was just pressed this frame
            clipped = true;
            this.clip();
        }
        else if (!isPressed)
        {
            clipped = false;
        }

        wasKeyPressed = isPressed;  // update previous state for next frame
    }

    private void clip()
    {
        String motivation = diddyQuotes[Math.abs(random.nextInt() % diddyQuotes.length)];

        if (toggleQuotes.isEnabled())
            EmahiClient.sendMessage(ChatUtils.format("&8[&6Diddy&8] &a\"" + motivation + "\""));

        double speed = EmahiClient.mc.thePlayer.capabilities.getWalkSpeed() * (amLag.isEnabled() ? 2.7 : 2.806);
        double radians = EmahiClient.mc.thePlayer.rotationYaw * Math.PI / 180;

        double x = -Math.sin(radians) * speed;
        double z = Math.cos(radians) * speed;

        EmahiClient.mc.addScheduledTask(() -> {
            EmahiClient.mc.thePlayer.setVelocity(x, EmahiClient.mc.thePlayer.motionY, z);
            KeyBinding.setKeyBindState(EmahiClient.mc.gameSettings.keyBindForward.getKeyCode(), Keyboard.isKeyDown(EmahiClient.mc.gameSettings.keyBindForward.getKeyCode()));
        });
    }

    private Random random = new Random(System.currentTimeMillis());
}
