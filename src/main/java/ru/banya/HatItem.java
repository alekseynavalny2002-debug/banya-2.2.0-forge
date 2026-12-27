package ru.banya;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;

/** Цветная банная шапка: цвет берётся из NBT рецепта и применяется к модели брони. */
public class HatItem extends ArmorItem implements DyeableLeatherItem {
    private static final int DEFAULT_HAT_COLOR = 0xFFFFFF;

    public HatItem(Properties properties) {
        super(ArmorMaterials.LEATHER, ArmorItem.Type.HELMET, properties);
    }

    // Не используем коричневый цвет кожаной брони Minecraft по умолчанию.
    @Override
    public int getColor(ItemStack stack) {
        CompoundTag display = stack.getTagElement("display");
        if (display != null && display.contains("color", Tag.TAG_INT)) {
            return display.getInt("color");
        }
        return DEFAULT_HAT_COLOR;
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        setColor(stack, DEFAULT_HAT_COLOR);
        return stack;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        String suffix = "overlay".equals(type) ? "_overlay" : "";
        return Banya.MODID + ":textures/models/armor/banya_hat_layer_1" + suffix + ".png";
    }
}
