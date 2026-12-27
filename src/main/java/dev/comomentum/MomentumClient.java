package dev.comomentum;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
public class MomentumClient implements ClientModInitializer {
 private static int stamina=100;
 public void onInitializeClient(){
  String[] names={"dodge","dash","slam","guard"};
  int[] keys={GLFW.GLFW_KEY_R,GLFW.GLFW_KEY_G,GLFW.GLFW_KEY_C,GLFW.GLFW_KEY_V};
  KeyBinding[] binds=new KeyBinding[4];
  for(int i=0;i<4;i++)binds[i]=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.comomentum."+names[i],InputUtil.Type.KEYSYM,keys[i],"category.comomentum"));
  ClientPlayNetworking.registerGlobalReceiver(new Identifier("comomentum","stamina"),(client,handler,buf,response)->{int v=buf.readVarInt();client.execute(()->stamina=v);});
  ClientTickEvents.END_CLIENT_TICK.register(client->{
   for(int i=0;i<4;i++)while(binds[i].wasPressed()){
    if(client.player!=null && client.currentScreen==null && ClientPlayNetworking.canSend(Momentum.ACTION)){
     var b=PacketByteBufs.create();b.writeVarInt(i);ClientPlayNetworking.send(Momentum.ACTION,b);
    }
   }
  });
 }
}
