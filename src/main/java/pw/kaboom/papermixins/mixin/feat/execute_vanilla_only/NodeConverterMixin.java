package pw.kaboom.papermixins.mixin.feat.execute_vanilla_only;

import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import com.mojang.datafixers.util.Pair;
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.CommandSourceStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pw.kaboom.papermixins.duck.ExtraNodeConvertExtension;

import java.util.Map;

@Mixin(CommandBox.NodeConverter.class)
public abstract class NodeConverterMixin {
    @Shadow
    protected abstract void discoverNodes(final CommandNode<?> input);

    @Shadow
    @Final
    private Map<CommandNode<?>, CommandNode<?>> clonedNodes;

    @Inject(method = "convert(Lcom/mojang/brigadier/tree/RootCommandNode;)Lcom/mojang/brigadier/tree/RootCommandNode;",
        at = @At(value = "FIELD", target = "Lnet/minecraft/commands/CommandBox$NodeConverter;postponedNodes:Ljava/util/List;",
            opcode = Opcodes.GETFIELD))
    private void convertSubtree$postponedNodes(final RootCommandNode<CommandSourceStack> input,
                                               final CallbackInfoReturnable<RootCommandNode<?>> cir) {
        if (!ExtraNodeConvertExtension.EXTRA_NODE.isBound()) return;
        final Pair<CommandNode<?>, CommandNode<?>> pair = ExtraNodeConvertExtension.EXTRA_NODE.get();

        this.clonedNodes.put(pair.getFirst(), pair.getSecond());
        for (final CommandNode<?> child : pair.getFirst().getChildren()) {
            this.discoverNodes(child);
        }
    }
}
