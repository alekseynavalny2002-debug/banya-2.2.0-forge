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
        // Проверка места: 8 в ширину (right: -3..4), 7 в высоту (up: 0..6 с учётом трубы), 9 в глубину (depth: 0..8 с козырьком)
        for (int right = -3; right <= 4; right++) {
            for (int up = 0; up <= 6; up++) {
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
        Map<Character, BlockState> palette = new HashMap<>();
        palette.put(' ', Blocks.AIR.defaultBlockState());
        palette.put('B', Blocks.STONE_BRICKS.defaultBlockState()); // Основание из каменного кирпича
        palette.put('W', Blocks.SPRUCE_PLANKS.defaultBlockState()); // Стены из еловых досок
        palette.put('L', Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y)); // Опоры из обтёсанного елового бревна
        palette.put('R', Blocks.DARK_OAK_PLANKS.defaultBlockState()); // Крыша из тёмного дуба (обод)
        palette.put('r', Blocks.DARK_OAK_SLAB.defaultBlockState()); // Крыша из тёмного дуба (центр)
        palette.put('G', Blocks.GLASS_PANE.defaultBlockState()); // Одно окно внутри
        palette.put('S', Blocks.SPRUCE_SLAB.defaultBlockState()); // Две полки из полублоков по бокам
        palette.put('I', Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true)); // Фонарик сверху
        palette.put('C', Blocks.STONE_BRICK_WALL.defaultBlockState()); // Дымоход из оград из каменного кирпича
        palette.put('F', Blocks.DARK_OAK_FENCE.defaultBlockState()); // Опоры козырька

        // Банная печка из вашего мода, повёрнутая лицом к входу
        palette.put('P', Banya.STOVE.get().defaultBlockState()
                .setValue(StoveBlock.FACING, forward.getOpposite()));

        // Козырёк и ступенька у двери
        palette.put('V', Blocks.DARK_OAK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, forward.getOpposite())
                .setValue(StairBlock.HALF, Half.TOP));
        palette.put('E', Blocks.STONE_BRICK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, forward)
                .setValue(StairBlock.HALF, Half.BOTTOM));

        // Еловая дверь (нижняя и верхняя половинки)
        palette.put('d', Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, forward)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
                .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT));
        palette.put('D', Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, forward)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
                .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT));

        // Слои снизу вверх: коробка 8x8 (depth 1..8) и высота 5 блоков (Y = 0..4) + выход трубы на Y = 5..6
        String[][] layers = {
            // Слой Y = 0 (Основание 8x8 из каменного кирпича + ступенька у входа)
            {
                "   EE   ",
                "BBBBBBBB",
                "BBBBBBBB",
                "BBBBBBBB",
                "BBBBBBBB",
                "BBBBBBBB",
                "BBBBBBBB",
                "BBBBBBBB",
                "BBBBBBBB"
            },
            // Слой Y = 1 (Стены, опоры, дверь, 2 полки по бокам, банная печка у дальней стены)
            {
                "  F  F  ",
                "LWWdWWWL",
                "WS    SW",
                "WS    SW",
                "WS    SW",
                "WS    SW",
                "W      W",
                "W  P   W",
                "LWWWWWWL"
            },
            // Слой Y = 2 (Стены, опоры, верх двери, 1 окно справа, начало дымохода прямо над печкой)
            {
                "  F  F  ",
                "LWWDWWWL",
                "W      W",
                "W      W",
                "W      G",
                "W      W",
                "W      W",
                "W  C   W",
                "LWWWWWWL"
            },
            // Слой Y = 3 (Верх стен, опоры, козырёк у двери, фонарик сверху, дымоход)
            {
                "  VVVV  ",
                "LWWWWWWL",
                "W      W",
                "W      W",
                "W  I   W",
                "W      W",
                "W      W",
                "W  C   W",
                "LWWWWWWL"
            },
            // Слой Y = 4 (Крыша из тёмного дуба, сквозь которую проходит дымоход)
            {
                "        ",
                "RRRRRRRR",
                "RrrrrrrR",
                "RrrrrrrR",
                "RrrrrrrR",
                "RrrrrrrR",
                "RrrrrrrR",
                "RrrCrrrR",
                "RRRRRRRR"
            },
            // Слой Y = 5 (Выход дымохода над крышей)
            {
                "        ",
                "        ",
                "        ",
                "        ",
                "        ",
                "        ",
                "        ",
                "   C    ",
                "        "
            },
            // Слой Y = 6 (Верхушка дымохода на улице)
            {
                "        ",
                "        ",
                "        ",
                "        ",
                "        ",
                "        ",
                "        ",
                "   C    ",
                "        "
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
