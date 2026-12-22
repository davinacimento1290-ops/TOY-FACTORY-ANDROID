package com.toyfactory.android;

import android.os.SystemClock;

/**
 * Campaign progression controller. Coordinates the opening Prototype encounter,
 * school discovery, first GrabPack, Huggy door panels and elevator escape.
 * All timing uses monotonic elapsed realtime.
 */
final class FactoryStory {
    private enum Phase {
        MEDICAL_INTRO, PROTOTYPE_CHASE, SCHOOL_APPROACH, SCHOOL_SEARCH,
        FIRST_GRABPACK, HUGGY_CHASE, PANEL_ONE_WAIT, PANEL_TWO_APPROACH,
        ELEVATOR_APPROACH, ELEVATOR_PANEL_WAIT, HUGGY_RETURN,
        POWER_FAILURE, DERAIL, BLACKOUT, TITLE, WAKE, SECOND_GRABPACK,
        CONTINUE
    }

    private Phase phase = Phase.MEDICAL_INTRO;
    private long startedAt = SystemClock.elapsedRealtime();
    private long phaseAt = startedAt;
    private long lastTick = startedAt;
    private long eventUntil;
    private String event = "";
    private float prototypeDistance = 17f;
    private float huggyDistance = 19f;
    private int completedDelays;
    private boolean nearCatchWarned;
    private boolean firstPack;
    private boolean secondPack;
    private boolean wakeRelocated;
    private boolean inRecoveryWing;
    private boolean panelOne;
    private boolean panelTwo;
    private long panelUnlockAt;
    private int requiredHand = 0; // yellow receiver module
    private static final float[] DELAY_X={13f,-13f,13f};
    private static final float[] DELAY_Z={-280f,-372f,-468f};
    private static final String[] DELAY_NAMES={"DESVIO FERROVIÁRIO","FREIO DA ESTEIRA","PORTÃO DE CARGA"};

    void update(float dx,float dz,float playerZ,boolean ignored) {
        long now=SystemClock.elapsedRealtime();
        float dt=Math.min(.05f,Math.max(0f,(now-lastTick)/1000f));
        lastTick=now;
        long elapsed=(now-startedAt)/1000L;
        if(phase==Phase.MEDICAL_INTRO && elapsed>=16L) change(Phase.PROTOTYPE_CHASE,"O PROTÓTIPO ESTÁ VINDO! FUJA DA ALA MÉDICA.");
        if(phase==Phase.PROTOTYPE_CHASE){
            float speed=(float)Math.sqrt(dx*dx+dz*dz)/Math.max(dt,.001f);
            prototypeDistance=clamp(prototypeDistance-(3.65f-speed)*dt,3.4f,25f);
            if(playerZ<=-535f) change(Phase.SCHOOL_APPROACH,"VOCÊ CHEGOU AO COMPLEXO ESCOLAR. PROCURE UMA SAÍDA.");
        }
        if(phase==Phase.HUGGY_CHASE){
            float speed=(float)Math.sqrt(dx*dx+dz*dz)/Math.max(dt,.001f);
            huggyDistance=clamp(huggyDistance-(4.05f-speed)*dt,3.2f,28f);
            if(playerZ<=-590f && !panelOne) change(Phase.PANEL_ONE_WAIT,"PAINEL DE MÃO: USE A MÃO AMARELA E AGUARDE A TRAVA.");
        }
        if(phase==Phase.PANEL_ONE_WAIT && panelUnlockAt>0L && now>=panelUnlockAt){
            panelOne=true;panelUnlockAt=0L;change(Phase.PANEL_TWO_APPROACH,"PORTA LIBERADA! CORRA PARA O ELEVADOR.");
        }
        if(phase==Phase.PANEL_TWO_APPROACH && playerZ<=-615f) change(Phase.ELEVATOR_APPROACH,"ENTRE NO ELEVADOR!");
        if(phase==Phase.ELEVATOR_APPROACH && playerZ<=-640f) change(Phase.ELEVATOR_PANEL_WAIT,"PAINEL INTERNO: CONECTE A MÃO AMARELA.");
        if(phase==Phase.ELEVATOR_PANEL_WAIT && panelUnlockAt>0L && now>=panelUnlockAt){
            panelTwo=true;panelUnlockAt=0L;change(Phase.HUGGY_RETURN,"ALERTA: MOVIMENTO DETECTADO NO ELEVADOR!");
        }
        if(phase==Phase.HUGGY_RETURN && now-phaseAt>=2200L) change(Phase.POWER_FAILURE,"SINAL ELÉTRICO INTERROMPIDO — GRABPACK DESATIVADO.");
        if(phase==Phase.POWER_FAILURE && now-phaseAt>=1800L) change(Phase.DERAIL,"FALHA NO ELEVADOR!");
        if(phase==Phase.DERAIL && now-phaseAt>=2400L) change(Phase.BLACKOUT,"");
        if(phase==Phase.BLACKOUT && now-phaseAt>=900L) change(Phase.TITLE,"");
        if(phase==Phase.TITLE && now-phaseAt>=2600L) change(Phase.WAKE,"ENCONTRE OUTRO GRABPACK");
        if(phase==Phase.WAKE && playerZ<=-720f) change(Phase.SECOND_GRABPACK,"ENCONTRE OUTRO GRABPACK");
        // The second pack is collected only through the explicit interaction, never by crossing a coordinate.
    }

