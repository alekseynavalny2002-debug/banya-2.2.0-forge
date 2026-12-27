package ru.banya;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public class Network {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Banya.MODID, "main"), () -> "1", "1"::equals, "1"::equals);

    public record Heat(int temperature, boolean danger) {
        void write(FriendlyByteBuf buf) {
            buf.writeInt(temperature);
            buf.writeBoolean(danger);
        }

        static Heat read(FriendlyByteBuf buf) {
            return new Heat(buf.readInt(), buf.readBoolean());
        }

        void handle(Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientHeat.update(temperature, danger)));
            context.get().setPacketHandled(true);
        }
    }

    public static void register() {
        CHANNEL.registerMessage(0, Heat.class, Heat::write, Heat::read, Heat::handle);
    }

    public static void sendHeat(ServerPlayer player, int temperature, boolean danger) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Heat(temperature, danger));
    }
}
