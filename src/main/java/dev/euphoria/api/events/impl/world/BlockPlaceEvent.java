package dev.euphoria.api.events.impl.world;

import dev.euphoria.api.events.CancellableEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;

@Getter
@Setter
@AllArgsConstructor
public class BlockPlaceEvent extends CancellableEvent {
    public BlockPos pos;
    public IBlockState state;
}
