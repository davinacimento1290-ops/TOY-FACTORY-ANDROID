package com.toyfactory.android;

import android.os.SystemClock;

/**
 * Opening chapter state machine: Doctor transmission, Prototype pursuit,
 * three one-touch environmental delays, then the Giblet encounter.
 * All dialogue is subtitle-only. No borrowed character assets are required.
 */
final class FactoryStory {
    private long startedAt=SystemClock.elapsedRealtime();
    private long lastTick=startedAt;
    private long eventUntil=0L;
    private String event="";
    private float chaseDistance=17f;
    private int completedDelays=0;
    private boolean chaseStarted=false;
    private boolean gibletFound=false;
    private boolean nearCatchWarned=false;
    private long gibletFoundAt=0L;

    private static final float[] DELAY_X={13f,-13f,13f};
    private static final float[] DELAY_Z={-280f,-372f,-468f};
    private static final String[] DELAY_NAMES={
            "DESVIO FERROVIÁRIO","FREIO DA ESTEIRA","PORTÃO DE CARGA"
    };

    void update(float playerDx,float playerDz,float playerZ,boolean exitOpened) {
        long now=SystemClock.elapsedRealtime();
        float dt=Math.min(.05f,Math.max(0f,(now-lastTick)/1000f));
        lastTick=now;
        long elapsed=(now-startedAt)/1000L;
        if(elapsed>=16L)chaseStarted=true;
        if(chaseStarted&&!gibletFound){
            float playerSpeed=(float)Math.sqrt(playerDx*playerDx+playerDz*playerDz)/Math.max(dt,.001f);
            float enemySpeed=Math.min(4.3f,2.5f+Math.max(0f,elapsed-27L)*.025f);
            chaseDistance-= (enemySpeed-playerSpeed)*dt;
            if(chaseDistance<3.4f){
                chaseDistance=3.4f;
                if(!nearCatchWarned){
                    show("O PROTOTYPE ESTÁ MUITO PERTO! USE O AMBIENTE PARA GANHAR TEMPO.");
                    nearCatchWarned=true;
                }
            }
            if(chaseDistance>25f)chaseDistance=25f;
        }
        if(!gibletFound&&completedDelays>=3&&playerZ<=-535f){
            gibletFound=true;
            gibletFoundAt=now;
            show("GIBLET: Por aqui! Rápido, antes que ele alcance você!");
        }
    }

    boolean interact(float x,float z) {
        if(!chaseStarted||gibletFound)return false;
        if(completedDelays>=DELAY_Z.length)return false;
        float target=DELAY_Z[completedDelays];
        float dx=x-DELAY_X[completedDelays],dz=z-target;
        if(dx*dx+dz*dz>8.0f*8.0f){
            return false;
        }
        String name=DELAY_NAMES[completedDelays];
        completedDelays++;
        chaseDistance=Math.min(25f,chaseDistance+13.5f);
        nearCatchWarned=false;
        show(name+" ACIONADO — O PROTOTYPE FOI ATRASADO!");
        return true;
    }

    boolean canEnterGibletZone(float z) {
        if(z>-284f)return true;
        if(completedDelays<1)return false;
        if(z>-378f)return true;
        if(completedDelays<2)return false;
        if(z>-474f)return true;
        if(completedDelays<3)return false;
        return true;
    }

    void reset(){startedAt=SystemClock.elapsedRealtime();lastTick=startedAt;eventUntil=0L;event="";chaseDistance=17f;completedDelays=0;chaseStarted=false;gibletFound=false;nearCatchWarned=false;gibletFoundAt=0L;}

