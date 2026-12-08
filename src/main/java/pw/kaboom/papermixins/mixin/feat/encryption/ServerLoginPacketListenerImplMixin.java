package pw.kaboom.papermixins.mixin.feat.encryption;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import net.minecraft.util.crypto.SessionKeys;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import pw.kaboom.papermixins.util.ViaVersionHax;

import static pw.kaboom.papermixins.util.ProtocolVersions.v1_20_6;

@Mixin(ServerLoginPacketListenerImpl.class)
public abstract class ServerLoginPacketListenerImplMixin {
    @Shadow
    @Final
    private MinecraftServer server;

    @Shadow
    @Final
    public Connection connection;

    @WrapOperation(method = "handleHello",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;usesAuthentication()Z"))
    private boolean handleHello$usesAuthentication(final MinecraftServer instance, final Operation<Boolean> original) {
        return original.call(instance)
            || (ViaVersionHax.getOriginalVersion(this.connection.channel) >= v1_20_6
            && !GlobalConfiguration.get().proxies.bungeeCord.enabled && !GlobalConfiguration.get().proxies.velocity.enabled);
    }

    @ModifyArg(method = "handleHello",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/crypto/SessionKeyExchange$ServerSideFactory;createServerSide" +
            "(Lio/netty/channel/ChannelId;Ljava/lang/String;IZ)Lnet/minecraft/util/crypto/SessionKeyExchange;"))
    private boolean handleHello$createServerSide(final boolean authenticationRequested) {
        return this.server.usesAuthentication();
    }

    @Mixin(targets = "net/minecraft/server/network/ServerLoginPacketListenerImpl$1")
    private abstract static class AuthenticationThreadMixin {
        @Shadow
        @Final
        ServerLoginPacketListenerImpl this$0;

        @Shadow
        @Final
        SessionKeys val$sessionKeys;

        @WrapMethod(method = "run")
        private void runAuth(final Operation<Void> original) {
            final ServerLoginPacketListenerImplAccessor accessor = ((ServerLoginPacketListenerImplAccessor) this.this$0);
            if (accessor.getServer().usesAuthentication()) {
                original.call();
                return;
            }

            final String username = accessor.getRequestedUsername();
            if (username == null) throw new IllegalStateException("Missing username");
            accessor.invokeApplyConnectionEncryption(accessor.invokeCreateOfflineProfile(username), val$sessionKeys);
        }
    }
}
