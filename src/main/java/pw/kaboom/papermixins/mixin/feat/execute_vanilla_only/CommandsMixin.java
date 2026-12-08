package pw.kaboom.papermixins.mixin.feat.execute_vanilla_only;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import com.mojang.datafixers.util.Pair;
import io.papermc.paper.command.brigadier.PaperBrigadier;
import io.papermc.paper.command.brigadier.UpstreamRootNode;
import net.minecraft.commands.*;
import net.minecraft.commands.suggestions.SuggestionContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pw.kaboom.papermixins.duck.ExtraNodeConvertExtension;
import pw.kaboom.papermixins.util.FakeRootCommandNode;
import pw.kaboom.papermixins.util.MixinConstants;

import java.util.List;
import java.util.function.Consumer;

@Mixin(Commands.class)
public abstract class CommandsMixin {
    @Shadow
    @Final
    private ParseBox parseBox;

    @Shadow
    @Final
    private SuggestionBox suggestionBox;

    @WrapOperation(method = "<init>",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/commands/ParseBox;fromFullTree" +
            "(Lcom/mojang/brigadier/CommandDispatcher;)Lnet/minecraft/commands/ParseBox;"))
    private ParseBox init$parseBox(
        final CommandDispatcher<CommandSourceStack> dispatcher, final Operation<ParseBox> original,
        final @Share("parseVanillaRoot") LocalRef<RootCommandNode<ParseContext>> parseVanillaRoot
    ) {
        final FakeRootCommandNode<ParseContext> parseRoot = new FakeRootCommandNode<>();
        parseVanillaRoot.set(parseRoot);

        return ScopedValue.where(ExtraNodeConvertExtension.EXTRA_NODE, Pair.of(MixinConstants.VANILLA_DISPATCHER.getRoot(), parseRoot))
            .call(() -> original.call(dispatcher));
    }

    @WrapOperation(method = "<init>",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/commands/SuggestionBox;fromFullTree" +
            "(Lcom/mojang/brigadier/CommandDispatcher;)Lnet/minecraft/commands/SuggestionBox;"))
    private SuggestionBox init$suggestionBox(
        final CommandDispatcher<CommandSourceStack> dispatcher, final Operation<SuggestionBox> original,
        final @Share("suggestionVanillaRoot") LocalRef<RootCommandNode<SuggestionContext>> suggestionVanillaRoot
    ) {
        final FakeRootCommandNode<SuggestionContext> suggestionRoot = new FakeRootCommandNode<>();
        suggestionVanillaRoot.set(suggestionRoot);

        return ScopedValue.where(ExtraNodeConvertExtension.EXTRA_NODE, Pair.of(MixinConstants.VANILLA_DISPATCHER.getRoot(), suggestionRoot))
            .call(() -> original.call(dispatcher));
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void init(
        final Consumer<CommandDispatcher<CommandSourceStack>> commandRegistration, final CallbackInfo ci,
        final @Share("parseVanillaRoot") LocalRef<RootCommandNode<ParseContext>> parseVanillaRoot,
        final @Share("suggestionVanillaRoot") LocalRef<RootCommandNode<SuggestionContext>> suggestionVanillaRoot
    ) {
        MixinConstants.setVanillaDispatcherPaper(new CommandDispatcher<>(new UpstreamRootNode(
            MixinConstants.VANILLA_DISPATCHER.getRoot(),
            List.of(
                new UpstreamRootNode.DownstreamRootNode<>(
                    parseVanillaRoot.get(), this.parseBox.nodeConverter
                ),
                new UpstreamRootNode.DownstreamRootNode<>(
                    suggestionVanillaRoot.get(), this.suggestionBox.nodeConverter
                )
            )
        )));
    }

    @Inject(method = "registerVanillaCommands(Lcom/mojang/brigadier/CommandDispatcher;Lnet/minecraft/commands/Commands$CommandSelection;" +
        "Lnet/minecraft/commands/CommandBuildContext;Z)V",
        at = @At(value = "INVOKE", target = "Ljava/util/ArrayList;<init>(Ljava/util/Collection;)V"))
    private static void registerVanillaCommands$arrayList(
        final CommandDispatcher<CommandSourceStack> dispatcher, final Commands.CommandSelection commandSelection,
        final CommandBuildContext context, final boolean modernVanillaNamespacing, final CallbackInfo ci
    ) {
        for (CommandNode<CommandSourceStack> node : dispatcher.getRoot().getChildren()) {
            if (node instanceof final LiteralCommandNode<CommandSourceStack> literal) {
                node = PaperBrigadier.copyLiteral(literal.getLiteral(), literal);
            }

            MixinConstants.VANILLA_DISPATCHER.getRoot().addChild(node);
        }
    }
}
