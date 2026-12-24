package org.banaraslitfest.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import org.banaraslitfest.app.ui.components.FestivalWebView
import org.banaraslitfest.app.ui.theme.BanarasLitFestTheme

class MainActivity : ComponentActivity() {

    private var filePathCallback: ValueCallback<Array<Uri>>? = null

    private val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uris = if (result.resultCode == Activity.RESULT_OK) {
            WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
        } else {
            null
        }
        filePathCallback?.onReceiveValue(uris)
        filePathCallback = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            BanarasLitFestTheme {
                BanarasLitFestAppScreen(
                    onLaunchFileChooser = { callback, intent ->
                        filePathCallback?.onReceiveValue(null)
                        filePathCallback = callback
                        fileChooserLauncher.launch(intent)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BanarasLitFestAppScreen(
    onLaunchFileChooser: (ValueCallback<Array<Uri>>, Intent) -> Unit
) {
    val context = LocalContext.current
    val darkTheme = isSystemInDarkTheme()

    var webView by remember { mutableStateOf<WebView?>(null) }
    var currentTitle by remember { mutableStateOf(AppConfig.APP_NAME) }
    var currentUrl by remember { mutableStateOf(AppConfig.BASE_URL) }
    var progress by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var lastBackPressTime by remember { mutableLongStateOf(0L) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    BackHandler {
        when {
            showMoreSheet -> showMoreSheet = false
            webView?.canGoBack() == true -> webView?.goBack()
            else -> {
                val now = System.currentTimeMillis()
                if (now - lastBackPressTime < 2000L) {
                    (context as? Activity)?.finish()
                } else {
                    lastBackPressTime = now
                    Toast.makeText(context, "Press back again to exit", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Full-screen live website view (no top URL/navigation bar)
        FestivalWebView(
            initialUrl = AppConfig.BASE_URL,
            modifier = Modifier.fillMaxSize(),
            onWebViewReady = { webView = it },
            onTitleChanged = { currentTitle = it },
            onUrlChanged = { url ->
                currentUrl = url
                val normalized = url.trimEnd('/').lowercase()
                val matched = AppConfig.NAV_TABS.indexOfFirst { tab ->
                    val tabNorm = tab.url.trimEnd('/').lowercase()
                    normalized == tabNorm || (tab.id != "home" && normalized.startsWith(tabNorm))
                }
                selectedTabIndex = if (matched >= 0) matched else 4
            },
            onProgressChanged = { progress = it },
            onCanGoBackChanged = { canGoBack = it },
            onFileChooserRequested = onLaunchFileChooser
        )

        // Slim top edge loading bar (visible only while page is loading)
        AnimatedVisibility(
            visible = progress in 1..99,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = Color.Transparent
            )
        }

        // Sleek, narrower floating pill bottom dock
        FloatingBottomDock(
            selectedTabIndex = selectedTabIndex,
            darkTheme = darkTheme,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            onTabSelected = { index ->
                selectedTabIndex = index
                val targetUrl = AppConfig.NAV_TABS[index].url
                webView?.loadUrl(targetUrl)
            },
            onMoreClick = { showMoreSheet = true }
        )

        // Material 3 "More" navigation sheet with all BLF website sections + Reload & Share
        if (showMoreSheet) {
            ModalBottomSheet(
                onDismissRequest = { showMoreSheet = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                MoreNavigationSheetContent(
                    onNavigate = { url ->
                        showMoreSheet = false
                        selectedTabIndex = 4
                        webView?.loadUrl(url)
                    },
                    onReload = {
                        showMoreSheet = false
                        webView?.clearCache(true)
                        webView?.reload()
                    },
                    onShare = {
                        showMoreSheet = false
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, currentTitle)
                            putExtra(Intent.EXTRA_TEXT, "$currentTitle\n$currentUrl")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                    }
                )
            }
        }
    }
}

@Composable
private fun FloatingBottomDock(
    selectedTabIndex: Int,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    onTabSelected: (Int) -> Unit,
    onMoreClick: () -> Unit
) {
    val dockContainerColor = if (darkTheme) {
        AppConfig.ThemeColors.DarkNavBar
    } else {
        AppConfig.ThemeColors.LightNavBar
    }
    val dockBorderColor = if (darkTheme) {
        AppConfig.ThemeColors.DarkNavBorder
    } else {
        AppConfig.ThemeColors.LightNavBorder
    }
    val activeColor = MaterialTheme.colorScheme.primary
    val activePillBg = activeColor.copy(alpha = if (darkTheme) 0.18f else 0.11f)
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(28.dp),
        color = dockContainerColor,
        shadowElevation = 10.dp,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, dockBorderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppConfig.NAV_TABS.forEachIndexed { index, tab ->
                val selected = selectedTabIndex == index
                val icon = tabIcon(tab.id, selected)
                DockNavItem(
                    label = tab.label,
                    icon = icon,
                    selected = selected,
                    activeColor = activeColor,
                    activePillBg = activePillBg,
                    inactiveColor = inactiveColor,
                    modifier = Modifier.weight(1f),
                    onClick = { onTabSelected(index) }
                )
            }

            // 5th item: More button to navigate all other sections of banaraslitfest.org
            DockNavItem(
                label = "More",
                icon = if (selectedTabIndex == 4) Icons.Rounded.GridView else Icons.Outlined.GridView,
                selected = selectedTabIndex == 4,
                activeColor = activeColor,
                activePillBg = activePillBg,
                inactiveColor = inactiveColor,
                modifier = Modifier.weight(1f),
                onClick = onMoreClick
            )
        }
    }
}

@Composable
private fun DockNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    activeColor: Color,
    activePillBg: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tint = if (selected) activeColor else inactiveColor
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(if (selected) activePillBg else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 5.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 11.sp
        )
    }
}

@Composable
private fun MoreNavigationSheetContent(
    onNavigate: (String) -> Unit,
    onReload: () -> Unit,
    onShare: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
    ) {
        Text(
            text = "Explore Banaras Lit Fest",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Jump directly to any section on banaraslitfest.org",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(14.dp))

        AppConfig.MORE_LINKS.forEach { link ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onNavigate(link.url) }
                    .padding(horizontal = 10.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = moreLinkIcon(link.id),
                            contentDescription = link.label,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = link.label,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = link.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AssistChip(
                onClick = onReload,
                label = { Text("Refresh Live Page") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh",
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
            AssistChip(
                onClick = onShare,
                label = { Text("Share Page") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share",
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
        }
    }
}

private fun tabIcon(tabId: String, selected: Boolean): ImageVector = when (tabId) {
    "home" -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    "events" -> if (selected) Icons.Rounded.Event else Icons.Outlined.Event
    "speakers" -> if (selected) Icons.Rounded.RecordVoiceOver else Icons.Outlined.RecordVoiceOver
    "contact" -> if (selected) Icons.Rounded.Mail else Icons.Outlined.MailOutline
    else -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
}

private fun moreLinkIcon(linkId: String): ImageVector = when (linkId) {
    "program" -> Icons.Outlined.CalendarMonth
    "speakers_2027" -> Icons.Outlined.RecordVoiceOver
    "about" -> Icons.Outlined.Info
    "advisors" -> Icons.Outlined.WorkspacePremium
    "team" -> Icons.Outlined.Groups
    "vatayan" -> Icons.Outlined.AutoStories
    "archive_2026" -> Icons.Outlined.HistoryEdu
    else -> Icons.Outlined.AutoStories
}
