package pw.kaboom.papermixins.duck;

import com.mojang.brigadier.tree.CommandNode;
import com.mojang.datafixers.util.Pair;

public interface ExtraNodeConvertExtension {
    ScopedValue<Pair<CommandNode<?>, CommandNode<?>>> EXTRA_NODE = ScopedValue.newInstance();
}