    boolean interact(float x,float z) {
        if(phase==Phase.SCHOOL_APPROACH||phase==Phase.SCHOOL_SEARCH){
            if(z<-535f&&z>-570f&&Math.abs(x)<7f){
                float packDx=x,packDz=z+557f;
                if(packDx*packDx+packDz*packDz<4.5f*4.5f){
                    firstPack=true;
                    change(Phase.HUGGY_CHASE,"GRABPACK ENCONTRADO! UM SOM ECOA PELO CORREDOR...");
                }else{
                    change(Phase.SCHOOL_SEARCH,"A ESCOLA ESTÁ ABANDONADA. INVESTIGUE A SALA DE EQUIPAMENTOS.");
                }
                return true;
            }
        }
        if(phase==Phase.SECOND_GRABPACK||phase==Phase.WAKE){
            if(z<-718f&&z>-748f&&Math.abs(x)<7f){secondPack=true;change(Phase.CONTINUE,"SEGUNDO GRABPACK EQUIPADO.");return true;}
        }
        if(phase==Phase.PROTOTYPE_CHASE && completedDelays<3){
            int n=completedDelays;float ax=x-DELAY_X[n],az=z-DELAY_Z[n];
            if(ax*ax+az*az<=64f){completedDelays++;prototypeDistance=Math.min(25f,prototypeDistance+12f);show(DELAY_NAMES[n]+" ACIONADO — O PROTÓTIPO FOI ATRASADO.");return true;}
        }
        return false;
    }

    boolean firePanel(int toolId,float x,float z) {
        if(toolId!=requiredHand){show("MÃO INCORRETA. O RECEPTOR INDICA A MÃO AMARELA.");return false;}
        long now=SystemClock.elapsedRealtime();
        if(phase==Phase.PANEL_ONE_WAIT && !panelOne && z<=-585f && z>-610f){
            panelUnlockAt=now+2000L;show("MÃO CONECTADA — DESTRAVANDO... 2 SEGUNDOS.");return true;
        }
        if(phase==Phase.ELEVATOR_PANEL_WAIT && !panelTwo && z<=-635f && z>-660f){
            panelUnlockAt=now+2000L;show("PAINEL INTERNO CONECTADO — AGUARDE 2 SEGUNDOS.");return true;
        }
        return false;
    }

    boolean canEnterGibletZone(float z) {
        if((phase==Phase.SCHOOL_APPROACH||phase==Phase.SCHOOL_SEARCH)&&!firstPack&&z<-557.5f)return false;
        if(phase==Phase.PROTOTYPE_CHASE && completedDelays<3){
            if(z<=DELAY_Z[0]+2f&&completedDelays<1)return false;
            if(z<=DELAY_Z[1]+2f&&completedDelays<2)return false;
            if(z<=DELAY_Z[2]+2f&&completedDelays<3)return false;
        }
        if(phase==Phase.PANEL_ONE_WAIT && z<-590f && panelUnlockAt==0L)return false;
        if(phase==Phase.PANEL_TWO_APPROACH && z<-640f)return false;
        if(phase==Phase.ELEVATOR_PANEL_WAIT && z<-660f && panelUnlockAt==0L)return false;
        return true;
    }

