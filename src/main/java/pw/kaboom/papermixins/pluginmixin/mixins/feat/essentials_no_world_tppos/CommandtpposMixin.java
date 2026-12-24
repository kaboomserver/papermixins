package pw.kaboom.papermixins.pluginmixin.mixins.feat.essentials_no_world_tppos;

import com.earth2me.essentials.commands.Commandtppos;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.bukkit.Location;
import org.bukkit.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pw.kaboom.papermixins.pluginmixin.PluginMixin;

@PluginMixin("Essentials")
@Mixin(Commandtppos.class)
public abstract class CommandtpposMixin {
    @WrapOperation(
        method = {"run(Lorg/bukkit/Server;Lcom/earth2me/essentials/User;Ljava/lang/String;[Ljava/lang/String;)V",
            "run(Lorg/bukkit/Server;Lcom/earth2me/essentials/CommandSource;Ljava/lang/String;[Ljava/lang/String;)V"},
        at = @At(value = "INVOKE", target = "Lorg/bukkit/Location;setWorld(Lorg/bukkit/World;)V")
    )
    private void run$setWorld(final Location instance, final World world, final Operation<Void> original) {
    }
}
