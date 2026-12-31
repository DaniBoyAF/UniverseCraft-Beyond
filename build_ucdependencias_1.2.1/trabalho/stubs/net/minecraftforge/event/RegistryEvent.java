package net.minecraftforge.event;
import net.minecraftforge.registries.*;
public class RegistryEvent<T extends IForgeRegistryEntry<T>>{public static class Register<T extends IForgeRegistryEntry<T>> extends RegistryEvent<T>{public IForgeRegistry<T> getRegistry(){return null;}}}
