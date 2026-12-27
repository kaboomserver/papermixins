package pw.kaboom.papermixins.mixin.fix.command_source_stack_regression;

import io.papermc.paper.command.brigadier.argument.WrappedArgumentCommandNode;
import net.minecraft.commands.ParseContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(WrappedArgumentCommandNode.class)
public abstract class WrappedArgumentCommandNodeMixin {
    @ModifyArg(method = "parse", at = @At(value = "INVOKE", target = "parse"), index = 1)
    private Object parse(final Object source) {
        if (source instanceof final ParseContext.Simple simple) {
            return simple.legacyCommandSourceStack();
        }
        return source;
    }
}
