package dev.comomentum;
import net.fabricmc.api.ModInitializer;
import net.minecraft.sound.SoundEvent;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
public class Sounds implements ModInitializer {
 static SoundEvent register(String n){Identifier id=new Identifier("comomentum",n);return Registry.register(Registries.SOUND_EVENT,id,SoundEvent.of(id));}
 public static final SoundEvent IMPACT=register("impact"), DASH=register("dash"), PARRY=register("parry");
 public void onInitialize(){}
}
