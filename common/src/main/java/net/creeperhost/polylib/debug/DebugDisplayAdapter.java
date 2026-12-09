package net.creeperhost.polylib.debug;

import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.gui.components.debug.DebugGroups;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.resources.Identifier;

import java.util.Collection;

/** Adapts PolyLib's named debug groups to vanilla's group objects. */
public final class DebugDisplayAdapter implements PolyDebugDisplayer {
    private final DebugScreenDisplayer displayer;

    public DebugDisplayAdapter(DebugScreenDisplayer displayer) {
        this.displayer = displayer;
    }

    @Override
    public void addLine(String text) {
        displayer.addToGroup(DebugGroups.MISC, text);
    }

    @Override
    public void addPriorityLine(String text) {
        displayer.addPriorityLine(text);
    }

    @Override
    public void addToGroup(Identifier group, Collection<String> lines) {
        if (!group.getNamespace().equals("minecraft")) return;
        DebugGroup target = switch (group.getPath()) {
            case "help" -> DebugGroups.HELP;
            case "misc" -> DebugGroups.MISC;
            case "priority" -> DebugGroups.PRIORITY;
            case "light" -> DebugGroups.LIGHT;
            case "looking_at_block" -> DebugGroups.LOOKING_AT_BLOCK;
            case "looking_at_fluid" -> DebugGroups.LOOKING_AT_FLUID;
            case "looking_at_entity" -> DebugGroups.LOOKING_AT_ENTITY;
            case "memory" -> DebugGroups.MEMORY;
            case "position" -> DebugGroups.POSITION;
            case "chunk_rendering" -> DebugGroups.CHUNK_RENDERING;
            case "performance_impactors" -> DebugGroups.PERFORMANCE_IMPACTORS;
            case "system_specs" -> DebugGroups.SYSTEM_SPECS;
            case "heightmap" -> DebugGroups.HEIGHTMAP;
            case "chunk_generation" -> DebugGroups.CHUNK_GENERATION;
            case "spawn_counts" -> DebugGroups.SPAWN_COUNTS;
            default -> null;
        };
        if (target != null) displayer.addToGroup(target, lines);
    }
}
