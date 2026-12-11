package pl.dripstonetrapdoor.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.util.ActionResult;

@Mixin(TrapdoorBlock.class)
public abstract class TrapdoorBlockMixin {

	/** Predkosc spadania (bloki/tick). Vanilla ~0.04 na start, 3.0 = bardzo szybko. */
	private static final double DROP_SPEED = 3.0D;

	/** Redstone / sasiednie bloki otwieraja klape. */
	@Inject(method = "neighborUpdate", at = @At("RETURN"))
	private void dripstonetrapdoor$onNeighborUpdate(BlockState state, World world, BlockPos pos, CallbackInfo ci) {
		dripstonetrapdoor$dropIfOpen(world, pos);
	}

	/** Gracz otwiera klape recznie (PPM). */
	@Inject(method = "onUse", at = @At("RETURN"))
	private void dripstonetrapdoor$onUse(BlockState state, World world, BlockPos pos, CallbackInfoReturnable<ActionResult> cir) {
		dripstonetrapdoor$dropIfOpen(world, pos);
	}

	private static void dripstonetrapdoor$dropIfOpen(World world, BlockPos pos) {
		if (world.isClient()) {
			return;
		}
		// stan klapy po zmianie
		BlockState trapdoor = world.getBlockState(pos);
		if (!trapdoor.contains(Properties.OPEN) || !trapdoor.get(Properties.OPEN)) {
			return;
		}

		// zbieramy kolumne stalaktytow wiszacych bezposrednio pod klapa
		BlockPos.Mutable cursor = pos.down().mutableCopy();
		while (true) {
			BlockState s = world.getBlockState(cursor);
			if (!s.isOf(Blocks.POINTED_DRIPSTONE)
					|| s.get(Properties.VERTICAL_DIRECTION) != Direction.DOWN) {
				break;
			}
			FallingBlockEntity falling = FallingBlockEntity.spawnFromBlock(world, cursor.toImmutable(), s);
			// tak samo jak vanilla: obrazenia od spadajacego naciekow
			falling.setHurtEntities(2.0F, 40);
			// mega szybkie spadanie: startowa predkosc w dol (bloki/tick)
			falling.setVelocity(0.0D, -DROP_SPEED, 0.0D);
			cursor.move(Direction.DOWN);
		}
	}
}
