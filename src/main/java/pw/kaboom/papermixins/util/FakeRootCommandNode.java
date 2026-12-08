package pw.kaboom.papermixins.util;

import com.mojang.brigadier.tree.RootCommandNode;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSetSupplier;

import java.util.function.Predicate;

public final class FakeRootCommandNode<S extends PermissionSetSupplier> extends RootCommandNode<S> {
    private final Predicate<S> requirement = new PermissionProviderCheck<>(PermissionCheck.AlwaysPass.INSTANCE);

    @Override
    public Predicate<S> getRequirement() {
        return this.requirement;
    }

    @Override
    public String toString() {
        return "<fake root>";
    }
}
