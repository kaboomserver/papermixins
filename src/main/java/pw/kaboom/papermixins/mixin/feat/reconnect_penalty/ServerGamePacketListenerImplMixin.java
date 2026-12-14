package pw.kaboom.papermixins.mixin.feat.reconnect_penalty;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCommandBlockPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    @Unique
    private int ticksUntilCommandSet = 50;
    @Shadow
    public ServerPlayer player;

    @Inject(method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerCommandSuggestionsProvider;tick()V"))
    private void tick(final CallbackInfo ci) {
        if (this.ticksUntilCommandSet > 0) this.ticksUntilCommandSet--;
    }

    @Inject(method = "handleSetCommandBlock", at = @At(value = "HEAD"), cancellable = true)
    private void handleSetCommandBlock(final ServerboundSetCommandBlockPacket packet, final CallbackInfo ci) {
        if (this.ticksUntilCommandSet == 0) return;

        this.player.sendSystemMessage(Component.translatable("advMode.notAllowed"));
        ci.cancel();
    }
}
