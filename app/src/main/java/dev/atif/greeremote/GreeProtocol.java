package dev.atif.greeremote;

import java.util.ArrayList;
import java.util.List;

/** 64-bit Gree protocol: 8 state bytes, LSB first per byte, two 4-byte blocks. */
public final class GreeProtocol {
    public enum Mode { AUTO(0), COOL(1), DRY(2), FAN(3), HEAT(4);
        public final int code;
        Mode(int code) { this.code = code; }
    }
    public enum Model { YAW1F, YBOFB }
    public static final int CARRIER_HZ = 38_000;

    public static final class State {
        public boolean power = false;
        public int temperature = 25;
        public Mode mode = Mode.COOL;
        public int fan = 0; // 0 auto, 1 low, 2 medium, 3 high
        public boolean swing = false;
        public boolean sleep = false;
        public boolean turbo = false;
        public boolean light = true;
        public Model model = Model.YAW1F;
    }

    private GreeProtocol() { }

    public static byte[] encode(State state) {
        if (state.mode == null || state.model == null) throw new IllegalArgumentException("Mode and model are required");
        if (state.temperature < 16 || state.temperature > 30) throw new IllegalArgumentException("Temperature must be 16–30 °C");
        if (state.fan < 0 || state.fan > 3) throw new IllegalArgumentException("Fan must be 0–3");
        int fan = state.mode == Mode.DRY ? 1 : state.fan;
        int temp = state.mode == Mode.AUTO ? 25 : state.temperature;
        byte[] data = new byte[8];
        data[0] = (byte) (state.mode.code | (state.power ? 0x08 : 0)
                | (fan << 4) | (state.swing ? 0x40 : 0) | (state.sleep ? 0x80 : 0));
        data[1] = (byte) (temp - 16);
        data[2] = (byte) ((state.turbo ? 0x10 : 0) | (state.light ? 0x20 : 0)
                | (state.power && state.model == Model.YAW1F ? 0x40 : 0));
        data[3] = 0x50;
        data[4] = (byte) (state.swing ? 1 : 0);
        data[5] = 0x20; // documented reserved bits 0b100 at positions 3..5
        int sum = 10;
        for (int i = 0; i < 4; i++) sum += data[i] & 0x0F;
        for (int i = 4; i < 7; i++) sum += (data[i] & 0xF0) >>> 4;
        data[7] = (byte) ((sum & 0x0F) << 4);
        return data;
    }

    public static int[] toPattern(byte[] data) {
        if (data == null || data.length != 8) throw new IllegalArgumentException("Expected eight bytes");
        List<Integer> pulse = new ArrayList<>();
        pulse.add(9000); pulse.add(4500);
        for (int i = 0; i < 4; i++) appendByte(pulse, data[i]);
        // Mid-block marker 0b010, most-significant bit first.
        appendBit(pulse, false); appendBit(pulse, true); appendBit(pulse, false);
        pulse.add(620); pulse.add(19980);
        for (int i = 4; i < 8; i++) appendByte(pulse, data[i]);
        pulse.add(620); pulse.add(19980);
        int[] result = new int[pulse.size()];
        for (int i = 0; i < result.length; i++) result[i] = pulse.get(i);
        return result;
    }

    private static void appendByte(List<Integer> pulse, byte value) {
        for (int bit = 0; bit < 8; bit++) appendBit(pulse, ((value >>> bit) & 1) != 0);
    }

    private static void appendBit(List<Integer> pulse, boolean one) {
        pulse.add(620);
        pulse.add(one ? 1600 : 540);
    }
}
