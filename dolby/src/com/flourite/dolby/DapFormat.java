package com.flourite.dolby;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

final class DapFormat {
    static final int CMD_SET_PARAM = 5;
    static final int PARAM_VALUES = 5;
    static final int ENABLE = 0;
    static final int PROFILE = 0xA000000;
    static final int RESET_PROFILE = 0xC000000;
    private static final int PROFILE_SETTING = 0x1000000;

    private DapFormat() {}

    static byte[] setInt(int id, int value) {
        return param(id, 1, value);
    }

    static byte[] setSetting(int profile, int setting, int... value) {
        int[] all = new int[value.length + 4];
        all[0] = PROFILE_SETTING;
        all[1] = value.length + 1;
        all[2] = profile;
        all[3] = setting;
        System.arraycopy(value, 0, all, 4, value.length);
        return param(all);
    }

    static int getInt(int id) {
        return PARAM_VALUES + id;
    }

    static int getSetting(int profile, int setting) {
        return PARAM_VALUES + PROFILE_SETTING + (setting << 16) + (profile << 8);
    }

    // effect_param_t: status, param size, value size, param, value
    private static byte[] param(int... value) {
        ByteBuffer buffer = ByteBuffer.allocate(16 + value.length * 4).order(ByteOrder.LITTLE_ENDIAN)
                .putInt(0).putInt(4).putInt(value.length * 4).putInt(PARAM_VALUES);
        for (int v : value) buffer.putInt(v);
        return buffer.array();
    }

    static int readInt(byte[] data) {
        return readInts(data, 1)[0];
    }

    static int[] readInts(byte[] data, int count) {
        int[] out = new int[count];
        ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer().get(out);
        return out;
    }
}
