package com.riderecomp.game;

// SPDX-License-Identifier: GPL-2.0-or-later
// Copyright (C) 2026 ElfoMagico97

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.input.InputManager;
import android.os.Bundle;
import android.system.Os;
import android.system.OsConstants;
import android.util.TypedValue;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** SDLActivity plus on-screen touch controls and optional performance overlay. */
public class RideGameActivity extends org.libsdl.app.SDLActivity
        implements TouchControlsView.Host, InputManager.InputDeviceListener, SensorEventListener {
    private volatile boolean running;
    private TextView overlay;
    private LinearLayout menu;
    private TouchControlsView controls;
    private LinearLayout toolbar;
    private InputManager inputManager;
    private SensorManager sensorManager;
    private Sensor gravity;
    private org.libsdl.app.RideGyro gyroCtl;

    @Override
    protected String[] getLibraries() {
        return new String[] { "SDL3", "rexhid", "main" };
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        applyResolution();
        SharedPreferences prefs = getSharedPreferences("rideopts", MODE_PRIVATE);
        Intent intent = getIntent();
        boolean useTouch = intent != null && intent.hasExtra("touch_controls")
                ? intent.getBooleanExtra("touch_controls", true)
                : prefs.getBoolean("touch_controls", true);
        boolean usePerf = intent != null && intent.hasExtra("perf_overlay")
                ? intent.getBooleanExtra("perf_overlay", false)
                : prefs.getBoolean("perf_overlay", false);
        if (useTouch && mLayout != null) {
            setupTouchControls();
        }
        if (usePerf && mLayout != null) {
            startOverlay();
        }
    }

    private void setupTouchControls() {
        controls = new TouchControlsView(this);
        controls.setHost(this);
        mLayout.addView(controls, new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        toolbar = buildToolbar();
        toolbar.setVisibility(View.GONE);
        RelativeLayout.LayoutParams barLp = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.addRule(RelativeLayout.CENTER_IN_PARENT);
        mLayout.addView(toolbar, barLp);

        inputManager = (InputManager) getSystemService(Context.INPUT_SERVICE);
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            gravity = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY);
            if (gravity == null) {
                gravity = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            }
        }
        if (hasPhysicalGamepad()) {
            controls.onGamepadActive();
        } else {
            controls.post(() -> {
                if (controls != null) controls.sendInitialState();
            });
        }
    }

    private boolean hasPhysicalGamepad() {
        if (inputManager == null) return false;
        for (int id : inputManager.getInputDeviceIds()) {
            if (isPhysicalGamepad(inputManager.getInputDevice(id))) return true;
        }
        return false;
    }

    private static boolean isPhysicalGamepad(InputDevice d) {
        if (d == null || d.isVirtual()) return false;
        int src = d.getSources();
        return (src & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
                || (src & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK;
    }

    private void updateTiltListener() {
        if (sensorManager == null || gravity == null || controls == null) return;
        sensorManager.unregisterListener(this);
        if (controls.tiltSteering) {
            sensorManager.registerListener(this, gravity, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        if (controls == null || !controls.tiltSteering) return;
        float gx = e.values[0];
        float gy = e.values[1];
        int rot = getWindowManager().getDefaultDisplay().getRotation();
        float lateral = (rot == Surface.ROTATION_270) ? -gy : gy;
        if (rot == Surface.ROTATION_0 || rot == Surface.ROTATION_180) {
            lateral = (rot == Surface.ROTATION_180) ? gx : -gx;
        }
        float angle = (float) Math.atan2(lateral, Math.hypot(gx, gy) > 1f ? Math.abs(e.values[2]) + 1f : 9.81f);
        controls.setTilt(angle / (float) (Math.PI / 6.0));
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    public void onInputDeviceAdded(int deviceId) {
        if (controls != null && isPhysicalGamepad(inputManager.getInputDevice(deviceId))) {
            controls.onGamepadActive();
        }
    }

    @Override
    public void onInputDeviceRemoved(int deviceId) {
        if (controls != null && !hasPhysicalGamepad()) {
            controls.onGamepadGone();
        }
    }

    @Override
    public void onInputDeviceChanged(int deviceId) {}

    @Override
    public void onEditModeChanged(boolean editing) {
        if (toolbar != null) {
            toolbar.setVisibility(editing ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public boolean onCapturedMouse(MotionEvent event) {
        return mSurface != null && mSurface.dispatchTouchEvent(event);
    }

    private LinearLayout buildToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.VERTICAL);
        bar.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        bar.setPadding(dp(10), dp(6), dp(10), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xE6121A22);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), 0x55FFFFFF);
        bar.setBackground(bg);

        TextView hint = new TextView(this);
        hint.setText("Arraste para mover. Toque em um botao para ajustar.");
        hint.setTextColor(0xCCFFFFFF);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        hint.setGravity(android.view.Gravity.CENTER);
        bar.addView(hint);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.addView(toolButton("Menor", v -> controls.resizeSelected(1f / 1.12f)));
        row.addView(toolButton("Maior", v -> controls.resizeSelected(1.12f)));
        row.addView(toolButton("Ocultar", v -> controls.toggleSelectedVisible()));
        row.addView(toolButton("Configurar", v -> showTouchSettings()));
        row.addView(toolButton("Restaurar", v -> confirmReset()));
        Button done = toolButton("Pronto", v -> controls.setEditing(false));
        ((GradientDrawable) done.getBackground()).setColor(0xFFE07B00);
        row.addView(done);
        bar.addView(row);
        return bar;
    }

    private Button toolButton(String label, View.OnClickListener onClick) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(dp(12), dp(6), dp(12), dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF2A3440);
        bg.setCornerRadius(dp(10));
        b.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(4), dp(6), dp(4), 0);
        b.setLayoutParams(lp);
        b.setOnClickListener(onClick);
        return b;
    }

    private void confirmReset() {
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Restaurar controles")
                .setMessage("Colocar todos os botoes na posicao original?")
                .setPositiveButton("Restaurar", (d, w) -> controls.resetLayout())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showTouchSettings() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(8), dp(20), dp(8));

        panel.addView(touchToggle("Vibrar ao tocar", controls.haptics, on -> controls.haptics = on));
        panel.addView(touchToggle("Ocultar ao usar controle fisico", controls.hideWithGamepad,
                on -> controls.hideWithGamepad = on));
        panel.addView(touchToggle("Esterco por inclinacao", controls.tiltSteering, on -> {
            controls.tiltSteering = on;
            updateTiltListener();
        }));
        panel.addView(touchSlider("Sensibilidade da inclinacao", 50, 250,
                Math.round(controls.tiltSensitivity * 100), v -> controls.tiltSensitivity = v / 100f));
        panel.addView(touchToggle("Dirigir com setas (esq/dir)", controls.steeringArrows,
                on -> controls.setSteeringArrows(on)));
        panel.addView(touchSlider("Forca das setas", 40, 100,
                Math.round(controls.arrowLock * 100), v -> controls.arrowLock = v / 100f));
        panel.addView(touchSlider("Opacidade dos controles", 15, 100,
                Math.round(controls.opacity * 100), v -> {
                    controls.opacity = v / 100f;
                    controls.invalidate();
                }));

        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Configurar controles")
                .setView(panel)
                .setPositiveButton("Fechar", (d, w) -> controls.save())
                .setOnDismissListener(d -> controls.save())
                .show();
    }

    private View touchToggle(String label, boolean value, java.util.function.Consumer<Boolean> onToggle) {
        Switch s = new Switch(this);
        s.setText(label);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        s.setChecked(value);
        s.setPadding(0, dp(8), 0, dp(8));
        s.setOnCheckedChangeListener((v, on) -> onToggle.accept(on));
        return s;
    }

    private View touchSlider(String label, int min, int max, int value, java.util.function.IntConsumer onValue) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(8), 0, dp(4));
        TextView title = new TextView(this);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        box.addView(title);
        SeekBar bar = new SeekBar(this);
        bar.setMax(max - min);
        bar.setProgress(Math.max(0, Math.min(max - min, value - min)));
        title.setText(label + ": " + value + " %");
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                title.setText(label + ": " + (progress + min) + " %");
                onValue.accept(progress + min);
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        box.addView(bar);
        return box;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void applyResolution() {
        try {
            Intent intent = getIntent();
            int mode = (intent != null && intent.hasExtra("res_idx"))
                    ? intent.getIntExtra("res_idx", 6)
                    : getSharedPreferences("rideopts", MODE_PRIVATE).getInt("res_idx", 6);
            if (mode < 0 || mode >= 6 || mSurface == null) return;
            android.graphics.Rect r = getWindowManager().getCurrentWindowMetrics().getBounds();
            int longSide = Math.max(r.width(), r.height());
            int shortSide = Math.min(r.width(), r.height());
            int[] heights = {360, 480, 540, 720, 900, 1080};
            int h = heights[mode];
            if (h >= shortSide) return;
            int w = (int) Math.round(h * (double) longSide / shortSide);
            w &= ~1;
            h &= ~1;
            ((android.view.SurfaceView) mSurface).getHolder().setFixedSize(w, h);
            mSurface.setLayoutParams(new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            mSurface.requestLayout();
            android.util.Log.i("RIDE", "resolution: fixed surface " + w + "x" + h);
        } catch (Exception e) {
            android.util.Log.e("RIDE", "applyResolution failed", e);
        }
    }

    private void applyGyroPref() {
        if (gyroCtl == null) gyroCtl = new org.libsdl.app.RideGyro(this);
        boolean on = getSharedPreferences("rideopts", MODE_PRIVATE).getBoolean("gyro_enabled", false);
        if (on) gyroCtl.start(); else gyroCtl.stop();
    }

    private static String gyroLabel(boolean on) {
        return "Giroscopio (virar e empinar): " + (on ? "LIGADO" : "DESLIGADO");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (inputManager != null) inputManager.registerInputDeviceListener(this, null);
        updateTiltListener();
        applyGyroPref();
    }

    @Override
    protected void onPause() {
        if (inputManager != null) inputManager.unregisterInputDeviceListener(this);
        if (sensorManager != null) sensorManager.unregisterListener(this);
        if (gyroCtl != null) gyroCtl.stop();
        super.onPause();
    }

    @Override
    public void onBackPressed() {
        if (controls != null && controls.isEditing()) {
            controls.setEditing(false);
            return;
        }
        toggleMenu();
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent event) {
        if (controls != null && isPhysicalGamepad(event.getDevice())) {
            controls.onGamepadActive();
        }
        return super.dispatchGenericMotionEvent(event);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        if (controls != null && isPhysicalGamepad(e.getDevice())) {
            controls.onGamepadActive();
        }
        if (e.getKeyCode() == KeyEvent.KEYCODE_BACK) {
            if (e.getAction() == KeyEvent.ACTION_UP) {
                if (controls != null && controls.isEditing()) {
                    controls.setEditing(false);
                } else {
                    toggleMenu();
                }
            }
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    private void toggleMenu() {
        if (mLayout == null) return;
        if (menu != null) {
            mLayout.removeView(menu);
            menu = null;
            if (gyroCtl != null) gyroCtl.recalibrate();
            return;
        }
            if (gyroCtl != null) gyroCtl.recalibrate();
        menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setGravity(android.view.Gravity.CENTER);
        menu.setBackgroundColor(0xCC000000);
        menu.setClickable(true);

        TextView title = new TextView(this);
        title.setText("Menu");
        title.setTextSize(22);
        title.setTextColor(0xFFFFFFFF);
        title.setGravity(android.view.Gravity.CENTER);
        menu.addView(title, menuParams());

        Button resume = new Button(this);
        resume.setText("Continuar");
        resume.setOnClickListener(v -> toggleMenu());
        menu.addView(resume, menuParams());

        if (controls != null) {
            Button editTouch = new Button(this);
            editTouch.setText("Editar controles na tela");
            editTouch.setOnClickListener(v -> {
                toggleMenu();
                controls.setEditing(true);
            });
            menu.addView(editTouch, menuParams());
        }

        final SharedPreferences prefs = getSharedPreferences("rideopts", MODE_PRIVATE);
        final Button gyro = new Button(this);
        gyro.setText(gyroLabel(prefs.getBoolean("gyro_enabled", false)));
        gyro.setOnClickListener(v -> {
            boolean on = !prefs.getBoolean("gyro_enabled", false);
            prefs.edit().putBoolean("gyro_enabled", on).apply();
            gyro.setText(gyroLabel(on));
            applyGyroPref();
        });
        menu.addView(gyro, menuParams());

        Button quit = new Button(this);
        quit.setText("Voltar ao menu de configuracao");
        quit.setOnClickListener(v -> exitToLauncher());
        menu.addView(quit, menuParams());

        mLayout.addView(menu, new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private LinearLayout.LayoutParams menuParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                (int) (320 * getResources().getDisplayMetrics().density),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = 12;
        return lp;
    }

    private void exitToLauncher() {
        if (gyroCtl != null) gyroCtl.stop();
        Intent i = new Intent(this, LauncherActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
        finish();
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(0);
    }

    @Override
    protected void onDestroy() {
        running = false;
        super.onDestroy();
    }

    private void startOverlay() {
        overlay = new TextView(this);
        overlay.setTypeface(Typeface.MONOSPACE);
        overlay.setTextSize(9);
        overlay.setTextColor(0xFF00FF66);
        overlay.setBackgroundColor(0x99000000);
        overlay.setPadding(10, 6, 10, 6);
        overlay.setClickable(false);
        overlay.setFocusable(false);
        overlay.setText("medidor...");
        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = 40;
        lp.topMargin = 40;
        mLayout.addView(overlay, lp);

        running = true;
        Thread t = new Thread(this::sampleLoop, "RIDEOverlay");
        t.setDaemon(true);
        t.start();
    }

    private static String readFirstLine(String path) {
        try (BufferedReader r = new BufferedReader(new FileReader(path))) {
            String s = r.readLine();
            return s == null ? null : s.trim();
        } catch (Exception e) {
            return null;
        }
    }

    private static class Sample {
        String name;
        double pct;
        int core;
    }

    private void sampleLoop() {
        long tck = 100;
        try {
            tck = Os.sysconf(OsConstants._SC_CLK_TCK);
        } catch (Exception ignored) {
        }
        if (tck <= 0) tck = 100;
        final int cores = Runtime.getRuntime().availableProcessors();
        Map<String, Long> prev = new HashMap<>();
        long prevNs = System.nanoTime();

        while (running) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                return;
            }
            long nowNs = System.nanoTime();
            double dt = (nowNs - prevNs) / 1e9;
            prevNs = nowNs;

            List<Sample> samples = new ArrayList<>();
            Map<String, Long> cur = new HashMap<>();
            File[] tasks = new File("/proc/self/task").listFiles();
            if (tasks != null) {
                for (File task : tasks) {
                    String tid = task.getName();
                    String s = readFirstLine("/proc/self/task/" + tid + "/stat");
                    if (s == null) continue;
                    try {
                        int lp = s.indexOf('(');
                        int rp = s.lastIndexOf(')');
                        String name = s.substring(lp + 1, rp);
                        String[] t = s.substring(rp + 2).split(" ");
                        long ticks = Long.parseLong(t[11]) + Long.parseLong(t[12]);
                        int core = Integer.parseInt(t[36]);
                        cur.put(tid, ticks);
                        Long p = prev.get(tid);
                        if (p == null || dt <= 0) continue;
                        Sample sm = new Sample();
                        sm.name = name;
                        sm.pct = (ticks - p) * 100.0 / (tck * dt);
                        sm.core = core;
                        samples.add(sm);
                    } catch (Exception ignored) {
                    }
                }
            }
            prev = cur;

            double total = 0;
            double[] perCore = new double[cores];
            for (Sample sm : samples) {
                total += sm.pct;
                if (sm.core >= 0 && sm.core < cores) perCore[sm.core] += sm.pct;
            }
            Collections.sort(samples, (a, c) -> Double.compare(c.pct, a.pct));

            StringBuilder sb = new StringBuilder();
            sb.append(String.format(Locale.US, "CPU do jogo: %.0f%% (max %d%%)\n", total, cores * 100));
            sb.append("Nucleos (threads do jogo / freq):\n");
            for (int i = 0; i < cores; i++) {
                String f = readFirstLine("/sys/devices/system/cpu/cpu" + i + "/cpufreq/scaling_cur_freq");
                String freq = "-";
                if (f != null) {
                    try {
                        freq = (Long.parseLong(f) / 1000) + "MHz";
                    } catch (Exception ignored) {
                    }
                }
                sb.append(String.format(Locale.US, " c%d %3.0f%% %s\n", i, perCore[i], freq));
            }
            String gpu = readFirstLine("/sys/class/kgsl/kgsl-3d0/gpu_busy_percentage");
            sb.append("GPU: ").append(gpu == null ? "N/D (bloqueado pelo Android)" : gpu).append("\n");
            sb.append("Threads:\n");
            for (int i = 0; i < Math.min(6, samples.size()); i++) {
                Sample sm = samples.get(i);
                sb.append(String.format(Locale.US, " %-15s c%d %3.0f%%\n", sm.name, sm.core, sm.pct));
            }

            final String text = sb.toString();
            runOnUiThread(() -> {
                if (overlay != null) overlay.setText(text);
            });
        }
    }
}
