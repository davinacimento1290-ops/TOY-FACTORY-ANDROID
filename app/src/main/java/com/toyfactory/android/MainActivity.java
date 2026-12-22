package com.toyfactory.android;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

public final class MainActivity extends Activity {
    private GameSurfaceView gameView;
    private MenuOverlay menu;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Window win = getWindow();
        win.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        win.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN |
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        FrameLayout root = new FrameLayout(this);
        gameView = new GameSurfaceView(this);
        root.addView(gameView, new FrameLayout.LayoutParams(-1, -1));
        root.addView(new HudOverlay(this, gameView.getGameRenderer()),
                new FrameLayout.LayoutParams(-1, -1));

        menu = new MenuOverlay(this,
                this::enterGame,
                () -> {
                    gameView.getGameRenderer().resetGameProgress();
                    enterGame();
                },
                (sensitivity, invertVertical) -> gameView.setLookSettings(sensitivity, invertVertical),
                this::finish);
        root.addView(menu, new FrameLayout.LayoutParams(-1, -1));
        gameView.setVisibility(View.INVISIBLE);
        root.setFocusableInTouchMode(true);
        setContentView(root);
    }

    private void enterGame() {
        menu.setVisibility(View.GONE);
        gameView.getGameRenderer().startStory();
        gameView.setVisibility(View.VISIBLE);
        gameView.requestRender();
    }

    @Override protected void onResume() {
        super.onResume();
        if (gameView != null) gameView.onResume();
    }

    @Override protected void onPause() {
        if (gameView != null) gameView.onPause();
        super.onPause();
    }
}
