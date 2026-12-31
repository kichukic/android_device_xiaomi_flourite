package com.flourite.dolby;

/** Per-profile engine settings and their parameter ids. */
enum Setting {
    HEADPHONE_SURROUND(101),
    SPEAKER_SURROUND(102),
    VOLUME_LEVELER(103),
    EQUALIZER(104),
    DIALOGUE(105),
    DIALOGUE_AMOUNT(108),
    BASS(111, true),
    HEADPHONE_WIDTH(113, true);

    final int id;
    /** Not every engine has it. */
    final boolean optional;

    Setting(int id) {
        this(id, false);
    }

    Setting(int id, boolean optional) {
        this.id = id;
        this.optional = optional;
    }
}
