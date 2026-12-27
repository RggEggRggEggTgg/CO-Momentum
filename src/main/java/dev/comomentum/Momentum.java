package dev.comomentum;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import java.util.*;

public class Momentum implements ModInitializer {
 public static final Identifier ACTION = new Identifier("comomentum","action");
 private static final Map<UUID, State> states = new HashMap<>();
 private static class State { int stamina=100, cooldown=0, guard=0, hits=0, combo=0, slam=0; }
 private static State state(PlayerEntity p){ return states.computeIfAbsent(p.getUuid(), k->new State()); }
 public void onInitialize(){
  ServerTickEvents.END_SERVER_TICK.register(server -> {
   if(server.getTicks()%20==0){
    for(ServerPlayerEntity p:server.getPlayerManager().getPlayerList()){
     if(p.isSpectator()||!p.isAlive())continue;
     ServerWorld w=p.getServerWorld();
     for(net.minecraft.entity.mob.HostileEntity mob:w.getEntitiesByClass(net.minecraft.entity.mob.HostileEntity.class,p.getBoundingBox().expand(12),m->m.getTarget()==p && m.isAlive())){
      if(mob instanceof net.minecraft.entity.mob.ZombieEntity && mob.isOnGround() && mob.squaredDistanceTo(p)>4 && mob.squaredDistanceTo(p)<16 && mob.canSee(p)){
       Vec3d v=p.getPos().subtract(mob.getPos());v=new Vec3d(v.x,0,v.z).normalize();
       mob.addVelocity(v.x*.22,.16,v.z*.22);
       w.spawnParticles(ParticleTypes.CLOUD,mob.getX(),mob.getY()+.1,mob.getZ(),4,.2,.05,.2,.01);
      }
      if(mob instanceof net.minecraft.entity.mob.SpiderEntity && mob.isOnGround() && mob.squaredDistanceTo(p)<25 && mob.squaredDistanceTo(p)>6 && mob.canSee(p)){
       Vec3d v=p.getPos().subtract(mob.getPos());v=new Vec3d(v.x,0,v.z).normalize();
       mob.addVelocity(v.x*.28,.25,v.z*.28);
      }
     }
    }
   }
   for(ServerPlayerEntity p:server.getPlayerManager().getPlayerList()){
    State s=state(p); if(s.cooldown>0)s.cooldown--; if(s.guard>0)s.guard--; if(s.combo>0)s.combo--; else s.hits=0;
    if(s.stamina<100 && p.age%3==0)s.stamina++;
    if(s.slam>0){s.slam--; if(p.isOnGround()){s.slam=0; shock(p);} }
    if(p.age%5==0) sync(p,s);
   }
  });
  net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((h,server)->states.remove(h.player.getUuid()));
  ServerPlayNetworking.registerGlobalReceiver(ACTION,(server,p,h,buf,response)->{
   int a=buf.readVarInt(); server.execute(()->action(p,a));
  });
  AttackEntityCallback.EVENT.register((player,world,hand,target,hit)->{
   if(world.isClient || !(player instanceof ServerPlayerEntity p) || !(target instanceof LivingEntity t))return ActionResult.PASS;
   State s=state(p); ItemStack stack=p.getMainHandStack();
   if(stack.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem || stack.getItem() instanceof TridentItem){
    if(p.getAttackCooldownProgress(0.5f)<0.8f)return ActionResult.PASS;
    s.hits++; s.combo=35;
    fx(p.getServerWorld(),t.getPos().add(0,t.getHeight()*0.6,0),false);
    if(s.hits>=3){s.hits=0; t.takeKnockback(0.45,p.getX()-t.getX(),p.getZ()-t.getZ()); fx(p.getServerWorld(),t.getPos().add(0,0.7,0),true);}
   }
   return ActionResult.PASS;
  });
  net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity,source,amount)->{
   if(entity instanceof ServerPlayerEntity p){State s=state(p);
    if(s.guard>0 && source.getAttacker() instanceof LivingEntity attacker && attacker!=p){
     s.guard=0; p.getServerWorld().playSound(null,p.getBlockPos(),Sounds.PARRY,SoundCategory.PLAYERS,1,1); attacker.takeKnockback(0.7,p.getX()-attacker.getX(),p.getZ()-attacker.getZ());
     fx(p.getServerWorld(),p.getPos().add(0,1,0),true); return false;
    }
   } return true;
  });
 }
 static void sync(ServerPlayerEntity p,State s){
  var b=net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create(); b.writeVarInt(s.stamina); b.writeVarInt(s.hits); b.writeVarInt(s.cooldown);
  ServerPlayNetworking.send(p,new Identifier("comomentum","stamina"),b);
 }
 static void action(ServerPlayerEntity p,int a){
  State s=state(p); if(!p.isAlive() || p.isSpectator() || p.hasVehicle() || s.cooldown>0)return;
  int cost=switch(a){case 0->20;case 1->25;case 2->30;case 3->15;default->999;};
  if(s.stamina<cost)return;
  if(a==2 && p.isOnGround())return;
  s.stamina-=cost;s.cooldown=12;
  if(a==0||a==1)p.getServerWorld().playSound(null,p.getBlockPos(),Sounds.DASH,SoundCategory.PLAYERS,0.8f,1);
  Vec3d look=p.getRotationVec(1); Vec3d dir=new Vec3d(look.x,0,look.z).normalize();
  if(a==0 || a==1){
   double speed=a==0?0.75:1.05;
   p.addVelocity(dir.x*speed,0.08,dir.z*speed); p.velocityModified=true;
   fx(p.getServerWorld(),p.getPos().add(0,0.5,0),a==1);
  } else if(a==2){s.slam=60;p.setVelocity(0,-1.2,0);p.velocityModified=true;}
  else if(a==3){s.guard=7; p.getServerWorld().playSound(null,p.getBlockPos(),SoundEvents.ITEM_SHIELD_BLOCK,SoundCategory.PLAYERS,0.8f,1.5f);}
  sync(p,s);
 }
 static void shock(ServerPlayerEntity p){
  ServerWorld w=p.getServerWorld(); fx(w,p.getPos().add(0,0.15,0),true);
  for(LivingEntity e:w.getEntitiesByClass(LivingEntity.class,p.getBoundingBox().expand(3,1,3),e->e!=p && e.isAlive() && !(e instanceof PlayerEntity q && p.isTeammate(q)))){
   if(e.squaredDistanceTo(p)<=9){e.damage(w.getDamageSources().playerAttack(p),3);e.takeKnockback(0.7,p.getX()-e.getX(),p.getZ()-e.getZ());}
  }
 }
 static void fx(ServerWorld w,Vec3d pos,boolean heavy){
  w.playSound(null,BlockPos.ofFloored(pos),Sounds.IMPACT,SoundCategory.PLAYERS,0.75f,heavy?0.8f:1.25f);
  w.spawnParticles(ParticleTypes.CRIT,pos.x,pos.y,pos.z,heavy?28:9,0.35,0.3,0.35,0.15);
  w.spawnParticles(ParticleTypes.SWEEP_ATTACK,pos.x,pos.y,pos.z,heavy?3:1,0.25,0.15,0.25,0);
  if(heavy) for(int i=0;i<24;i++){double a=i*Math.PI/12;w.spawnParticles(ParticleTypes.CLOUD,pos.x+Math.cos(a)*1.2,pos.y,pos.z+Math.sin(a)*1.2,1,0,0,0,0.02);}
  w.playSound(null,BlockPos.ofFloored(pos),heavy?SoundEvents.ENTITY_PLAYER_ATTACK_STRONG:SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,SoundCategory.PLAYERS,0.8f,heavy?0.8f:1.2f);
 }
}
