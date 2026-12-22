package com.toyfactory.android;
import android.content.Context;import android.graphics.Canvas;import android.graphics.Color;import android.graphics.Paint;import android.graphics.RectF;import android.view.MotionEvent;import android.view.View;
public final class HudOverlay extends View{
 private final GameRenderer renderer;private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final RectF[] options=new RectF[5];private final RectF close=new RectF();
 public HudOverlay(Context c,GameRenderer r){super(c);renderer=r;setLayerType(View.LAYER_TYPE_HARDWARE,null);setClickable(true);for(int i=0;i<5;i++)options[i]=new RectF();}
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);
  float w=getWidth(),h=getHeight();
  if(renderer.isBlackout()){
   c.drawColor(Color.BLACK);
   postInvalidateDelayed(50);
   return;
  }
  if(renderer.isTitleCard()){
   c.drawColor(Color.BLACK);
   p.setColor(Color.WHITE);
   p.setTextAlign(Paint.Align.CENTER);
   p.setFakeBoldText(true);
   p.setTextSize(Math.max(30,h*.075f));
   c.drawText("POPPY PLAYTIME 6",w*.5f,h*.53f,p);
   p.setFakeBoldText(false);
   postInvalidateDelayed(50);
   return;
  }
  // Immersive presentation: no persistent crosshair, control labels, tool labels,
  // interaction markers, or permanent HUD. Only temporary story text is rendered.
  if(renderer.isCutsceneActive()){
   String subtitle=renderer.getSubtitle();
   if(!subtitle.isEmpty())drawCinematicText(c,subtitle,w,h,.80f);
   postInvalidateDelayed(50);
   return;
  }
  String subtitle=renderer.getSubtitle();
  if(!subtitle.isEmpty())drawCinematicText(c,subtitle,w,h,.84f);
  else{
   String objective=renderer.getObjective();
   if(!objective.isEmpty()){
    p.setColor(Color.WHITE);
    p.setTextAlign(Paint.Align.CENTER);
    p.setFakeBoldText(true);
    p.setTextSize(Math.max(22,h*.045f));
    c.drawText(objective,w*.5f,h*.18f,p);
    p.setFakeBoldText(false);
   }
  }
  postInvalidateDelayed(50);
 }
 private void drawCinematicText(Canvas c,String text,float w,float h,float y){
  float bw=Math.min(w*.86f,900f);
  RectF b=new RectF((w-bw)/2f,h*(y-.065f),(w+bw)/2f,h*(y+.035f));
  p.setColor(Color.argb(168,2,5,8));
  c.drawRoundRect(b,8,8,p);
  p.setColor(Color.WHITE);
  p.setTextAlign(Paint.Align.CENTER);
  p.setTextSize(Math.max(16,h*.027f));
  c.drawText(text,w*.5f,h*y,p);
 }
 private void drawPuzzle(Canvas c,float w,float h){p.setColor(Color.argb(205,2,6,10));c.drawRect(0,0,w,h,p);float pw=Math.min(w*.72f,820),ph=h*.64f,l=(w-pw)/2,t=(h-ph)/2;RectF panel=new RectF(l,t,l+pw,t+ph);p.setColor(Color.rgb(12,20,29));c.drawRoundRect(panel,22,22,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setColor(Color.rgb(54,150,164));c.drawRoundRect(panel,22,22,p);p.setStyle(Paint.Style.FILL);
 p.setTextAlign(Paint.Align.LEFT);p.setFakeBoldText(true);p.setTextSize(Math.max(22,h*.042f));p.setColor(Color.WHITE);c.drawText(renderer.getPuzzleTitle(),l+pw*.07f,t+ph*.19f,p);p.setFakeBoldText(false);p.setTextSize(Math.max(14,h*.023f));p.setColor(Color.rgb(178,196,205));c.drawText(renderer.getPuzzleInstruction(),l+pw*.07f,t+ph*.30f,p);p.setColor(Color.rgb(83,193,196));c.drawText(renderer.getPuzzleProgressText()+"   •   ETAPA "+renderer.getPuzzleProgress()+"/"+renderer.getPuzzleLength(),l+pw*.07f,t+ph*.41f,p);
 int n=renderer.getPuzzleOptionCount();float gap=pw*.018f,total=pw*.78f,bw=(total-gap*(n-1))/n,start=l+(pw-total)/2,by=t+ph*.52f,bh=ph*.22f;
 for(int i=0;i<n;i++){options[i].set(start+i*(bw+gap),by,start+i*(bw+gap)+bw,by+bh);p.setColor(Color.rgb(24,55,66));c.drawRoundRect(options[i],12,12,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setColor(Color.rgb(70,173,183));c.drawRoundRect(options[i],12,12,p);p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(Math.max(20,h*.04f));p.setFakeBoldText(true);p.setColor(Color.WHITE);c.drawText(renderer.getPuzzleOptionLabel(i),options[i].centerX(),options[i].centerY()+h*.012f,p);}
 p.setFakeBoldText(false);p.setTextAlign(Paint.Align.LEFT);p.setTextSize(Math.max(13,h*.021f));p.setColor(Color.rgb(222,190,115));c.drawText(renderer.getPuzzleFeedback(),l+pw*.07f,t+ph*.88f,p);close.set(l+pw*.87f,t+ph*.05f,l+pw*.95f,t+ph*.16f);p.setColor(Color.rgb(72,84,94));c.drawRoundRect(close,9,9,p);p.setColor(Color.WHITE);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(Math.max(16,h*.028f));c.drawText("×",close.centerX(),close.centerY()+h*.009f,p);}
 @Override public boolean onTouchEvent(MotionEvent e){return false;}
}