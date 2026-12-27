package ru.banya;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Всё, что видно на экране: температура и краснота. */
@Mod.EventBusSubscriber(modid = Banya.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientHeat {
    private static int temperature;
    private static boolean danger;
    private static long visibleUntil;

    static void update(int newTemperature, boolean newDanger) {
        temperature = newTemperature;
        danger = newDanger;
        // Вышел из бани: пакеты перестали приходить, и через 1,5 секунды всё пропадёт
        visibleUntil = System.currentTimeMillis() + 1500;
    }


    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 0 && stack.getItem() instanceof DyeableLeatherItem
                ? ((DyeableLeatherItem) stack.getItem()).getColor(stack) : 0xFFFFFFFF, Banya.HAT.get());
    }

    @SubscribeEvent
    public static void registerOverlay(RegisterGuiOverlaysEvent event) {
        event.registerBelowAll("heat", (gui, graphics, partialTick, width, height) -> {
            if (System.currentTimeMillis() > visibleUntil) return;

            // Чем горячее, тем краснее: от 30° (прозрачно) до 120° (сильно)
            int alpha = (int) (Mth.clamp((temperature - 30) / 90F, 0F, 1F) * 150);
            graphics.fill(0, 0, width, height, (alpha << 24) | 0xC00000);

            Font font = Minecraft.getInstance().font;
            int color = danger ? 0xFF5555 : temperature >= 70 ? 0xFFAA00 : 0xFFFFFF;
            graphics.drawCenteredString(font,
                    Component.translatable("hud.banya.temperature", temperature), width / 2, 8, color);
            if (danger) {
                graphics.drawCenteredString(font,
                        Component.translatable("hud.banya.danger"), width / 2, 20, 0xFF5555);
            }
        });
    }
}
