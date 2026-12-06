package com.riderecomp.game;

// SPDX-License-Identifier: GPL-2.0-or-later
// Copyright (C) 2026 ElfoMagico97
// Original Android launcher code licensed by ElfoMagico97.

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class LauncherActivity extends Activity {
    private static final int MODE_STRETCH = 1;
    private static final int MODE_16_9 = 2;
    private static final int REQ_PICK_ZIP = 100;
    private static final String SUPPORT_URL = "https://livepix.gg/elfomagico";

    private SharedPreferences prefs;
    private TextView driverStatus;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("rideopts", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(60, 60, 60, 60);

        TextView title = new TextView(this);
        title.setText("Ride Recomp");
        title.setTextSize(28);
        root.addView(title);

        TextView label = new TextView(this);
        label.setText("Exibicao da imagem");
        label.setPadding(0, 40, 0, 10);
        root.addView(label);

        final RadioGroup group = new RadioGroup(this);
        final RadioButton stretch = new RadioButton(this);
        stretch.setText("Esticar na tela toda");
        stretch.setId(MODE_STRETCH);
        final RadioButton ratio = new RadioButton(this);
        ratio.setText("16:9 (com barras)");
        ratio.setId(MODE_16_9);
        group.addView(stretch);
        group.addView(ratio);
        group.check(prefs.getInt("display_mode", MODE_16_9));
        root.addView(group);

        TextView driverLabel = new TextView(this);
        driverLabel.setText("Driver Turnip");
        driverLabel.setPadding(0, 40, 0, 10);
        root.addView(driverLabel);

        driverStatus = new TextView(this);
        root.addView(driverStatus);
        refreshDriverStatus();

        Button pick = new Button(this);
        pick.setText("Selecionar zip do driver Turnip");
        pick.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, REQ_PICK_ZIP);
        });
        root.addView(pick);

        Button clear = new Button(this);
        clear.setText("Remover driver (usar o do sistema)");
        clear.setOnClickListener(v -> {
            deleteDir(driverDir());
            prefs.edit().remove("turnip_zip").apply();
            refreshDriverStatus();
        });
        root.addView(clear);

        final CheckBox useTurnip = new CheckBox(this);
        useTurnip.setText("Usar driver Turnip");
        useTurnip.setChecked(prefs.getBoolean("use_turnip", true));
        useTurnip.setPadding(0, 30, 0, 10);
        root.addView(useTurnip);

        TextView resLabel = new TextView(this);
        resLabel.setText("Resolucao de saida");
        resLabel.setPadding(0, 40, 0, 10);
        root.addView(resLabel);

        final RadioGroup resGroup = new RadioGroup(this);
        String[] resNames = {"0.5x (360p)", "0.67x (480p)", "0.75x (540p)",
                             "1x nativo (720p)", "1.25x nativo (900p)",
                             "1.5x nativo (1080p)", "Nativa da tela"};
        for (int i = 0; i < resNames.length; i++) {
            RadioButton rb = new RadioButton(this);
            rb.setText(resNames[i]);
            rb.setId(11 + i);
            resGroup.addView(rb);
        }
        resGroup.check(11 + prefs.getInt("res_idx", 6));
        root.addView(resGroup);

        Button gfx = new Button(this);
        gfx.setText("Graficos...");
        gfx.setOnClickListener(v -> showGraphicsDialog());
        root.addView(gfx);

        Button perfOpts = new Button(this);
        perfOpts.setText("Otimizacoes CPU / FH2R...");
        perfOpts.setOnClickListener(v -> showPerfDialog());
        root.addView(perfOpts);

        final CheckBox touch = new CheckBox(this);
        touch.setText("Mostrar controles na tela");
        touch.setChecked(prefs.getBoolean("touch_controls", true));
        touch.setPadding(0, 30, 0, 10);
        root.addView(touch);

        final CheckBox perf = new CheckBox(this);
        perf.setText("Mostrar medidor de desempenho");
        perf.setChecked(prefs.getBoolean("perf_overlay", false));
        perf.setPadding(0, 10, 0, 10);
        root.addView(perf);

        final android.widget.Spinner lang = addSpinner(root, "Idioma do jogo",
                new String[] {"Portugues", "English", "Espanol", "Francais", "Deutsch", "Italiano"},
                prefs.getInt("lang_idx", 1));
        final android.widget.Spinner vol = addSpinner(root, "Volume",
                new String[] {"0%", "25%", "50%", "75%", "100%"},
                prefs.getInt("vol_idx", 4));
        final android.widget.Spinner aniso = addSpinner(root, "Filtro anisotropico",
                new String[] {"Padrao do jogo", "Desligado", "2x", "4x", "8x", "16x"},
                prefs.getInt("aniso_idx", 3));

        TextView fpsLabel = new TextView(this);
        fpsLabel.setText("Limite de FPS");
        fpsLabel.setPadding(0, 40, 0, 10);
        root.addView(fpsLabel);

        final RadioGroup fpsGroup = new RadioGroup(this);
        final String[] fpsNames = {"Sem limite (0)", "30 FPS", "60 FPS", "120 FPS"};
        for (int i = 0; i < fpsNames.length; i++) {
            RadioButton rb = new RadioButton(this);
            rb.setText(fpsNames[i]);
            rb.setId(21 + i);
            fpsGroup.addView(rb);
        }
        int savedFpsIdx = prefs.getInt("fps_idx", 0);
        if (savedFpsIdx < 0 || savedFpsIdx >= fpsNames.length) savedFpsIdx = 0;
        fpsGroup.check(21 + savedFpsIdx);
        fpsGroup.setOnCheckedChangeListener((g, checkedId) -> {
            int idx = checkedId - 21;
            if (idx < 0 || idx >= fpsNames.length) idx = 0;
            prefs.edit().putInt("fps_idx", idx).apply();
        });
        root.addView(fpsGroup);

        android.widget.TextView rbTitle = new android.widget.TextView(this);
        rbTitle.setText("Readback resolve");
        root.addView(rbTitle);
        final String[] rbValues = {"none", "fast", "some", "full"};
        RadioGroup rbGroup = new RadioGroup(this);
        for (int i = 0; i < rbValues.length; i++) {
            RadioButton opt = new RadioButton(this);
            opt.setText(rbValues[i]);
            opt.setId(31 + i);
            rbGroup.addView(opt);
        }
        int rbIdx = java.util.Arrays.asList(rbValues).indexOf(prefs.getString("gfx_readback", "fast"));
        rbGroup.check(31 + (rbIdx < 0 ? 1 : rbIdx));
        rbGroup.setOnCheckedChangeListener((g, checkedId) -> {
            int idx = checkedId - 31;
            if (idx >= 0 && idx < rbValues.length) prefs.edit().putString("gfx_readback", rbValues[idx]).apply();
        });
        root.addView(rbGroup);

        Button start = new Button(this);
        start.setText("Iniciar jogo");
        start.setOnClickListener(v -> {
            int mode = group.getCheckedRadioButtonId();
            prefs.edit().putInt("display_mode", mode).apply();
            prefs.edit().putBoolean("touch_controls", touch.isChecked()).putBoolean("perf_overlay", perf.isChecked()).apply();
            prefs.edit().putBoolean("use_turnip", useTurnip.isChecked()).apply();
            setTurnipFlag(useTurnip.isChecked());
            prefs.edit().putInt("res_idx", resGroup.getCheckedRadioButtonId() - 11).apply();
            prefs.edit().putInt("lang_idx", lang.getSelectedItemPosition())
                    .putInt("vol_idx", vol.getSelectedItemPosition())
                    .putInt("aniso_idx", aniso.getSelectedItemPosition()).apply();
            writeArgs(mode);
            Intent launch = new Intent(this, RideGameActivity.class);
            launch.putExtra("res_idx", resGroup.getCheckedRadioButtonId() - 11);
            launch.putExtra("touch_controls", touch.isChecked());
            launch.putExtra("perf_overlay", perf.isChecked());
            startActivity(launch);
            finish();
        });
        root.addView(start);

        android.widget.ScrollView sv = new android.widget.ScrollView(this);
        sv.addView(root);
        setContentView(sv);
        showSupportDialog();
    }

    private void showSupportDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Apoie este projeto")
                .setMessage("Este aplicativo independente é desenvolvido por ElfoMagico97. Se quiser apoiar o desenvolvimento, faça uma doação pelo LivePix.")
                .setPositiveButton("Doar pelo LivePix", (dialog, which) -> {
                    Intent donate = new Intent(Intent.ACTION_VIEW, Uri.parse(SUPPORT_URL));
                    startActivity(donate);
                })
                .setNegativeButton("Continuar", (dialog, which) -> dialog.dismiss())
                .show();
    }
    private void setTurnipFlag(boolean use) {
        try {
            File dir = getExternalFilesDir(null);
            if (dir == null) return;
            File flag = new File(dir, "no_custom_driver");
            if (use) {
                flag.delete();
            } else {
                flag.createNewFile();
            }
        } catch (Exception e) {
            android.util.Log.e("RIDE", "setTurnipFlag failed", e);
        }
    }

    private void showGraphicsDialog() {
        final String[] names = {"V-Sync", "Readback de memexport (mais fiel, mais lento)",
                                "MSAA 2x nativo", "FXAA (anti-serrilhado, custa GPU)",
                                "FXAA Extremo (requer FXAA)",
                                "Mailbox (menor latencia; desmarcar = FIFO)",
                                "Memoria compartilhada esparsa (sparse)",
                                "Atualizar estado das paginas (mais fiel, mais CPU)",
                                "Vertex shader sem clip na CPU",
                                "Alvos gamma em 16 bits (mais preciso, mais banda)",
                                "Occlusion queries", "Dynamic rendering",
                                "Submit no fim do buffer primario"};
        final String[] keys = {"gfx_vsync", "gfx_memexport", "gfx_msaa2x", "gfx_fxaa",
                               "gfx_fxaa_extreme", "gfx_mailbox",
                               "gfx_sparse", "gfx_pagestate", "gfx_unclipped",
                               "gfx_gamma16", "gfx_occlusion", "gfx_dynrender",
                               "gfx_submit"};
        final boolean[] checked = new boolean[keys.length];
        for (int i = 0; i < keys.length; i++) {
            boolean def = !keys[i].equals("gfx_fxaa") && !keys[i].equals("gfx_fxaa_extreme");
            checked[i] = prefs.getBoolean(keys[i], def);
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle("Graficos")
                .setMultiChoiceItems(names, checked, (d, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton("OK", (d, w) -> {
                    SharedPreferences.Editor e = prefs.edit();
                    for (int i = 0; i < keys.length; i++) e.putBoolean(keys[i], checked[i]);
                    e.apply();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showPerfDialog() {
        final String[] names = {
                "Limitar aos nucleos grandes (evita nucleos lentos)",
                "Jogo rapido (thread mais ocupada no nucleo prime)",
                "ADPF (hints de performance ao Android para manter clocks)",
                "ARM64 FPCR fixo (pula trocas VMX/FPU; grande ganho CPU)",
                "Vibracao do controle/aparelho"
        };
        final String[] keys = {
                "perf_big_cores", "perf_jogo_rapido", "perf_adpf", "perf_fixed_fp", "hid_vibration"
        };
        final boolean[] checked = new boolean[keys.length];
        for (int i = 0; i < keys.length; i++) {
            checked[i] = prefs.getBoolean(keys[i], true);
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle("Otimizacoes CPU / FH2R")
                .setMultiChoiceItems(names, checked, (d, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton("OK", (d, w) -> {
                    SharedPreferences.Editor e = prefs.edit();
                    for (int i = 0; i < keys.length; i++) e.putBoolean(keys[i], checked[i]);
                    e.apply();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private android.widget.Spinner addSpinner(LinearLayout root, String text, String[] items, int selected) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setPadding(0, 40, 0, 10);
        root.addView(t);
        android.widget.Spinner sp = new android.widget.Spinner(this);
        sp.setAdapter(new android.widget.ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, items));
        if (selected >= 0 && selected < items.length) {
            sp.setSelection(selected);
        }
        root.addView(sp);
        return sp;
    }

    private File driverDir() {
        File base = getExternalFilesDir(null);
        return new File(base, "turnip");
    }

    private void refreshDriverStatus() {
        String name = prefs.getString("turnip_zip", null);
        driverStatus.setText(name == null ? "Nenhum driver importado (usa o do sistema)"
                                          : "Importado: " + name);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != REQ_PICK_ZIP || res != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        String name = queryName(uri);
        try {
            File dir = driverDir();
            deleteDir(dir);
            dir.mkdirs();
            int count = extractZip(uri, dir);
            if (!new File(dir, "meta.json").exists()) {
                deleteDir(dir);
                Toast.makeText(this, "Zip invalido: nao tem meta.json", Toast.LENGTH_LONG).show();
                return;
            }
            prefs.edit().putString("turnip_zip", name).apply();
            Toast.makeText(this, "Driver importado (" + count + " arquivos)", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            android.util.Log.e("RIDE", "import driver failed", e);
            Toast.makeText(this, "Falha ao importar: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
        refreshDriverStatus();
    }

    private String queryName(Uri uri) {
        String name = "driver.zip";
        try (Cursor c = getContentResolver().query(uri, null, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) name = c.getString(idx);
            }
        } catch (Exception ignored) {
        }
        return name;
    }

    private int extractZip(Uri uri, File dir) throws Exception {
        int count = 0;
        try (InputStream in = getContentResolver().openInputStream(uri);
             ZipInputStream zin = new ZipInputStream(in)) {
            ZipEntry e;
            byte[] buf = new byte[65536];
            while ((e = zin.getNextEntry()) != null) {
                if (e.isDirectory()) continue;
                String n = new File(e.getName()).getName();
                if (n.isEmpty()) continue;
                try (FileOutputStream out = new FileOutputStream(new File(dir, n))) {
                    int r;
                    while ((r = zin.read(buf)) > 0) out.write(buf, 0, r);
                }
                count++;
            }
        }
        return count;
    }

    private static void deleteDir(File dir) {
        File[] files = dir.listFiles();
        if (files != null) for (File f : files) f.delete();
        dir.delete();
    }

    private void writeArgs(int mode) {
        try {
            File dir = getExternalFilesDir(null);
            if (dir == null) return;
            File file = new File(dir, "args.txt");

            List<String> lines = new ArrayList<>();
            if (file.exists()) {
                try (BufferedReader r = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = r.readLine()) != null) {
                        String t = line.trim();
                        if (t.contains("kernel.user_") || t.contains("apu.gain")
                                || t.contains("anisotropic_override") || t.contains("gpu.frame_limit")
                                || t.contains("present_letterbox") || t.contains("present_aspect")
                                || t.contains("gpu.vsync") || t.contains("readback_memexport")
                                || t.contains("native_2x_msaa") || t.contains("swap_post_effect")
                                || t.contains("sparse_shared_memory") || t.contains("clear_memory_page_state")
                                || t.contains("execute_unclipped_draw_vs_on_cpu=")
                                || t.contains("gamma_render_target_as_unorm16")
                                || t.contains("occlusion_query_enable") || t.contains("dynamic_rendering")
                                || t.contains("submit_on_primary_buffer_end")
                                || t.contains("allow_present_mode_mailbox")
                                || t.contains("allow_present_mode_immediate")
                                || t.contains("android_big_cores") || t.contains("android_affinity")
                                || t.contains("android_adpf") || t.contains("fixed_fp_mode")
                                || t.contains("hid.vibration") || t.contains("readback_resolve")) {
                            continue;
                        }
                        lines.add(line);
                    }
                }
            }

            if (mode == MODE_STRETCH) {
                lines.add("--gpu.xenos.present_letterbox=false");
            } else {
                lines.add("--gpu.xenos.present_letterbox=true");
                lines.add("--gpu.xenos.present_aspect=16:9");
            }

            lines.add("--gpu.xenos.readback_resolve=" + prefs.getString("gfx_readback", "fast"));
            if (!prefs.getBoolean("gfx_vsync", true)) lines.add("--gpu.vsync=false");
            if (!prefs.getBoolean("gfx_memexport", true)) lines.add("--gpu.xenos.readback_memexport=false");
            if (!prefs.getBoolean("gfx_msaa2x", true)) lines.add("--gpu.xenos.native_2x_msaa=false");
            if (prefs.getBoolean("gfx_fxaa", false)) {
                lines.add("--gpu.xenos.swap_post_effect=" + (prefs.getBoolean("gfx_fxaa_extreme", false) ? "fxaa_extreme" : "fxaa"));
            }
            if (!prefs.getBoolean("gfx_mailbox", true)) {
                lines.add("--gpu.vulkan.allow_present_mode_mailbox=false");
                lines.add("--gpu.vulkan.allow_present_mode_immediate=false");
            }
            if (!prefs.getBoolean("gfx_sparse", true)) lines.add("--gpu.vulkan.sparse_shared_memory=false");
            if (!prefs.getBoolean("gfx_pagestate", true)) lines.add("--gpu.xenos.clear_memory_page_state=false");
            if (!prefs.getBoolean("gfx_unclipped", true)) lines.add("--gpu.xenos.execute_unclipped_draw_vs_on_cpu=false");
            if (!prefs.getBoolean("gfx_gamma16", true)) lines.add("--gpu.xenos.gamma_render_target_as_unorm16=false");
            if (!prefs.getBoolean("gfx_occlusion", true)) lines.add("--gpu.xenos.occlusion_query_enable=false");
            if (!prefs.getBoolean("gfx_dynrender", true)) lines.add("--gpu.vulkan.dynamic_rendering=false");
            if (!prefs.getBoolean("gfx_submit", true)) lines.add("--gpu.vulkan.submit_on_primary_buffer_end=false");

            if (!prefs.getBoolean("perf_big_cores", true)) lines.add("--android_big_cores=false");
            if (!prefs.getBoolean("perf_jogo_rapido", true)) lines.add("--android_affinity=off");
            if (!prefs.getBoolean("perf_adpf", true)) lines.add("--android_adpf=false");
            if (!prefs.getBoolean("perf_fixed_fp", true)) lines.add("--runtime.fixed_fp_mode=false");
            if (!prefs.getBoolean("hid_vibration", true)) lines.add("--hid.vibration=false");

            int[] langIds = {9, 1, 5, 4, 3, 6};
            int[] countryIds = {13, 103, 31, 34, 24, 50};
            int li = prefs.getInt("lang_idx", 1);
            if (li < 0 || li >= langIds.length) li = 1;
            lines.add("--kernel.user_language=" + langIds[li]);
            lines.add("--kernel.user_country=" + countryIds[li]);
            lines.add("--apu.gain=" + (prefs.getInt("vol_idx", 4) * 0.25));
            int[] anisoValues = {-1, 0, 2, 3, 4, 5};
            int ai = prefs.getInt("aniso_idx", 3);
            if (ai < 0 || ai >= anisoValues.length) ai = 3;
            lines.add("--gpu.anisotropic_override=" + anisoValues[ai]);

            int fpsIdx = prefs.getInt("fps_idx", 0);
            double[] fpsValues = {0.0, 30.0, 60.0, 120.0};
            double fpsLimit = (fpsIdx >= 0 && fpsIdx < fpsValues.length) ? fpsValues[fpsIdx] : 0.0;
            if (fpsLimit > 0.0) {
                lines.add("--gpu.frame_limit=" + fpsLimit);
            }
            try (FileWriter w = new FileWriter(file, false)) {
                for (String l : lines) {
                    w.write(l);
                    w.write("\n");
                }
            }
        } catch (Exception e) {
            android.util.Log.e("RIDE", "writeArgs failed", e);
        }
    }
}
