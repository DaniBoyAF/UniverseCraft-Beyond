package net.minecraftforge.fml.common;
import java.lang.annotation.*; import net.minecraftforge.fml.relauncher.Side;
@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE)
public @interface Mod{
 String modid(); String name() default ""; String version() default "";
 String dependencies() default ""; String acceptableRemoteVersions() default "";
 @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) @interface EventHandler{}
 @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE)
 @interface EventBusSubscriber{Side[] value() default {Side.CLIENT,Side.SERVER}; String modid() default "";}
}
