package ru.fullbright;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class FullbrightScreen extends Screen {
    private static final int PURPLE=0xFF9B5CFF, PANEL=0xF0181722, BUTTON=0xFF292536, ON=0xFF56318A;
    private static final String[] CATS={"Combat","Movement","Render","Player","Misc","Settings"};
    private int category=0, settingsPage=0;

    public FullbrightScreen(){super(Text.literal("RasterHub"));}
    @Override public void render(DrawContext c,int mx,int my,float d){
        c.fill(0,0,width,height,0x99000000);
        int l=width/2-174,t=height/2-119,r=l+348,b=t+238;
        c.fill(l,t,r,b,PANEL); c.fill(l,t,r,t+2,PURPLE); c.fill(l,t+25,l+96,b,0xE0100F18);
        c.drawText(textRenderer,"RASTERHUB",l+12,t+10,0xFFFFFFFF,false);
        c.drawText(textRenderer,"1.21.11",r-48,t+10,0xFFAAA4B8,false);
        for(int i=0;i<CATS.length;i++){int yy=t+35+i*28; c.fill(l+7,yy-3,l+89,yy+18,category==i?ON:0x00000000);c.drawText(textRenderer,CATS[i],l+12,yy+3,category==i?0xFFFFFFFF:0xFFAAA4B8,false);}
        int x=l+108,y=t+39; c.drawText(textRenderer,CATS[category],x,y,PURPLE,false); y+=22;
        switch(category){
            case 0->{module(c,x,y,"KillAura",FullbrightClient.killAura,"Attack selected target types");module(c,x,y+39,"AimAssist",FullbrightClient.aimAssist,"Aim smoothing adjustable in Settings");}
            case 1->{module(c,x,y,"AutoSprint",FullbrightClient.autoSprint,"Sprint while moving forward");module(c,x,y+39,"Speed",FullbrightClient.speed,"Multiplier adjustable in Settings");module(c,x,y+78,"NoFall",FullbrightClient.noFall,"Threshold adjustable in Settings");module(c,x,y+117,"CreativeFly",FullbrightClient.creativeFly,"Requires flight permission");}
            case 2->{module(c,x,y,"Fullbright",FullbrightClient.enabled,"Maximum world brightness");module(c,x,y+39,"ESP",FullbrightClient.esp,"Entity outlines; filters in Settings");module(c,x,y+78,"PlayerGlow",FullbrightClient.playerGlow,"Highlight entities");}
            case 3->info(c,x,y,"InventoryMove is not implemented yet.");
            case 4->info(c,x,y,"More utility modules are planned.");
            case 5->drawSettings(c,x,y);
        }
        c.drawText(textRenderer,"INSERT - close",l+12,b-17,0xFFAAA4B8,false);
    }
    private void module(DrawContext c,int x,int y,String n,boolean on,String desc){c.fill(x,y,x+222,y+34,on?ON:BUTTON);c.drawText(textRenderer,n,x+8,y+4,0xFFFFFFFF,false);c.drawText(textRenderer,on?"ON":"OFF",x+188,y+4,PURPLE,false);c.drawText(textRenderer,desc,x+8,y+18,0xFFAAA4B8,false);}
    private void info(DrawContext c,int x,int y,String s){c.drawText(textRenderer,s,x,y+8,0xFFAAA4B8,false);}
    private void setting(DrawContext c,int x,int y,String label,String value){c.fill(x,y,x+222,y+18,BUTTON);c.drawText(textRenderer,label,x+6,y+5,0xFFFFFFFF,false);c.drawText(textRenderer,value,x+130,y+5,PURPLE,false);}
    private void drawSettings(DrawContext c,int x,int y){
        if(settingsPage==0){
            setting(c,x,y,"Aura: players",yes(FullbrightClient.auraPlayers));setting(c,x,y+20,"Aura: animals",yes(FullbrightClient.auraAnimals));setting(c,x,y+40,"Aura: monsters",yes(FullbrightClient.auraHostile));
            setting(c,x,y+60,"Aura cooldown",FullbrightClient.auraCooldown+" ticks");setting(c,x,y+80,"Aura range",String.format("%.1f",FullbrightClient.auraRange));
            setting(c,x,y+100,"Aim strength",String.format("%.2f",FullbrightClient.aimStrength));setting(c,x,y+120,"Next settings page","click");
        }else{
            setting(c,x,y,"Speed multiplier",String.format("%.2f",FullbrightClient.speedMultiplier));setting(c,x,y+20,"NoFall threshold",String.format("%.1f",FullbrightClient.noFallThreshold));
            setting(c,x,y+40,"ESP: players",yes(FullbrightClient.espPlayers));setting(c,x,y+60,"ESP: animals",yes(FullbrightClient.espAnimals));setting(c,x,y+80,"ESP: monsters",yes(FullbrightClient.espHostile));
            setting(c,x,y+100,"ESP range",String.format("%.0f",FullbrightClient.espRange));setting(c,x,y+120,"Previous page","click");
        }
        c.drawText(textRenderer,"Click a row to change its value",x,y+145,0xFFAAA4B8,false);
    }
    private String yes(boolean v){return v?"ON":"OFF";}
    @Override public boolean mouseClicked(Click click,boolean dbl){
        if(click.button()!=0)return super.mouseClicked(click,dbl);
        double mx=click.x(),my=click.y();int l=width/2-174,t=height/2-119;
        for(int i=0;i<CATS.length;i++){int yy=t+35+i*28;if(mx>=l+7&&mx<=l+89&&my>=yy-3&&my<=yy+18){category=i;return true;}}
        int x=l+108,y=t+61;if(mx<x||mx>x+222)return super.mouseClicked(click,dbl);
        int row=(int)((my-y)/39);
        if(category==0&&row>=0&&row<2&&my<=y+row*39+34){if(row==0)FullbrightClient.toggleKillAura();else FullbrightClient.toggleAimAssist();return true;}
        if(category==1&&row>=0&&row<4&&my<=y+row*39+34){switch(row){case 0->FullbrightClient.toggleAutoSprint();case 1->FullbrightClient.toggleSpeed();case 2->FullbrightClient.toggleNoFall();case 3->FullbrightClient.toggleCreativeFly();}return true;}
        if(category==2){if(my>=y&&my<=y+34){FullbrightClient.toggleFullbright();return true;}if(my>=y+39&&my<=y+73){FullbrightClient.toggleEsp();return true;}if(my>=y+78&&my<=y+112){FullbrightClient.togglePlayerGlow();return true;}}
        if(category==5){int sy=t+61;int sr=(int)((my-sy)/20);if(my<sy||sr<0||sr>6)return super.mouseClicked(click,dbl);
            if(settingsPage==0)switch(sr){case 0->FullbrightClient.auraPlayers=!FullbrightClient.auraPlayers;case 1->FullbrightClient.auraAnimals=!FullbrightClient.auraAnimals;case 2->FullbrightClient.auraHostile=!FullbrightClient.auraHostile;case 3->FullbrightClient.auraCooldown=FullbrightClient.auraCooldown>=40?1:FullbrightClient.auraCooldown+1;case 4->FullbrightClient.auraRange=FullbrightClient.auraRange>=6?2:FullbrightClient.auraRange+0.5;case 5->FullbrightClient.aimStrength=FullbrightClient.aimStrength>=0.9F?0.1F:FullbrightClient.aimStrength+0.1F;case 6->settingsPage=1;}
            else switch(sr){case 0->FullbrightClient.speedMultiplier=FullbrightClient.speedMultiplier>=2.0?1.05:FullbrightClient.speedMultiplier+0.1;case 1->FullbrightClient.noFallThreshold=FullbrightClient.noFallThreshold>=5?0.5F:FullbrightClient.noFallThreshold+0.5F;case 2->FullbrightClient.espPlayers=!FullbrightClient.espPlayers;case 3->FullbrightClient.espAnimals=!FullbrightClient.espAnimals;case 4->FullbrightClient.espHostile=!FullbrightClient.espHostile;case 5->FullbrightClient.espRange=FullbrightClient.espRange>=128?16:FullbrightClient.espRange+16;case 6->settingsPage=0;}
            return true;
        }
        return super.mouseClicked(click,dbl);
    }
    @Override public boolean shouldPause(){return false;}
}
