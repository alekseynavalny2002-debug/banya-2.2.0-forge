package ru.banya;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.HashMap;
import java.util.Map;

public class BanyaItem extends Item {
    public BanyaItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockPos origin = context.getClickedPos().relative(context.getClickedFace());
        Direction forward = context.getHorizontalDirection();
        ItemStack stack = context.getItemInHand();

        if (!player.mayUseItemAt(origin, context.getClickedFace(), stack) || !hasRoom(level, origin, forward)) {
            player.displayClientMessage(Component.translatable("message.banya.no_room"), true);
            return InteractionResult.FAIL;
        }

        build(level, origin, forward);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        return InteractionResult.CONSUME;
    }

    private static BlockPos at(BlockPos origin, Direction forward, int right, int up, int depth) {
        return origin.relative(forward.getClockWise(), right).relative(forward, depth).above(up);
    }

    private static boolean hasRoom(Level level, BlockPos origin, Direction forward) {
        // Проверка зоны 7 в ширину (right от -3 до 3), 6 в высоту (up от 0 до 5), 9 в глубину (depth от 0 до 8)
        for (int right = -3; right <= 3; right++) {
            for (int up = 0; up <= 5; up++) {
                for (int depth = 0; depth <= 8; depth++) {
                    BlockPos pos = at(origin, forward, right, up, depth);
                    if (level.isOutsideBuildHeight(pos) || !level.getBlockState(pos).canBeReplaced()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static void build(Level level, BlockPos origin, Direction forward) {
        Direction leftDir = forward.getCounterClockWise();
        Direction rightDir = forward.getClockWise();

        Map<Character, BlockState> palette = new HashMap<>();
        palette.put(' ', Blocks.AIR.defaultBlockState());
        palette.put('C', Blocks.COBBLESTONE.defaultBlockState());
        palette.put('W', Blocks.SPRUCE_PLANKS.defaultBlockState());
        palette.put('L', Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
        palette.put('F', Blocks.SPRUCE_FENCE.defaultBlockState());
        palette.put('G', Blocks.GLASS_PANE.defaultBlockState());
        palette.put('B', Blocks.BRICKS.defaultBlockState());
        palette.put('O', Blocks.OAK_PLANKS.defaultBlockState());

        // Ваша печка из мода, повёрнутая лицом в центр парилки
        palette.put('P', Banya.STOVE.get().defaultBlockState()
                .setValue(StoveBlock.FACING, rightDir));

        // Фонари под потолком
        palette.put('I', Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));

        // Скаты двускатной крыши
        palette.put('1', Blocks.SPRUCE_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, rightDir)
                .setValue(StairBlock.HALF, Half.BOTTOM));
        palette.put('2', Blocks.SPRUCE_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, leftDir)
                .setValue(StairBlock.HALF, Half.BOTTOM));
        palette.put('T', Blocks.SPRUCE_SLAB.defaultBlockState());

        // Полки в парилке и ступенька на крыльцо
        palette.put('S', Blocks.OAK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, leftDir)
                .setValue(StairBlock.HALF, Half.BOTTOM));
        palette.put('E', Blocks.COBBLESTONE_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, forward)
                .setValue(StairBlock.HALF, Half.BOTTOM));

        // Входная и внутренняя двери
        palette.put('d', Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, forward)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
                .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT));
        palette.put('D', Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, forward)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
                .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT));

        // Слои снизу вверх (width = 7 [right: -3..3], height = 6 [up: 0..5], depth = 9 [depth: 0..8])
        String[][] layers = {
            // Слой Y = 0 (Фундамент и пол)
            {
                "   E   ",
                " LFFFL ",
                " LFFFL ",
                "LCCCCCL",
                "CCCCCCC",
                "CCCCCCC",
                "LCCCCCL",
                "CCCCCCC",
                "LCCCCCL"
            },
            // Слой Y = 1 (Стены, двери, печка и полки)
            {
                "       ",
                " F   F ",
                " F   F ",
                "LWWdWWL",
                "W     W",
                "W     W",
                "LWWdWWL",
                "WP   SW",
                "LWWWWWL"
            },
            // Слой Y = 2 (Стены, верх дверей, окна)
            {
                "       ",
                "       ",
                "       ",
                "LWWDWWL",
                "G     G",
                "W     W",
                "LWWDWWL",
                "WB    W",
                "LWWGWWL"
            },
            // Слой Y = 3 (Потолок и фонари)
            {
                "       ",
                " LFFFL ",
                " L   L ",
                "LWWWWWL",
                "W  I  W",
                "W     W",
                "LWWWWWL",
                "WB I  W",
                "LWWWWWL"
            },
            // Слой Y = 4 (Нижний ярус крыши)
            {
                "1     2",
                "1OOOOO2",
                "1OOOOO2",
                "1OOOOO2",
                "1OOOOO2",
                "1OOOOO2",
                "1OOOOO2",
                "1BOOOO2",
                "1OOOOO2"
            },
            // Слой Y = 5 (Верхний ярус крыши, конёк и труба)
            {
                " 1   2 ",
                " 1TTT2 ",
                " 1TTT2 ",
                " 1TTT2 ",
                " 1TTT2 ",
                " 1TTT2 ",
                " 1TTT2 ",
                " 1BTT2 ",
                " 1TTT2 "
            }
        };

        for (int y = 0; y < layers.length; y++) {
            for (int depth = 0; depth < layers[y].length; depth++) {
                String row = layers[y][depth];
                for (int x = 0; x < row.length(); x++) {
                    char key = row.charAt(x);
                    BlockState state = palette.get(key);
                    if (state != null) {
                        int right = x - 3;
                        level.setBlock(at(origin, forward, right, y, depth), state, 3);
                    }
                }
            }
        }
    }
}
