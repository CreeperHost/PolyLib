package net.creeperhost.polylib.containers.slots;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;

public class SlotInput extends Slot
{
    public SlotInput(Container container, int i, int j, int k)
    {
        super(container, i, j, k, Section.INPUT);
    }
}
