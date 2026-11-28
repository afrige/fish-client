package fish.client.modules.player;
import fish.client.core.Category; import fish.client.core.Module; import fish.client.event.Events; import fish.client.settings.NumberSetting;
public final class AutoSneakEdge extends Module {
    public final NumberSetting distance = add(new NumberSetting("Distance","Edge distance to sneak",0.25,0.05,1.0,0.05,"b"));
    public AutoSneakEdge(){ super("Edge Sneak","Sneaks near block edges (client-side)",Category.PLAYER); listen(Events.Tick.class,e->tick()); }
    @Override protected void onDisable(){ if(mc.options!=null) mc.options.keyShift.setDown(false); }
    private void tick(){ if(mc.player==null||mc.level==null||mc.options==null) return; if(!mc.player.onGround()){ mc.options.keyShift.setDown(false); return; }
        double d=distance.get(); boolean edge=false;
        for(int dx=-1;dx<=1;dx++) for(int dz=-1;dz<=1;dz++){ if(dx==0&&dz==0) continue; double nx=mc.player.getX()+dx*d; double nz=mc.player.getZ()+dz*d; var pos=net.minecraft.core.BlockPos.containing(nx, mc.player.getY()-0.1, nz); if(mc.level.getBlockState(pos).isAir()) edge=true; }
        mc.options.keyShift.setDown(edge);
    }
}
