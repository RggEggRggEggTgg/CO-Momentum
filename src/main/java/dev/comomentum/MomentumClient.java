package dev.comomentum;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.Properties;
import java.nio.file.*;
import java.io.*;
public class MomentumClient implements ClientModInitializer {
 public static int stamina=100,anim=-1,animTicks=0,hits=0,cooldown=0;
 public static boolean touch=true,hud=true;
 public static float scale=1f;
 static final String[] names={"dodge","dash","slam","guard"}, labels={"D","»","↓","G"};
 static final int[] colors={0xff51caff,0xffffae42,0xffff6152,0xffb28aff};
 static final KeyBinding[] binds=new KeyBinding[4];
 public void onInitializeClient(){
  Path path=Paths.get("config","comomentum.properties"); Properties p=new Properties();
  try{if(Files.exists(path))try(InputStream in=Files.newInputStream(path)){p.load(in);}
   touch=Boolean.parseBoolean(p.getProperty("touchButtons","true"));hud=Boolean.parseBoolean(p.getProperty("hud","true"));
   scale=Math.max(.65f,Math.min(1.5f,Float.parseFloat(p.getProperty("scale","1"))));
   if(!Files.exists(path)){Files.createDirectories(path.getParent());p.setProperty("touchButtons","true");p.setProperty("hud","true");p.setProperty("scale","1");try(OutputStream out=Files.newOutputStream(path)){p.store(out,"CO-Momentum");}}
  }catch(Exception ignored){}
  int[] keys={GLFW.GLFW_KEY_R,GLFW.GLFW_KEY_G,GLFW.GLFW_KEY_C,GLFW.GLFW_KEY_V};
  for(int i=0;i<4;i++)binds[i]=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.comomentum."+names[i],InputUtil.Type.KEYSYM,keys[i],"category.comomentum"));
  ClientPlayNetworking.registerGlobalReceiver(new Identifier("comomentum","stamina"),(client,handler,buf,response)->{int s=buf.readVarInt(),h=buf.readVarInt(),c=buf.readVarInt();client.execute(()->{stamina=s;hits=h;cooldown=c;});});
  ClientTickEvents.END_CLIENT_TICK.register(client->{if(animTicks>0)animTicks--;if(client.player==null){stamina=100;animTicks=0;}for(int i=0;i<4;i++)while(binds[i].wasPressed())send(i);});
  HudRenderCallback.EVENT.register((ctx,delta)->draw(ctx));
 }
 public static void send(int i){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.currentScreen!=null||!ClientPlayNetworking.canSend(Momentum.ACTION))return;var b=PacketByteBufs.create();b.writeVarInt(i);ClientPlayNetworking.send(Momentum.ACTION,b);if(cooldown==0){anim=i;animTicks=8;}}
 public static int size(){return Math.round(30*scale);}
 public static int bx(int i,int w){return w-size()-5-(i%2)*(size()+4);}
 public static int by(int i,int h){return h/2+12+(i/2)*(size()+4);}
 public static boolean click(double x,double y,int w,int h){if(!touch)return false;for(int i=0;i<4;i++){int a=bx(i,w),b=by(i,h),z=size();if(x>=a&&x<a+z&&y>=b&&y<b+z){send(i);return true;}}return false;}
 static void draw(DrawContext d){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.options.hudHidden||c.currentScreen!=null||!ClientPlayNetworking.canSend(Momentum.ACTION))return;
 int w=c.getWindow().getScaledWidth(),h=c.getWindow().getScaledHeight();
 if(hud){int x=w/2-45,y=h-54;d.fill(x-2,y-2,x+92,y+7,0xc0121724);d.fill(x,y,x+90,y+5,0xff303846);d.fill(x,y,x+90*stamina/100,y+5,stamina<25?0xffef5757:0xff4cd7ff);d.drawTextWithShadow(c.textRenderer,"Momentum "+hits+"/3",x,y-11,0xffffffff);}
 if(touch)for(int i=0;i<4;i++){int x=bx(i,w),y=by(i,h),z=size();d.fill(x,y,x+z,y+z,0x99141b29);d.fill(x,y,x+z,y+2,colors[i]);d.drawCenteredTextWithShadow(c.textRenderer,labels[i],x+z/2,y+z/2-4,colors[i]);}}
}
