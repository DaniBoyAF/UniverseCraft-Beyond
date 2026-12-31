package net.minecraft.util;
public enum EnumFacing{DOWN,UP,NORTH,SOUTH,WEST,EAST; public int func_176745_a(){return ordinal();} public static EnumFacing func_82600_a(int i){return values()[Math.abs(i%6)];}}
