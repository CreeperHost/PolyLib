package net.creeperhost.polylib.mixin;

import net.creeperhost.polylib.event.data.CancelContext;
import net.creeperhost.polylib.event.events.server.PolyChatEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public class CommandExecuteMixin {
    @Inject(method = "performCommand", at = @At("HEAD"), cancellable = true)
    private static void polylib$beforeCommand(CommandSourceStack source, ParseBox.Result command,
                                             String commandString, CallbackInfo ci) {
        CancelContext context = new CancelContext();
        PolyChatEvents.COMMAND_EXECUTE.invoker().onCommandExecute(source, new String[]{commandString}, context);
        if (context.isCancelled()) ci.cancel();
    }
}
