package dev.comomentum.mixin;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import dev.comomentum.MomentumClient;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PlayerEntityModel.class)
public class PlayerModelMixin {
 @Inject(method="setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V",at=@At("TAIL"),require=0)
 private void pose(LivingEntity e,float a,float b,float c,float d,float f,CallbackInfo ci){
 if(e!=MinecraftClient.getInstance().player||MomentumClient.animTicks<=0)return;
 PlayerEntityModel<?> m=(PlayerEntityModel<?>)(Object)this;float t=MomentumClient.animTicks/8f;
 if(MomentumClient.anim==0||MomentumClient.anim==1){m.rightArm.pitch-=0.8f*t;m.leftArm.pitch-=0.8f*t;m.body.pitch+=0.3f*t;}
 if(MomentumClient.anim==2){m.rightArm.pitch-=2f*t;m.leftArm.pitch-=1.4f*t;}
 if(MomentumClient.anim==3){m.leftArm.pitch-=1.4f*t;m.leftArm.yaw+=0.4f*t;}
 }
}