    void reset(){
        phase=Phase.MEDICAL_INTRO;startedAt=SystemClock.elapsedRealtime();phaseAt=startedAt;lastTick=startedAt;
        event="";eventUntil=0;prototypeDistance=17f;huggyDistance=19f;completedDelays=0;
        nearCatchWarned=false;firstPack=false;secondPack=false;wakeRelocated=false;inRecoveryWing=false;panelOne=false;panelTwo=false;panelUnlockAt=0;
    }
    private void change(Phase p,String message){phase=p;phaseAt=SystemClock.elapsedRealtime();panelUnlockAt=0L;if(message!=null&&!message.isEmpty())show(message);}
    private void show(String s){event=s;eventUntil=SystemClock.elapsedRealtime()+4200L;}
    private static float clamp(float v,float lo,float hi){return Math.max(lo,Math.min(hi,v));}

    boolean isChaseStarted(){return phase.ordinal()>=Phase.PROTOTYPE_CHASE.ordinal();}
    boolean isCutsceneActive(){
        long now=SystemClock.elapsedRealtime();
        return (phase==Phase.MEDICAL_INTRO&&now-startedAt<16000L)
          || phase==Phase.HUGGY_RETURN || phase==Phase.POWER_FAILURE || phase==Phase.DERAIL
          || phase==Phase.BLACKOUT || phase==Phase.TITLE;
    }
    boolean isDoctorVisible(){return phase==Phase.MEDICAL_INTRO&&SystemClock.elapsedRealtime()-startedAt<8200L;}
    boolean isDoctorSignalLost(){long t=SystemClock.elapsedRealtime()-startedAt;return phase==Phase.MEDICAL_INTRO&&t>=8200L&&t<16000L;}
    boolean isPrototypeRevealVisible(){long t=SystemClock.elapsedRealtime()-startedAt;return phase==Phase.MEDICAL_INTRO&&t>=9800L&&t<16000L;}
    boolean isPrototypeVisible(){return phase==Phase.PROTOTYPE_CHASE;}
    boolean isHuggyVisible(){return phase.ordinal()>=Phase.HUGGY_CHASE.ordinal()&&phase.ordinal()<=Phase.TITLE.ordinal();}
    boolean isBlackout(){return phase==Phase.BLACKOUT;}
    boolean isTitleCard(){return phase==Phase.TITLE;}
    boolean hasFirstGrabPack(){return firstPack&&!secondPack?true:secondPack;}
    boolean hasSecondGrabPack(){return secondPack;}
    boolean isInRecoveryWing(){return inRecoveryWing;}
    boolean consumeWakeRelocation(){
        if(phase==Phase.WAKE&&!wakeRelocated){wakeRelocated=true;inRecoveryWing=true;return true;}
        return false;
    }
    boolean isPanelUnlocking(){return panelUnlockAt>0L;}
    boolean isPanelActive(){return phase==Phase.PANEL_ONE_WAIT||phase==Phase.ELEVATOR_PANEL_WAIT;}
    float getPanelTargetZ(){return phase==Phase.PANEL_ONE_WAIT?-591.70f:(phase==Phase.ELEVATOR_PANEL_WAIT?-644.78f:0f);}
    boolean isFirstPanelOpen(){return panelOne;}
    boolean isSecondPanelOpen(){return panelTwo;}
    boolean isGrabPackDisabled(){return phase==Phase.POWER_FAILURE||phase==Phase.DERAIL||phase==Phase.BLACKOUT||phase==Phase.TITLE||phase==Phase.WAKE||phase==Phase.SECOND_GRABPACK;}
    boolean isElevatorDamaged(){return phase.ordinal()>=Phase.HUGGY_RETURN.ordinal()&&phase.ordinal()<=Phase.TITLE.ordinal();}
    float getElevatorShakeX(){if(phase!=Phase.HUGGY_RETURN&&phase!=Phase.POWER_FAILURE&&phase!=Phase.DERAIL)return 0f;return (float)Math.sin((SystemClock.elapsedRealtime()-phaseAt)*.025f)*.10f;}
    float getElevatorShakeY(){if(phase!=Phase.HUGGY_RETURN&&phase!=Phase.POWER_FAILURE&&phase!=Phase.DERAIL)return 0f;return (float)Math.sin((SystemClock.elapsedRealtime()-phaseAt)*.041f)*.055f;}
    int getCompletedDelays(){return completedDelays;}
    float getChaseDistance(){return phase.ordinal()<Phase.HUGGY_CHASE.ordinal()?prototypeDistance:huggyDistance;}
    float getPrototypeZ(float z){return z+prototypeDistance;}
    float getHuggyZ(float z){return z+huggyDistance;}
    float getRevealPrototypeX(float x){return x+4.6f;}
    float getRevealPrototypeZ(float z){return z-2.7f;}
    float getCameraYaw(float base){if(isPrototypeRevealVisible())return base+1.12f;return base;}
    float getCameraPitch(float base){return isPrototypeRevealVisible()?base-.035f:base;}
    boolean isGibletFound(){return false;}

