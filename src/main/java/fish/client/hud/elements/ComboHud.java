package fish.client.hud.elements;
import fish.client.hud.HudAnchor;
public final class ComboHud extends TextHud {
  private static int combo; private static long lastHit; private static long lastAttacked;
  public ComboHud(){ super("Combo","Hit combo counter (client-side)",false,HudAnchor.TOP_CENTER,0,56); }
  public static void onAttack(){ long now=System.currentTimeMillis(); if(now-lastHit<1500) combo++; else combo=1; lastHit=now; lastAttacked=now; }
  public static void onHurt(){ if(System.currentTimeMillis()-lastAttacked<2000) combo=0; }
  @Override protected String label(){ return "Combo"; }
  @Override protected String value(){ if(System.currentTimeMillis()-lastHit>3000) combo=0; return combo>0?combo+" hits":"-"; }
}