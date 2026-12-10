package dev.atif.greeremote;

import android.app.Activity;
import android.hardware.ConsumerIrManager;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private final GreeProtocol.State state = new GreeProtocol.State();
    private ConsumerIrManager ir;
    private TextView status;
    private TextView display;
    private TextView detail;
    private TextView modelLabel;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ir = (ConsumerIrManager) getSystemService(CONSUMER_IR_SERVICE);
        buildUi();
        update();
        status.setText(ir == null || !ir.hasIrEmitter()
                ? "This phone has no built-in IR emitter. Controls are disabled."
                : "Ready · point the phone at your AC");
    }

    private void buildUi() {
        int background = Color.rgb(245, 248, 247);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(background);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(32), dp(24), dp(32));
        scroll.addView(root);
        TextView title = label("GREE", 32, Color.rgb(12, 108, 80));
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);
        root.addView(label("Air conditioner remote · infrared", 14, Color.DKGRAY));
        status = label("Checking infrared…", 14, Color.DKGRAY);
        status.setPadding(0, dp(20), 0, dp(10));
        root.addView(status);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        panel.setPadding(dp(16), dp(28), dp(16), dp(28));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.WHITE); shape.setCornerRadius(dp(22));
        panel.setBackground(shape);
        root.addView(panel, new LinearLayout.LayoutParams(-1, dp(205)));
        display = label("25°C", 60, Color.rgb(13, 98, 78));
        display.setTypeface(null, Typeface.BOLD);
        panel.addView(display);
        detail = label("COOL · AUTO", 16, Color.DKGRAY);
        panel.addView(detail);

        root.addView(button("Power", () -> { state.power = !state.power; send(); }));
        LinearLayout temps = row(root);
        temps.addView(button("− Temperature", () -> {
            state.temperature = Math.max(16, state.temperature - 1); send();
        }), weight());
        temps.addView(button("+ Temperature", () -> {
            state.temperature = Math.min(30, state.temperature + 1); send();
        }), weight());
        root.addView(button("Mode", () -> {
            GreeProtocol.Mode[] modes = GreeProtocol.Mode.values();
            state.mode = modes[(state.mode.ordinal() + 1) % modes.length]; send();
        }));
        root.addView(button("Fan: Auto → Low → Medium → High", () -> {
            state.fan = (state.fan + 1) % 4; send();
        }));
        LinearLayout toggles = row(root);
        toggles.addView(button("Swing", () -> { state.swing = !state.swing; send(); }), weight());
        toggles.addView(button("Turbo", () -> { state.turbo = !state.turbo; send(); }), weight());
        LinearLayout extras = row(root);
        extras.addView(button("Sleep", () -> { state.sleep = !state.sleep; send(); }), weight());
        extras.addView(button("Light", () -> { state.light = !state.light; send(); }), weight());
        modelLabel = label("", 14, Color.DKGRAY);
        modelLabel.setPadding(0, dp(18), 0, dp(4));
        root.addView(modelLabel);
        root.addView(button("Change remote model", () -> {
            state.model = state.model == GreeProtocol.Model.YAW1F
                    ? GreeProtocol.Model.YBOFB : GreeProtocol.Model.YAW1F;
            update(); status.setText("Remote model selected. Press Power to test.");
        }));
        root.addView(label("IR has no feedback. The screen shows the last settings sent, not the AC's measured state.",
                12, Color.DKGRAY));
        setContentView(scroll);
    }

    private void send() {
        update();
        if (ir == null || !ir.hasIrEmitter()) {
            status.setText("Cannot send: this phone has no IR emitter.");
            return;
        }
        try {
            boolean supports38k = false;
            ConsumerIrManager.CarrierFrequencyRange[] ranges = ir.getCarrierFrequencies();
            if (ranges != null) for (ConsumerIrManager.CarrierFrequencyRange range : ranges)
                if (range.getMinFrequency() <= GreeProtocol.CARRIER_HZ
                        && range.getMaxFrequency() >= GreeProtocol.CARRIER_HZ) supports38k = true;
            if (!supports38k) { status.setText("This IR emitter does not report support for 38 kHz."); return; }
            ir.transmit(GreeProtocol.CARRIER_HZ, GreeProtocol.toPattern(GreeProtocol.encode(state)));
            status.setText("Signal sent · " + state.model.name());
        } catch (RuntimeException e) {
            status.setText("Could not send IR signal: " + e.getClass().getSimpleName());
        }
    }

    private void update() {
        display.setText(state.power ? state.temperature + "°C" : "OFF");
        String[] fans = {"AUTO", "LOW", "MED", "HIGH"};
        detail.setText(state.mode.name() + " · " + fans[state.mode == GreeProtocol.Mode.DRY ? 1 : state.fan]
                + (state.swing ? " · SWING" : ""));
        modelLabel.setText("Remote profile: " + state.model.name());
    }

    private LinearLayout row(LinearLayout root) {
        LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(row, new LinearLayout.LayoutParams(-1, -2)); return row;
    }
    private LinearLayout.LayoutParams weight() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(56), 1);
        p.setMargins(dp(3), dp(3), dp(3), dp(3)); return p;
    }
    private Button button(String name, Runnable action) {
        Button button = new Button(this);
        button.setText(name); button.setAllCaps(false);
        button.setTextColor(Color.rgb(10, 72, 59));
        button.setOnClickListener(v -> action.run());
        return button;
    }
    private TextView label(String value, int size, int colour) {
        TextView label = new TextView(this);
        label.setText(value); label.setTextSize(size); label.setTextColor(colour);
        label.setGravity(Gravity.CENTER_HORIZONTAL); return label;
    }
    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }
}
