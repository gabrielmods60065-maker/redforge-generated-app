package com.botaopro.app;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import android.app.Activity;

public class PremiumActivity extends Activity {

    private static final String[] FEATURES = {
            "Botão Trick",
            "Ferramenta Sensi",
            "Monitoramento ao Vivo",
            "Menu Rápido",
            "Pro Shapes",
            "Kit de Ferramentas",
            "Impulsionador de Jogos",
            "No Ads"
    };

    private static final String[] ICONS = {
            "🎯", "🎚️", "📡", "▦", "✦", "🧰", "🎮", "🚫"
    };

    private static final boolean[] BASIC_INCLUDED = {
            true, true, true, false, false, false, false, false
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.BLACK);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(24));
        scroll.addView(root);

        // Fechar + coroa
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(topRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView closeButton = new TextView(this);
        closeButton.setText("✕");
        closeButton.setTextColor(Color.WHITE);
        closeButton.setTextSize(22);
        closeButton.setGravity(Gravity.CENTER);
        closeButton.setOnClickListener(v -> finish());
        topRow.addView(closeButton, new LinearLayout.LayoutParams(dp(44), dp(44)));

        View topSpacer = new View(this);
        topRow.addView(topSpacer, new LinearLayout.LayoutParams(0, 1, 1f));

        View rightSpacer = new View(this);
        rightSpacer.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
        topRow.addView(rightSpacer);

        TextView crown = new TextView(this);
        crown.setText("👑");
        crown.setTextSize(34);
        crown.setGravity(Gravity.CENTER);
        crown.setBackground(rounded(0xFFE30613, 18));
        LinearLayout.LayoutParams crownLp = new LinearLayout.LayoutParams(dp(72), dp(72));
        crownLp.topMargin = dp(4);
        crownLp.gravity = Gravity.CENTER_HORIZONTAL;
        root.addView(crown, crownLp);

        TextView title = new TextView(this);
        title.setText("Comece Como um Profissional");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = dp(18);
        root.addView(title, titleLp);

        TextView subtitle = new TextView(this);
        subtitle.setText("Habilitar Todas as Ferramentas Premium");
        subtitle.setTextColor(0xFF9A9A9E);
        subtitle.setTextSize(16);
        LinearLayout.LayoutParams subtitleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleLp.topMargin = dp(6);
        root.addView(subtitle, subtitleLp);

        // Cabeçalho da tabela
        LinearLayout tableHeader = new LinearLayout(this);
        tableHeader.setOrientation(LinearLayout.HORIZONTAL);
        tableHeader.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams tableHeaderLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tableHeaderLp.topMargin = dp(24);
        root.addView(tableHeader, tableHeaderLp);

        TextView resources = new TextView(this);
        resources.setText("Recursos");
        resources.setTextColor(0xFF9A9A9E);
        resources.setTextSize(16);
        resources.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        tableHeader.addView(resources, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView premiumCol = new TextView(this);
        premiumCol.setText("PREMIUM");
        premiumCol.setTextColor(0xFFE30613);
        premiumCol.setTextSize(15);
        premiumCol.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        premiumCol.setGravity(Gravity.CENTER);
        tableHeader.addView(premiumCol, new LinearLayout.LayoutParams(dp(64), ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView basicCol = new TextView(this);
        basicCol.setText("BÁSICO");
        basicCol.setTextColor(0xFF9A9A9E);
        basicCol.setTextSize(15);
        basicCol.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        basicCol.setGravity(Gravity.CENTER);
        tableHeader.addView(basicCol, new LinearLayout.LayoutParams(dp(64), ViewGroup.LayoutParams.WRAP_CONTENT));

        View divider = new View(this);
        divider.setBackgroundColor(0xFF333336);
        LinearLayout.LayoutParams dividerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        dividerLp.topMargin = dp(10);
        root.addView(divider, dividerLp);

        // Linhas de recursos
        for (int i = 0; i < FEATURES.length; i++) {
            root.addView(featureRow(FEATURES[i], ICONS[i], BASIC_INCLUDED[i]));
        }

        TextView price = new TextView(this);
        price.setText("R$ 16,99/mês");
        price.setTextColor(0xFF9A9A9E);
        price.setTextSize(15);
        price.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams priceLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        priceLp.topMargin = dp(22);
        root.addView(price, priceLp);

        TextView startButton = new TextView(this);
        startButton.setText("START WITH 0 BRL");
        startButton.setTextColor(Color.WHITE);
        startButton.setTextSize(19);
        startButton.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        startButton.setGravity(Gravity.CENTER);
        startButton.setBackground(rounded(0xFFB3001B, 14));
        startButton.setOnClickListener(v -> Toast.makeText(this,
                "Tela demonstrativa — neste APK todas as ferramentas já estão liberadas.",
                Toast.LENGTH_LONG).show());
        LinearLayout.LayoutParams startLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(58));
        startLp.topMargin = dp(14);
        root.addView(startButton, startLp);

        TextView legal = new TextView(this);
        legal.setText("A assinatura é cobrada mensalmente e será renovada automaticamente. "
                + "Cancele a qualquer momento nas configurações do Google Play.\n"
                + "Neste APK a tela é demonstrativa: sem cobrança e com tudo liberado.");
        legal.setTextColor(0xFF6E6E72);
        legal.setTextSize(11);
        legal.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams legalLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        legalLp.topMargin = dp(12);
        root.addView(legal, legalLp);

        setContentView(scroll);
    }

    private View featureRow(String name, String icon, boolean basicIncluded) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(11), 0, dp(11));

        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setTextSize(19);
        iconView.setGravity(Gravity.CENTER);
        iconView.setBackground(rounded(0xFFB3001B, 12));
        row.addView(iconView, new LinearLayout.LayoutParams(dp(44), dp(44)));

        TextView nameView = new TextView(this);
        nameView.setText("  " + name);
        nameView.setTextColor(Color.WHITE);
        nameView.setTextSize(16);
        row.addView(nameView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        row.addView(checkCircle(true), new LinearLayout.LayoutParams(dp(64), ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(checkCircle(basicIncluded), new LinearLayout.LayoutParams(dp(64), ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        return wrapRow(row, lp);
    }

    private View wrapRow(View row, LinearLayout.LayoutParams lp) {
        // Apenas centraliza a linha no layout pai com altura automática
        row.setLayoutParams(lp);
        return row;
    }

    private TextView checkCircle(boolean included) {
        TextView check = new TextView(this);
        check.setText(included ? "✓" : "–");
        check.setTextColor(Color.WHITE);
        check.setTextSize(17);
        check.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        check.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(included ? 0xFFE30613 : 0xFF3A3A3E);
        check.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(34), dp(34));
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        check.setLayoutParams(lp);
        // Centraliza dentro da coluna de 64dp usando um contêiner simples via gravity do texto
        return check;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }
}
