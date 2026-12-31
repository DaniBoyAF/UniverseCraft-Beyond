package net.minecraft.block;
import net.minecraft.block.material.Material; import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.*; import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase; import net.minecraft.util.*;
import net.minecraft.util.math.*; import net.minecraft.world.*;
import net.minecraftforge.registries.IForgeRegistryEntry;
public class Block implements IForgeRegistryEntry<Block>{
 protected BlockStateContainer field_176227_L; protected IBlockState field_176228_M;
 public Block(Material m){field_176227_L=func_180661_e(); field_176228_M=field_176227_L.func_177621_b();}
 public Block func_149663_c(String s){return this;}
 public Block func_149647_a(CreativeTabs t){return this;}
 public Block func_149711_c(float f){return this;}
 public Block func_149752_b(float f){return this;}
 public void func_180632_j(IBlockState s){field_176228_M=s;}
 public IBlockState func_176223_P(){return field_176228_M;}
 protected BlockStateContainer func_180661_e(){return new BlockStateContainer(this,new IProperty[0]);}
 public IBlockState func_176203_a(int m){return func_176223_P();}
 public int func_176201_c(IBlockState s){return 0;}
 public boolean func_149662_c(IBlockState s){return true;}
 public boolean func_149686_d(IBlockState s){return true;}
 public AxisAlignedBB func_185496_a(IBlockState s,IBlockAccess w,BlockPos p){return new AxisAlignedBB(0,0,0,1,1,1);}
 public AxisAlignedBB func_180646_a(IBlockState s,IBlockAccess w,BlockPos p){return func_185496_a(s,w,p);}
 public boolean func_176196_c(World w,BlockPos p){return true;}
 public boolean func_176198_a(World w,BlockPos p,EnumFacing f){return true;}
 public IBlockState func_180642_a(World w,BlockPos p,EnumFacing f,float x,float y,float z,int meta,EntityLivingBase e,EnumHand h){return func_176223_P();}
 public boolean hasTileEntity(IBlockState s){return false;}
 public net.minecraft.tileentity.TileEntity createTileEntity(World w,IBlockState s){return null;}
 public boolean func_180639_a(World w,BlockPos p,IBlockState s,net.minecraft.entity.player.EntityPlayer player,EnumHand hand,EnumFacing f,float x,float y,float z){return false;}
 public Block setRegistryName(ResourceLocation n){return this;}
 public IForgeRegistryEntry<Block> setRegistryName(String n){return this;}
 public ResourceLocation getRegistryName(){return null;}
 public Class<Block> getRegistryType(){return Block.class;}
}