    String getSubtitle(){
        long t=(SystemClock.elapsedRealtime()-startedAt)/1000L;
        if(phase==Phase.MEDICAL_INTRO){if(t<3)return "VOCÊ: Doutor? Onde eu estou?";if(t<6.5f)return "THE DOCTOR: Você está na ala médica. Escute com atenção.";if(t<8.2f)return "VOCÊ: Doutor...?";if(t<12.5f)return "THE PROTOTYPE: Eu te salvei...";if(t<16f)return "THE PROTOTYPE: Você não deveria ter chegado tão longe.";}
        if(phase==Phase.TITLE)return "POPPY PLAYTIME 6";
        if(phase==Phase.BLACKOUT)return "";
        if(SystemClock.elapsedRealtime()<eventUntil)return event;
        return "";
    }
    String getObjective(float z){
        switch(phase){
            case MEDICAL_INTRO:return "OBSERVE A TRANSMISSÃO";
            case PROTOTYPE_CHASE:
                if(completedDelays<3)return completedDelays==0?"FUJA — PROCURE O DESVIO FERROVIÁRIO":completedDelays==1?"ALCANCE O FREIO DA ESTEIRA":"ATIVE O PORTÃO DE CARGA";
                return "FUJA PARA O COMPLEXO ESCOLAR";
            case SCHOOL_APPROACH:case SCHOOL_SEARCH:return "INVESTIGUE A ESCOLA E PROCURE O GRABPACK";
            case PANEL_ONE_WAIT:return panelUnlockAt>0L?"DESTRAVANDO PORTA...":"USE A MÃO INDICADA NO PAINEL";
            case PANEL_TWO_APPROACH:case ELEVATOR_APPROACH:return "CORRA PARA O ELEVADOR";
            case ELEVATOR_PANEL_WAIT:return "CONECTE A MÃO AMARELA AO PAINEL";
            case HUGGY_RETURN:case POWER_FAILURE:case DERAIL:case BLACKOUT:case TITLE:return "";
            case WAKE:case SECOND_GRABPACK:return "ENCONTRE OUTRO GRABPACK";
            case CONTINUE:return "CONTINUE A EXPLORAÇÃO DA FÁBRICA";
            default:return firstPack?"FUJA DO HUGGY WUGGY":"EXPLORE O COMPLEXO";
        }
    }
    String getInteractionHint(float x,float z){
        if(phase==Phase.PROTOTYPE_CHASE&&completedDelays<3){int n=completedDelays;float dx=x-DELAY_X[n],dz=z-DELAY_Z[n];if(dx*dx+dz*dz<11f*11f)return "TOQUE INTERAGIR: "+DELAY_NAMES[n];}
        if((phase==Phase.SCHOOL_APPROACH||phase==Phase.SCHOOL_SEARCH)&&z<-535f&&z>-570f&&Math.abs(x)<7f){
            float px=x,pz=z+557f;
            if(px*px+pz*pz<4.5f*4.5f)return "TOQUE INTERAGIR: PEGAR O PRIMEIRO GRABPACK";
            return "TOQUE INTERAGIR: INVESTIGAR A SALA DE EQUIPAMENTOS";
        }
        if((phase==Phase.WAKE||phase==Phase.SECOND_GRABPACK)&&z<-718f&&z>-748f&&Math.abs(x)<5f)return "TOQUE INTERAGIR: PEGAR O SEGUNDO GRABPACK";
        if(phase==Phase.PANEL_ONE_WAIT||phase==Phase.ELEVATOR_PANEL_WAIT)return "MIRE NO RECEPTOR E DISPARAR A MÃO AMARELA";
        return "";
    }
}
