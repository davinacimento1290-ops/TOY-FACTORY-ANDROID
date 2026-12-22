package com.toyfactory.android;
import android.content.Context;import android.content.SharedPreferences;
/** Persistent, original puzzle progression for the Toy Factory campaign. */
public final class PuzzleEngine{
 private static final String PREFS="toy_factory_progress",KEY_STAGE="puzzle_stage";
 private static final int[][] SEQUENCES={{0,2,4,3},{2,0,3,1},{},{3,1,4,2}};
 private static final boolean[] CONVEYOR_TARGET={true,false,true,false};
 private static final String[] TITLES={"RESTAURAR CIRCUITO","RELÉ DE MEMÓRIA","DESVIOS DA ESTEIRA","CALIBRAÇÃO MÉDICA"};
 private static final String[] INSTRUCTIONS={"Conecte os nós de energia seguindo a rota indicada no painel.","Observe os sinais do relé e repita a sequência correta.","Alterne os quatro desvios até configurar a rota de produção.","Calibre os módulos médicos na ordem correta."};
 private final SharedPreferences prefs;private int stage,progress;private boolean active;private final boolean[] diverters=new boolean[4];private String feedback="Aproxime-se do painel e interaja.";
 public PuzzleEngine(Context c){prefs=c.getApplicationContext().getSharedPreferences(PREFS,Context.MODE_PRIVATE);stage=clamp(prefs.getInt(KEY_STAGE,0),0,4);}
 public synchronized void open(){if(stage>=4){active=false;feedback="Sistema estabilizado. A passagem está liberada.";return;}active=true;progress=0;for(int i=0;i<diverters.length;i++)diverters[i]=false;feedback="Use os módulos para completar o mecanismo.";}
 public synchronized void close(){active=false;}
 public synchronized boolean tap(int option){
  if(!active||stage>=4||option<0||option>=getOptionCount())return false;
  if(stage==2){diverters[option]=!diverters[option];progress=0;for(int i=0;i<4;i++)if(diverters[i]==CONVEYOR_TARGET[i])progress++;if(progress==4){completeStage();return true;}feedback="Desvios configurados: "+progress+"/4.";return true;}
  int[] seq=SEQUENCES[stage];if(option==seq[progress]){progress++;if(progress>=seq.length){completeStage();return true;}feedback="Sinal confirmado. Continue.";return true;}
  progress=0;feedback="Ordem incorreta. O mecanismo reiniciou.";return false;
 }
 private void completeStage(){stage++;prefs.edit().putInt(KEY_STAGE,stage).apply();progress=0;if(stage>=4){active=false;feedback="TRATAMENTO ESTABILIZADO — ACESSO LIBERADO";}else feedback="Mecanismo concluído. Próximo sistema identificado.";}
 public synchronized void resetProgress(){stage=0;progress=0;active=false;for(int i=0;i<4;i++)diverters[i]=false;feedback="Campanha reiniciada.";prefs.edit().remove(KEY_STAGE).apply();}
 public synchronized boolean isActive(){return active;}public synchronized boolean isSolved(){return stage>=4;}public synchronized int getStage(){return stage;}public synchronized int getProgress(){return progress;}
 public synchronized int getTargetLength(){return stage>=4?0:stage==2?4:SEQUENCES[stage].length;}
 public synchronized int getOptionCount(){return stage>=4?0:(stage==1||stage==2)?4:5;}
 public synchronized String getTitle(){return stage>=4?"SISTEMA ESTABILIZADO":TITLES[stage];}
 public synchronized String getInstruction(){return stage>=4?"A porta médica foi liberada.":INSTRUCTIONS[stage];}
 public synchronized String getFeedback(){return feedback;}
 public synchronized String getProgressText(){return stage>=4?"4 / 4 SISTEMAS":(stage+1)+" / 4 SISTEMAS";}
 public synchronized String getOptionLabel(int i){if(i<0||i>=getOptionCount())return "";if(stage==2)return (diverters[i]?"● ":"○ ")+(char)('A'+i);return String.valueOf((char)('A'+i));}
 private static int clamp(int v,int a,int b){return Math.max(a,Math.min(b,v));}
}