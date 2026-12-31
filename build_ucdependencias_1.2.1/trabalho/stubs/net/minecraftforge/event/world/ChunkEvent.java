package net.minecraftforge.event.world;
public class ChunkEvent {
    public net.minecraft.world.World getWorld(){return null;}
    public Object getChunk(){return null;}
    public static class Load extends ChunkEvent {}
}
