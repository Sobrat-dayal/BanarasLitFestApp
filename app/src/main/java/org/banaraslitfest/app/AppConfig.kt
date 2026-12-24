package org.banaraslitfest.app

import androidx.compose.ui.graphics.Color

data class NavTab(
    val id: String,
    val label: String,
    val url: String
)

data class MoreLink(
    val id: String,
    val label: String,
    val subtitle: String,
    val url: String
)

object AppConfig {
    const val APP_NAME = "Banaras Lit Fest"
    const val BASE_URL = "https://banaraslitfest.org/"
    const val ALLOWED_HOST = "banaraslitfest.org"

    val NAV_TABS = listOf(
        NavTab(
            id = "home",
            label = "Home",
            url = "https://banaraslitfest.org/"
        ),
        NavTab(
            id = "events",
            label = "Events",
            url = "https://banaraslitfest.org/mini-events"
        ),
        NavTab(
            id = "speakers",
            label = "Speakers",
            url = "https://banaraslitfest.org/speakers"
        ),
        NavTab(
            id = "contact",
            label = "Contact",
            url = "https://banaraslitfest.org/contact-us"
        )
    )

    val MORE_LINKS = listOf(
        MoreLink(
            id = "program",
            label = "Programme",
            subtitle = "Festival schedule & sessions",
            url = "https://banaraslitfest.org/program"
        ),
        MoreLink(
            id = "speakers_2027",
            label = "Speakers 2027",
            subtitle = "5th Edition speaker lineup",
            url = "https://banaraslitfest.org/index.php/speakers-2027"
        ),
        MoreLink(
            id = "about",
            label = "About BLF",
            subtitle = "Story, vision & heritage",
            url = "https://banaraslitfest.org/about-us"
        ),
        MoreLink(
            id = "advisors",
            label = "Advisors",
            subtitle = "Festival advisory board",
            url = "https://banaraslitfest.org/index.php/advisors"
        ),
        MoreLink(
            id = "team",
            label = "BLF Team",
            subtitle = "Organizers & committee",
            url = "https://banaraslitfest.org/blf-team"
        ),
        MoreLink(
            id = "vatayan",
            label = "Vatayan Series",
            subtitle = "Special literary series",
            url = "https://banaraslitfest.org/vatayan-series"
        ),
        MoreLink(
            id = "archive_2026",
            label = "Archive 2026",
            subtitle = "Past edition highlights",
            url = "https://banaraslitfest.org/archive-2026"
        )
    )

    object ThemeColors {
        // Official BLF Brand Palette (clean modern surfaces + BLF vermilion crimson)
        val BrandCrimson = Color(0xFFCC3719)
        val BrandCrimsonDark = Color(0xFFFF6B4A)
        val BrandEspresso = Color(0xFF352218)
        val BrandGoldSoft = Color(0xFFFEE3A7)

        // Light Surfaces
        val LightBackground = Color(0xFFFFFFFF)
        val LightSurface = Color(0xFFFFFFFF)
        val LightNavBar = Color(0xFFFCFBFA)
        val LightNavBorder = Color(0xFFEAE6E1)
        val LightTextPrimary = Color(0xFF1C1917)
        val LightTextMuted = Color(0xFF78716C)

        // Dark Surfaces
        val DarkBackground = Color(0xFF121214)
        val DarkSurface = Color(0xFF1A1A1E)
        val DarkNavBar = Color(0xFF1F1F24)
        val DarkNavBorder = Color(0xFF32323A)
        val DarkTextPrimary = Color(0xFFF5F5F7)
        val DarkTextMuted = Color(0xFFA1A1AA)
    }

    val HIDE_WEB_SELECTORS = listOf(
        "header.site-header",
        "footer.site-footer",
        ".cookie-notice",
        ".cookie-banner"
    )

    // Bottom breathing room so webpage content clears the compact floating dock
    const val WEB_BOTTOM_PADDING_PX = 86
}