    boolean isChaseStarted(){return chaseStarted;}
    boolean isCutsceneActive(){long now=SystemClock.elapsedRealtime(),t=now-startedAt;return (!gibletFound&&t<16000L)||(gibletFound&&now-gibletFoundAt<3200L);}
    boolean isDoctorVisible(){return !gibletFound&&(SystemClock.elapsedRealtime()-startedAt)<8200L;}
    boolean isDoctorSignalLost(){long t=SystemClock.elapsedRealtime()-startedAt;return !gibletFound&&t>=8200L&&t<16000L;}
    boolean isPrototypeRevealVisible(){long t=SystemClock.elapsedRealtime()-startedAt;return !gibletFound&&t>=9800L&&t<16000L;}
    boolean isPrototypeVisible(){return !gibletFound&&((SystemClock.elapsedRealtime()-startedAt)>=9800L);}
    float getCameraYaw(float base){float t=(SystemClock.elapsedRealtime()-startedAt)/1000f;if(t<8.2f)return base;float a=Math.min(1f,Math.max(0f,(t-8.2f)/2.1f));a=a*a*(3f-2f*a);if(t>14.7f){float back=Math.min(1f,(t-14.7f)/1.3f);back=back*back*(3f-2f*back);a*=1f-back;}return base+1.12f*a;}
    float getCameraPitch(float base){float t=(SystemClock.elapsedRealtime()-startedAt)/1000f;if(t<8.2f)return base;float a=Math.min(1f,Math.max(0f,(t-8.2f)/2.1f));a=a*a*(3f-2f*a);if(t>14.7f){float back=Math.min(1f,(t-14.7f)/1.3f);back=back*back*(3f-2f*back);a*=1f-back;}return base-.035f*a;}
    float getRevealPrototypeX(float playerX){return playerX+4.6f;}
    float getRevealPrototypeZ(float playerZ){return playerZ-2.7f;}
    boolean isGibletFound(){return gibletFound;}
    int getCompletedDelays(){return completedDelays;}
    float getPrototypeZ(float playerZ){return playerZ+chaseDistance;}
    float getChaseDistance(){return chaseDistance;}

    String getSubtitle(){
        long t=(SystemClock.elapsedRealtime()-startedAt)/1000L;
        if(t<3)return "VOCÊ: Doutor? Onde eu estou?";
        if(t<6.5f)return "THE DOCTOR: Você está na ala médica. Escute com atenção.";
        if(t<8.2f)return "VOCÊ: Doutor...? Você ainda está aí?";
        if(t<12.5f)return "THE PROTOTYPE: Eu te salvei...";
        if(t<16f)return "THE PROTOTYPE: ...para você virar um brinquedo. Só que você me desobedeceu.";
        if(SystemClock.elapsedRealtime()<eventUntil)return event;
        if(gibletFound)return "GIBLET: Eu sei uma passagem. Venha comigo!";
        return "";
    }

    String getObjective(float playerZ){
        long t=(SystemClock.elapsedRealtime()-startedAt)/1000L;
        if(t>=2&&t<6)return "OBSERVE A TRANSMISSÃO";
        if(t>=16L&&!chaseStarted)return "FUJA PELO CORREDOR";
        if(chaseStarted&&!gibletFound){
            if(completedDelays==0&&playerZ>-278f)return "FUJA — PROCURE O DESVIO FERROVIÁRIO";
            if(completedDelays==1&&playerZ>-372f)return "ALCANCE O FREIO DA ESTEIRA";
            if(completedDelays==2&&playerZ>-468f)return "ATIVE O PORTÃO DE CARGA";
            if(completedDelays>=3)return "ENCONTRE GIBLET";
        }
        if(gibletFound)return "SIGA GIBLET PARA FORA DO SETOR";
        return "";
    }

    String getInteractionHint(float x,float z){
        if(!chaseStarted||gibletFound||completedDelays>=3)return "";
        float dx=x-DELAY_X[completedDelays],dz=z-DELAY_Z[completedDelays];if(dx*dx+dz*dz<11f*11f)
            return "TOQUE INTERAGIR: "+DELAY_NAMES[completedDelays];
        return "";
    }

    private void show(String text){event=text;eventUntil=SystemClock.elapsedRealtime()+4200L;}
}
