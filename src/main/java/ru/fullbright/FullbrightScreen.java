package ru.fullbright;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class FullbrightScreen extends Screen {
    private static final int PURPLE=0xFF9B5CFF, PANEL=0xF0181722, BUTTON=0xFF292536, ON=0xFF56318A;
    private static final String[] CATS={"Combat","Movement","Render","Player","Misc","Settings"};
    private int category=0, settingsPage=0, settingsModule=-1;

    public FullbrightScreen(){super(Text.literal("RasterHub"));}
    @Override public void render(DrawContext c,int mx,int my,float d){
        c.fill(0,0,width,height,0x99000000);
        int l=width/2-174,t=height/2-119,r=l+348,b=t+238;
        c.fill(l,t,r,b,PANEL); c.fill(l,t,r,t+2,PURPLE); c.fill(l,t+25,l+96,b,0xE0100F18);
        c.drawText(textRenderer,"RASTERHUB",l+12,t+10,0xFFFFFFFF,false);
        c.drawText(textRenderer,"1.21.11",r-48,t+10,0xFFAAA4B8,false);
        for(int i=0;i<CATS.length;i++){int yy=t+35+i*28;c.fill(l+7,yy-3,l+89,yy+18,category==i?ON:0x00000000);c.drawText(textRenderer,CATS[i],l+12,yy+3,category==i?0xFFFFFFFF:0xFFAAA4B8,false);}
        int x=l+108,y=t+39; c.drawText(textRenderer,CATS[category],x,y,PURPLE,false); y+=22;
        switch(category){
            case 0->{module(c,x,y,"KillAura",FullbrightClient.killAura,"Right-click for settings");module(c,x,y+39,"AimAssist",FullbrightClient.aimAssist,"Right-click for settings");module(c,x,y+78,"AutoMace",FullbrightClient.autoMace,"Auto jump + mace smash");}
            case 1->{module(c,x,y,"AutoSprint",FullbrightClient.autoSprint,"Sprint while moving forward");module(c,x,y+39,"Speed",FullbrightClient.speed,"Right-click for settings");module(c,x,y+78,"NoFall",FullbrightClient.noFall,"Right-click for settings");module(c,x,y+117,"CreativeFly",FullbrightClient.creativeFly,"Requires flight permission");}
            case 2->{module(c,x,y,"Fullbright",FullbrightClient.enabled,"Maximum world brightness");module(c,x,y+39,"ESP",FullbrightClient.esp,"Right-click for filters and range");module(c,x,y+78,"PlayerGlow",FullbrightClient.playerGlow,"Uses ESP outline renderer");}
            case 3->info(c,x,y,"InventoryMove is not implemented yet.");
            case 4->info(c,x,y,"More utility modules are planned.");
            case 5->drawSettings(c,x,y);
        }
        c.drawText(textRenderer,"LMB: toggle   RMB: settings   INSERT: close",l+12,b-17,0xFFAAA4B8,false);
    }
    private void module(DrawContext c,int x,int y,String n,boolean on,String desc){c.fill(x,y,x+222,y+34,on?ON:BUTTON);c.drawText(textRenderer,n,x+8,y+4,0xFFFFFFFF,false);c.drawText(textRenderer,on?"ON":"OFF",x+188,y+4,PURPLE,false);c.drawText(textRenderer,desc,x+8,y+18,0xFFAAA4B8,false);}
    private void info(DrawContext c,int x,int y,String s){c.drawText(textRenderer,s,x,y+8,0xFFAAA4B8,false);}
    private void setting(DrawContext c,int x,int y,String label,String value){c.fill(x,y,x+222,y+18,BUTTON);c.drawText(textRenderer,label,x+6,y+5,0xFFFFFFFF,false);c.drawText(textRenderer,value,x+140,y+5,PURPLE,false);}
    private String yes(boolean v){return v?"ON":"OFF";}

    private void drawSettings(DrawContext c,int x,int y){
        if(settingsModule>=0){drawModuleSettings(c,x,y);return;}
        if(settingsPage==0){
            setting(c,x,y,"Aura: players",yes(FullbrightClient.auraPlayers));setting(c,x,y+20,"Aura: animals",yes(FullbrightClient.auraAnimals));setting(c,x,y+40,"Aura: monsters",yes(FullbrightClient.auraHostile));
            setting(c,x,y+60,"Aura cooldown",FullbrightClient.auraCooldown+" ticks");setting(c,x,y+80,"Aura range",String.format("%.1f",FullbrightClient.auraRange));
            setting(c,x,y+100,"Aim strength",String.format("%.2f",FullbrightClient.aimStrength));setting(c,x,y+120,"Next page","click");
        }else{
            setting(c,x,y,"Speed multiplier",String.format("%.2f",FullbrightClient.speedMultiplier));setting(c,x,y+20,"NoFall threshold",String.format("%.1f",FullbrightClient.noFallThreshold));
            setting(c,x,y+40,"ESP: players",yes(FullbrightClient.espPlayers));setting(c,x,y+60,"ESP: animals",yes(FullbrightClient.espAnimals));setting(c,x,y+80,"ESP: monsters",yes(FullbrightClient.espHostile));
            setting(c,x,y+100,"ESP range",String.format("%.0f",FullbrightClient.espRange));setting(c,x,y+120,"Previous page","click");
        }
        c.drawText(textRenderer,"Click a row to change its value",x,y+145,0xFFAAA4B8,false);
    }
    private void drawModuleSettings(DrawContext c,int x,int y){
        c.drawText(textRenderer,"RMB settings: "+moduleName(settingsModule),x,y,0xFFFFFFFF,false);
        y+=20;
        switch(settingsModule){
            case 0->{setting(c,x,y,"Target players",yes(FullbrightClient.auraPlayers));setting(c,x,y+20,"Target animals",yes(FullbrightClient.auraAnimals));setting(c,x,y+40,"Target monsters",yes(FullbrightClient.auraHostile));setting(c,x,y+60,"Attack cooldown",FullbrightClient.auraCooldown+" ticks");setting(c,x,y+80,"Attack range",String.format("%.1f",FullbrightClient.auraRange));setting(c,x,y+100,"Aim strength",String.format("%.2f",FullbrightClient.aimStrength));}
            case 1->setting(c,x,y,"Aim strength",String.format("%.2f",FullbrightClient.aimStrength));
            case 2->{setting(c,x,y,"Target players",yes(FullbrightClient.auraPlayers));setting(c,x,y+20,"Target animals",yes(FullbrightClient.auraAnimals));setting(c,x,y+40,"Target monsters",yes(FullbrightClient.auraHostile));setting(c,x,y+60,"Mace range",String.format("%.1f",FullbrightClient.maceRange));setting(c,x,y+80,"Aim strength",String.format("%.2f",FullbrightClient.aimStrength));setting(c,x,y+100,"Smash fall height",String.format("%.1f",FullbrightClient.maceFallHeight));setting(c,x,y+120,"Attack cooldown",FullbrightClient.maceCooldown+" ticks");}
            case 3->setting(c,x,y,"Speed multiplier",String.format("%.2f",FullbrightClient.speedMultiplier));
            case 4->setting(c,x,y,"Fall threshold",String.format("%.1f",FullbrightClient.noFallThreshold));
            case 5->{setting(c,x,y,"ESP: players",yes(FullbrightClient.espPlayers));setting(c,x,y+20,"ESP: animals",yes(FullbrightClient.espAnimals));setting(c,x,y+40,"ESP: monsters",yes(FullbrightClient.espHostile));setting(c,x,y+60,"ESP range",String.format("%.0f",FullbrightClient.espRange));}
            default->info(c,x,y,"No adjustable options for this module.");
        }
        int backOffset = settingsModule==2 ? 140 : 120;
        setting(c,x,y+backOffset,"Back to all settings","click");
        c.drawText(textRenderer,"Left-click rows to change values",x,y+(settingsModule==2?165:145),0xFFAAA4B8,false);
    }
    private String moduleName(int id){return switch(id){case 0->"KillAura";case 1->"AimAssist";case 2->"AutoMace";case 3->"Speed";case 4->"NoFall";case 5->"ESP";default->"Module";};}

    @Override public boolean mouseClicked(Click click,boolean dbl){
        double mx=click.x(),my=click.y();int l=width/2-174,t=height/2-119,x=l+108,y=t+61;
        if(click.button()==1){
            for(int i=0;i<CATS.length;i++){int yy=t+35+i*28;if(mx>=l+7&&mx<=l+89&&my>=yy-3&&my<=yy+18){category=i;settingsModule=-1;return true;}}
            if(mx<x||mx>x+222)return super.mouseClicked(click,dbl);
            int row=(int)((my-y)/39);
            int id=-1;
            if(category==0&&row>=0&&row<3)id=row;
            else if(category==1&&row==1)id=3;
            else if(category==1&&row==2)id=4;
            else if(category==2&&row==1)id=5;
            if(id>=0&&my>=y+row*39&&my<=y+row*39+34){settingsModule=id;category=5;return true;}
            return super.mouseClicked(click,dbl);
        }
        if(click.button()!=0)return super.mouseClicked(click,dbl);
        for(int i=0;i<CATS.length;i++){int yy=t+35+i*28;if(mx>=l+7&&mx<=l+89&&my>=yy-3&&my<=yy+18){category=i;settingsModule=-1;return true;}}
        if(mx<x||mx>x+222)return super.mouseClicked(click,dbl);
        int row=(int)((my-y)/39);
        if(category==0&&row>=0&&row<3&&my<=y+row*39+34){if(row==0)FullbrightClient.toggleKillAura();else if(row==1)FullbrightClient.toggleAimAssist();else FullbrightClient.toggleAutoMace();return true;}
        if(category==1&&row>=0&&row<4&&my<=y+row*39+34){switch(row){case 0->FullbrightClient.toggleAutoSprint();case 1->FullbrightClient.toggleSpeed();case 2->FullbrightClient.toggleNoFall();case 3->FullbrightClient.toggleCreativeFly();}return true;}
        if(category==2){if(my>=y&&my<=y+34){FullbrightClient.toggleFullbright();return true;}if(my>=y+39&&my<=y+73){FullbrightClient.toggleEsp();return true;}if(my>=y+78&&my<=y+112){FullbrightClient.togglePlayerGlow();return true;}}
        if(category==5){int sy=t+61;if(settingsModule>=0){int sr=(int)((my-(sy+20))/20);if(my>=sy+20&&sr>=0&&sr<=(settingsModule==2?7:6)){applyModuleSetting(settingsModule,sr);return true;}return super.mouseClicked(click,dbl);}
            int sr=(int)((my-sy)/20);if(my<sy||sr<0||sr>6)return super.mouseClicked(click,dbl);
            if(settingsPage==0)switch(sr){case 0->FullbrightClient.auraPlayers=!FullbrightClient.auraPlayers;case 1->FullbrightClient.auraAnimals=!FullbrightClient.auraAnimals;case 2->FullbrightClient.auraHostile=!FullbrightClient.auraHostile;case 3->FullbrightClient.auraCooldown=FullbrightClient.auraCooldown>=40?1:FullbrightClient.auraCooldown+1;case 4->FullbrightClient.auraRange=FullbrightClient.auraRange>=6?2:FullbrightClient.auraRange+0.5;case 5->FullbrightClient.aimStrength=FullbrightClient.aimStrength>=0.9F?0.1F:FullbrightClient.aimStrength+0.1F;case 6->settingsPage=1;}
            else switch(sr){case 0->FullbrightClient.speedMultiplier=FullbrightClient.speedMultiplier>=2.0?1.05:FullbrightClient.speedMultiplier+0.1;case 1->FullbrightClient.noFallThreshold=FullbrightClient.noFallThreshold>=5?0.5F:FullbrightClient.noFallThreshold+0.5F;case 2->FullbrightClient.espPlayers=!FullbrightClient.espPlayers;case 3->FullbrightClient.espAnimals=!FullbrightClient.espAnimals;case 4->FullbrightClient.espHostile=!FullbrightClient.espHostile;case 5->FullbrightClient.espRange=FullbrightClient.espRange>=128?16:FullbrightClient.espRange+16;case 6->settingsPage=0;}
            return true;
        }
        return super.mouseClicked(click,dbl);
    }
    private void applyModuleSetting(int id,int row){
        switch(id){
            case 0->{switch(row){case 0->FullbrightClient.auraPlayers=!FullbrightClient.auraPlayers;case 1->FullbrightClient.auraAnimals=!FullbrightClient.auraAnimals;case 2->FullbrightClient.auraHostile=!FullbrightClient.auraHostile;case 3->FullbrightClient.auraCooldown=FullbrightClient.auraCooldown>=40?1:FullbrightClient.auraCooldown+1;case 4->FullbrightClient.auraRange=FullbrightClient.auraRange>=6?2:FullbrightClient.auraRange+0.5;case 5->FullbrightClient.aimStrength=FullbrightClient.aimStrength>=0.9F?0.1F:FullbrightClient.aimStrength+0.1F;case 6->settingsModule=-1;}}
            case 1-> {if(row==0)FullbrightClient.aimStrength=FullbrightClient.aimStrength>=0.9F?0.1F:FullbrightClient.aimStrength+0.1F;if(row==6)settingsModule=-1;}
            case 2->{switch(row){case 0->FullbrightClient.auraPlayers=!FullbrightClient.auraPlayers;case 1->FullbrightClient.auraAnimals=!FullbrightClient.auraAnimals;case 2->FullbrightClient.auraHostile=!FullbrightClient.auraHostile;case 3->FullbrightClient.maceRange=FullbrightClient.maceRange>=8?3:FullbrightClient.maceRange+0.5;case 4->FullbrightClient.aimStrength=FullbrightClient.aimStrength>=0.9F?0.1F:FullbrightClient.aimStrength+0.1F;case 5->FullbrightClient.maceFallHeight=FullbrightClient.maceFallHeight>=3.5F?1.5F:FullbrightClient.maceFallHeight+0.5F;case 6->FullbrightClient.maceCooldown=FullbrightClient.maceCooldown>=40?1:FullbrightClient.maceCooldown+1;case 7->settingsModule=-1;}}
            case 3->{if(row==0)FullbrightClient.speedMultiplier=FullbrightClient.speedMultiplier>=2.0?1.05:FullbrightClient.speedMultiplier+0.1;if(row==6)settingsModule=-1;}
            case 4->{if(row==0)FullbrightClient.noFallThreshold=FullbrightClient.noFallThreshold>=5?0.5F:FullbrightClient.noFallThreshold+0.5F;if(row==6)settingsModule=-1;}
            case 5->{switch(row){case 0->FullbrightClient.espPlayers=!FullbrightClient.espPlayers;case 1->FullbrightClient.espAnimals=!FullbrightClient.espAnimals;case 2->FullbrightClient.espHostile=!FullbrightClient.espHostile;case 3->FullbrightClient.espRange=FullbrightClient.espRange>=128?16:FullbrightClient.espRange+16;case 6->settingsModule=-1;}}
        }
    }
    @Override public boolean shouldPause(){return false;}
}
