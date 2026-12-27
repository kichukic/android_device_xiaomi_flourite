package com.flourite.dolby;

enum Profile {
    DYNAMIC(0, "Dynamic", "Adapts to what you play", R.drawable.ic_dynamic, 0xFF22D3FF, 0xFF7A5CFF),
    MOVIE(1, "Movie", "Wide sound, clear voices", R.drawable.ic_movie, 0xFFFF7A3D, 0xFFE0349A),
    MUSIC(2, "Music", "Full, balanced sound", R.drawable.ic_music, 0xFFB45CFF, 0xFF3D7BFF),
    VOICE(8, "Voice", "Speech comes first", R.drawable.ic_voice, 0xFF2EE6A6, 0xFF1FA2FF),
    CUSTOM(3, "Custom", "Shape the sound yourself", R.drawable.ic_custom, 0xFFFFC83D, 0xFFFF5C7A);

    final int id;
    final String title;
    final String summary;
    final int icon;
    final int from;
    final int to;

    Profile(int id, String title, String summary, int icon, int from, int to) {
        this.id = id;
        this.title = title;
        this.summary = summary;
        this.icon = icon;
        this.from = from;
        this.to = to;
    }

    static Profile byId(int id) {
        for (Profile p : values()) {
            if (p.id == id) return p;
        }
        return null;
    }
}
