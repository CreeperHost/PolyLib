package net.creeperhost.polylib.mixin.client;

import net.creeperhost.polylib.debug.PolyDebugEntry;
import net.creeperhost.polylib.debug.PolyDebugEntryType;
import net.creeperhost.polylib.debug.PolyDebugRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Registers PolyLib debug entries while vanilla bootstraps the client registry.
 */
@Mixin(DebugScreenEntries.class)
public abstract class FabricDebugEntriesMixin
{
    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void polylib$registerEntries(WritableRegistry<DebugScreenEntry> registry, CallbackInfo ci)
    {
        for (PolyDebugEntryType type : PolyDebugRegistry.getAll())
        {
            Registry.register(registry, type.id(), buildMcEntry(type.entry()));
        }
    }

    // ── Adapter factory ───────────────────────────────────────────────────────

    private static DebugScreenEntry buildMcEntry(PolyDebugEntry poly)
    {
        return new DebugScreenEntry()
        {
            @Override
            public boolean isAllowed(boolean reducedDebugInfo)
            {
                return poly.isAllowed(Minecraft.getInstance(), reducedDebugInfo);
            }

            @Override
            public void display(DebugScreenDisplayer mcDisplayer,
                                @Nullable Level level,
                                @Nullable LevelChunk clientChunk,
                                @Nullable LevelChunk serverChunk)
            {
                poly.display(new net.creeperhost.polylib.debug.DebugDisplayAdapter(mcDisplayer), level, clientChunk, serverChunk);
            }
        };
    }

}
