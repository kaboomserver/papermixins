package pw.kaboom.papermixins.mixin.feat.always_close_dialog;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.server.dialog.Dialog;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import pw.kaboom.papermixins.util.DialogUtil;

@Mixin(ClickEvent.ShowDialog.class)
public abstract class ShowDialogClickEventMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, name = "dialog")
    private static Holder<Dialog> init(final Holder<Dialog> dialog) {
        if (dialog.kind() == Holder.Kind.REFERENCE) return dialog;

        return Holder.direct(DialogUtil.modifyDialog(dialog.value()));
    }
}
