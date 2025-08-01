package net.emahi.modules.mining;

import net.emahi.mining.MiningBlock;
import net.emahi.modules.Module;
import net.emahi.settings.impl.EnumSetting;
import net.emahi.settings.impl.NumberSetting;
import net.emahi.utils.ArrayUtils;

import java.util.ArrayList;
import java.util.LinkedList;

public class OreMacro extends Module
{
    public EnumSetting<RotationType> rotationType = new EnumSetting<>("Rotation Type", RotationType.Speed);

    // speed
    public NumberSetting minSpeed = new NumberSetting("Rotate Speed", 2, 0.1, 5, 0.1, a -> rotationType.is(RotationType.Time));
    public NumberSetting maxSpeed = new NumberSetting("Rotate Speed", 2, 0.1, 5, 0.1, a -> rotationType.is(RotationType.Time));
    // time
    public NumberSetting minTime = new NumberSetting("Min Time", 220, 100, 500, 10, a -> rotationType.is(RotationType.Speed));
    public NumberSetting maxTime = new NumberSetting("Max Time", 320, 100, 800, 10, a -> rotationType.is(RotationType.Speed));

    public ArrayList<MiningBlock> blocks = new ArrayList<>();

    public OreMacro()
    {
        super("Ore Macro", Category.Mining);

        this.addSettings("General", rotationType);

        this.addSettings("Rotations", minSpeed, maxSpeed, minTime, maxTime);

        ArrayUtils.addRange(blocks, new MiningBlock(57, "Diamond"));

        blocks.forEach(c -> {
            this.addSetting("Blocks", c.getEnabled());
        });

        this.setFlagType(FlagType.DETECTED);
    }

    public enum RotationType
    {
        Time,
        Speed;
    }
}
