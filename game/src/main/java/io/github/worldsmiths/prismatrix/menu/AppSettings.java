package io.github.worldsmiths.prismatrix.menu;

import io.github.worldsmiths.core.Localization;
import io.github.worldsmiths.core.Save;
import io.github.worldsmiths.core.ui.Button;
import io.github.worldsmiths.core.ui.HBox;
import io.github.worldsmiths.core.ui.Label;
import io.github.worldsmiths.core.ui.Slider;
import io.github.worldsmiths.core.ui.Toggle;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.core.ui.VBox;
import io.github.worldsmiths.prismatrix.PrismatrixTheme;

/** Pure builder for App Settings (locale + music / volume prefs). */
public final class AppSettings {

    public static final String KEY_LOCALE = "locale";
    public static final String KEY_MUSIC = "music";
    public static final String KEY_VOLUME = "volume";

    public static final String ID_BACK = "settings-back";
    public static final String ID_MENU = "settings-menu";
    public static final String ID_TITLE = "settings-title";
    public static final String ID_ROWS = "settings-rows";
    public static final String ID_MUSIC_ROW = "settings-music-row";
    public static final String ID_MUSIC_LABEL = "settings-music-label";
    public static final String ID_MUSIC_TOGGLE = "settings-music-toggle";
    public static final String ID_VOLUME_ROW = "settings-volume-row";
    public static final String ID_VOLUME_LABEL = "settings-volume-label";
    public static final String ID_VOLUME_SLIDER = "settings-volume-slider";
    public static final String ID_LOCALE_TOGGLE = "settings-locale-toggle";

    public static final String LABEL_BACK = "Back";

    public static final String TR_TITLE = "settings.title";
    public static final String TR_MUSIC = "settings.music";
    public static final String TR_VOLUME = "settings.volume";
    public static final String TR_LOCALE_TOGGLE = "settings.locale_toggle";

    private AppSettings() {}

    /**
     * Builds App Settings leaves into {@code kit} from restored {@link Save} values and returns
     * focusable controls.
     */
    public static SettingsLeaves build(UiKit kit, Localization loc, Save save) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        if (loc == null) {
            throw new NullPointerException("loc");
        }
        if (save == null) {
            throw new NullPointerException("save");
        }
        kit.setTheme(PrismatrixTheme.restyle());
        VBox menu = kit.vbox(ID_MENU);
        menu.add(kit.labelKey(ID_TITLE, TR_TITLE));

        boolean musicOn = save.getFloat(KEY_MUSIC, 1f) >= 0.5f;
        float volume = save.getFloat(KEY_VOLUME, 0.5f);

        VBox rows = kit.vbox(ID_ROWS);
        HBox musicRow = kit.hbox(ID_MUSIC_ROW);
        Label musicLabel = kit.labelKey(ID_MUSIC_LABEL, TR_MUSIC);
        Toggle musicToggle = kit.toggle(ID_MUSIC_TOGGLE).checked(musicOn);
        musicRow.add(musicLabel);
        musicRow.add(musicToggle);

        HBox volumeRow = kit.hbox(ID_VOLUME_ROW);
        Label volumeLabel = kit.labelKey(ID_VOLUME_LABEL, TR_VOLUME);
        Slider volumeSlider =
                kit.slider(ID_VOLUME_SLIDER).min(0f).max(1f).step(0.1f).value(volume);
        volumeRow.add(volumeLabel);
        volumeRow.add(volumeSlider);

        rows.add(musicRow);
        rows.add(volumeRow);
        menu.add(rows);

        Button localeToggle = kit.button(ID_LOCALE_TOGGLE, loc.tr(TR_LOCALE_TOGGLE));
        Button back = kit.button(ID_BACK, LABEL_BACK);
        menu.add(localeToggle);
        menu.add(back);

        kit.focusScope().add(musicToggle);
        kit.focusScope().add(volumeSlider);
        kit.focusScope().add(localeToggle);
        kit.focusScope().add(back);
        kit.refreshLocalized(loc);
        return new SettingsLeaves(musicToggle, volumeSlider, localeToggle, back);
    }

    /** Writes music + volume stub floats from live UiKit leaves (no flush). */
    public static void persistPrefs(Save save, Toggle musicToggle, Slider volumeSlider) {
        if (save == null) {
            throw new NullPointerException("save");
        }
        if (musicToggle != null) {
            save.putFloat(KEY_MUSIC, musicToggle.checked() ? 1f : 0f);
        }
        if (volumeSlider != null) {
            save.putFloat(KEY_VOLUME, volumeSlider.value());
        }
    }

    /** App Settings controls after {@link #build(UiKit, Localization, Save)}. */
    public static final class SettingsLeaves {
        public final Toggle musicToggle;
        public final Slider volumeSlider;
        public final Button localeToggle;
        public final Button back;

        SettingsLeaves(
                Toggle musicToggle,
                Slider volumeSlider,
                Button localeToggle,
                Button back) {
            this.musicToggle = musicToggle;
            this.volumeSlider = volumeSlider;
            this.localeToggle = localeToggle;
            this.back = back;
        }
    }
}