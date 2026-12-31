package net.minecraftforge.fml.common.gameevent;
public class TickEvent {
    public enum Phase { START, END }
    public Phase phase;
    public static class PlayerTickEvent extends TickEvent {
        public net.minecraft.entity.player.EntityPlayer player;
    }
    public static class ServerTickEvent extends TickEvent {}
}
