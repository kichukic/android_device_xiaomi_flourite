package com.flourite.dolby;

/** Per-profile engine settings and their parameter ids. */
enum Setting {
    HEADPHONE_SURROUND(101),
    SPEAKER_SURROUND(102),
    VOLUME_LEVELER(103),
    EQUALIZER(104),
    DIALOGUE(105),
    DIALOGUE_AMOUNT(108);

    final int id;

    Setting(int id) {
        this.id = id;
    }
}
