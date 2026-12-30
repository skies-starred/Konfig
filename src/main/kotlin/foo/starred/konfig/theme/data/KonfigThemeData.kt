package foo.starred.konfig.theme.data

import foo.starred.konfig.theme.base.IThemeColorScheme
import foo.starred.konfig.theme.impl.catppuccin.MochaColorScheme
import foo.starred.konfig.theme.impl.rosepine.RosePineColorScheme

data class KonfigThemeData(
    val text: IThemeColorScheme = MochaColorScheme.Text,
    val subtext0: IThemeColorScheme = MochaColorScheme.Subtext0,
    val subtext1: IThemeColorScheme = MochaColorScheme.Subtext1,
    val base: IThemeColorScheme = MochaColorScheme.Base,
    val mantle: IThemeColorScheme = MochaColorScheme.Mantle,
    val crust: IThemeColorScheme = MochaColorScheme.Crust,
    val surface0: IThemeColorScheme = MochaColorScheme.Surface0,
    val surface1: IThemeColorScheme = MochaColorScheme.Surface1,
    val accent: IThemeColorScheme = MochaColorScheme.Lavender,
    val highlight: IThemeColorScheme = MochaColorScheme.Peach,
    val positive: IThemeColorScheme = MochaColorScheme.Green,
    val negative: IThemeColorScheme = MochaColorScheme.Red
) {
    companion object {
        fun mocha(accent: IThemeColorScheme = MochaColorScheme.Lavender): KonfigThemeData {
            return KonfigThemeData(accent = accent)
        }

        fun rosePine(accent: IThemeColorScheme = RosePineColorScheme.Iris): KonfigThemeData {
            return KonfigThemeData(
                text = RosePineColorScheme.Text,
                subtext0 = RosePineColorScheme.Muted,
                subtext1 = RosePineColorScheme.Subtle,
                base = RosePineColorScheme.Base,
                mantle = RosePineColorScheme.Surface,
                crust = RosePineColorScheme.Base,
                surface0 = RosePineColorScheme.Overlay,
                surface1 = RosePineColorScheme.HighlightHigh,
                accent = accent,
                highlight = RosePineColorScheme.Gold,
                positive = RosePineColorScheme.Foam,
                negative = RosePineColorScheme.Love
            )
        }
    }
}
