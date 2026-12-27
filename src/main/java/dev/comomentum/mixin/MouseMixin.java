package dev.comomentum.mixin;
import net.minecraft.client.Mouse;
import net.minecraft.client.MinecraftClient;
import dev.comomentum.MomentumClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Mouse.class)
public class MouseMixin {
 @Inject(method="onMouseButton",at=@At("HEAD"),cancellable=true)
 private void button(long window,int button,int action,int mods,CallbackInfo ci){
 MinecraftClient c=MinecraftClient.getInstance();if(button!=0||action!=1||c.currentScreen!=null||c.player==null||c.options.hudHidden)return;
 var win=c.getWindow();Mouse m=(Mouse)(Object)this;
 if(MomentumClient.click(m.getX()*win.getScaledWidth()/win.getWidth(),m.getY()*win.getScaledHeight()/win.getHeight(),win.getScaledWidth(),win.getScaledHeight()))ci.cancel();
 }
}
