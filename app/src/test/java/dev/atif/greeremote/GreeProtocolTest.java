package dev.atif.greeremote;

import java.util.Arrays;

/** Run with scripts/test-protocol.sh, without Android SDK. */
public final class GreeProtocolTest {
    public static void main(String[] args) {
        GreeProtocol.State state = new GreeProtocol.State();
        state.power = true;
        byte[] bytes = GreeProtocol.encode(state);
        check(Arrays.equals(bytes, new byte[]{0x09, 0x09, 0x60, 0x50, 0, 0x20, 0, (byte) 0xE0}),
                "Cool 25 °C state does not match expected bytes");
        int[] pattern = GreeProtocol.toPattern(bytes);
        check(pattern.length == 140, "Expected header + 64 bits + marker + two footer marks");
        check(pattern[0] == 9000 && pattern[1] == 4500, "Wrong header");
        check(pattern[2] == 620 && pattern[3] == 1600, "Byte must start LSB first");
        check(pattern[66] == 620 && pattern[67] == 540, "Wrong marker first bit");
        check(pattern[72] == 620 && pattern[73] == 19980, "Wrong inter-block gap");
        check(pattern[138] == 620 && pattern[139] == 19980, "Wrong final footer");
        state.mode = GreeProtocol.Mode.DRY; state.fan = 3;
        check((GreeProtocol.encode(state)[0] & 0x30) == 0x10, "Dry must use low fan");
        state.mode = GreeProtocol.Mode.AUTO; state.temperature = 17;
        check((GreeProtocol.encode(state)[1] & 0x0F) == 9, "Auto should use 25 °C");
        System.out.println("Protocol checks passed");
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}

