package com.anindra.messages.ui

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FloatingChatChromeTest {
    private val root: File by lazy {
        generateSequence(File("").absoluteFile) { it.parentFile }
            .first { File(it, "app/src/main").isDirectory }
    }

    private val chat: String by lazy {
        File(root, "app/src/main/java/com/anindra/messages/ui/ChatScreen.kt").readText()
    }

    private val activity: String by lazy {
        File(root, "app/src/main/java/com/anindra/messages/MainActivity.kt").readText()
    }

    private val previews: String by lazy {
        File(root, "app/src/debug/java/com/anindra/messages/ui/previews/ChatPreviews.kt").readText()
    }

    private val versions: String by lazy {
        File(root, "gradle/libs.versions.toml").readText()
    }

    private val appBuild: String by lazy {
        File(root, "app/build.gradle.kts").readText()
    }

    private val mmsBuild: String by lazy {
        File(root, "mms/build.gradle.kts").readText()
    }

    @Test
    fun discussionHeaderUsesARoundedContainerAndLeftParticipantPill() {
        val overlay = chat.substringAfter("internal fun FloatingChatHeader(")
            .substringBefore("internal fun MessageSelectionToolbar(")
        val toolbar = chat.substringAfter("internal fun ChatTopBar(")
            .substringBefore("internal fun ChatMessageList(")

        assertTrue(overlay.contains("Surface("))
        assertTrue(overlay.contains("shape = RoundedCornerShape(28.dp)"))
        assertTrue(overlay.contains("color = MaterialTheme.colorScheme.surfaceContainer"))
        assertTrue(overlay.contains("shadowElevation = 4.dp"))
        assertTrue(toolbar.contains("TopAppBar("))
        assertFalse(toolbar.contains("CenterAlignedTopAppBar("))
        assertTrue(toolbar.contains("containerColor = Color.Transparent"))
        assertTrue(toolbar.contains("windowInsets = if (showBackButton)"))
        assertTrue(toolbar.contains("WindowInsets(0, 0, 0, 0)"))
        assertTrue(toolbar.contains("shape = RoundedCornerShape(24.dp)"))
        assertTrue(toolbar.contains("color = MaterialTheme.colorScheme.surfaceContainerHigh"))
        assertTrue(toolbar.contains("size = 32.dp"))
        assertTrue(toolbar.contains("Column(modifier = Modifier.widthIn(max = 148.dp))"))
        assertFalse(toolbar.contains("weight(1f, fill = false)"))
        assertTrue(toolbar.contains("\"title left=\$left top=\$top right=\$right bottom=\$bottom\""))
    }

    @Test
    fun selectionToolbarUsesConnectedActionsAndExpressiveSelectionShapes() {
        val toolbar = chat.substringAfter("private data class SelectionToolbarAction(")
            .substringBefore("internal fun ChatSearchBar(")

        assertTrue(toolbar.contains("ConnectedSelectionActionButton("))
        assertTrue(toolbar.contains("selected = false"))
        assertTrue(toolbar.contains("collectIsPressedAsState()"))
        assertTrue(toolbar.contains("Arrangement.spacedBy(ConnectedButtonGroupLayout.GAP)"))
        assertTrue(toolbar.contains("color = MaterialTheme.colorScheme.primary"))
        assertTrue(toolbar.contains("contentColor = MaterialTheme.colorScheme.onPrimary"))
        assertTrue(toolbar.contains("shape = MaterialShapes.Gem.toShape()"))
        assertTrue(toolbar.contains("shape = MaterialShapes.Cookie6Sided.toShape()"))
        assertTrue(toolbar.contains("actions.forEachIndexed"))
        assertFalse(toolbar.contains("val backdropRoot = LocalView.current.rootView"))
        assertTrue(toolbar.contains("ChatClassicMenuItem("))
        assertTrue(toolbar.contains("segmentedListPosition(itemIndex++, itemCount)"))
        assertTrue(toolbar.contains("position = nextMenuPosition()"))
        assertTrue(toolbar.contains("onOverflowAnchorPositioned("))
        assertFalse(toolbar.contains("DropdownMenu("))
        assertTrue(chat.contains("DropdownMenuItem("))
        assertFalse(toolbar.contains("var itemOrder = 0"))
        assertTrue(toolbar.contains("focusManager.clearFocus(force = true)"))
        assertTrue(toolbar.contains("awaitChatMenuPlacement("))
        assertTrue(toolbar.contains("Icons.Rounded.SelectAll"))
        assertTrue(toolbar.contains("Icons.Rounded.TextFields"))
        assertTrue(toolbar.contains("Icons.Rounded.Download"))
        assertTrue(toolbar.contains("Icons.Rounded.Share"))
        assertTrue(toolbar.contains("Icons.Rounded.Info"))
        assertTrue(toolbar.contains("Icons.Rounded.LockOpen"))
        assertFalse(toolbar.contains("IconButton("))
        assertFalse(toolbar.contains("TopAppBar("))
    }

    @Test
    fun callAndOverflowRemainASplitButtonWhileBothMenusUseOneClassicGlassCard() {
        val menuItem = chat.substringAfter("private fun ChatClassicMenuItem(")
            .substringBefore("internal fun ChatTopBar(")
        val toolbar = chat.substringAfter("internal fun ChatTopBar(")
            .substringBefore("internal fun ChatMessageList(")
        val menuOverlay = toolbar.substringAfter("private fun ChatInWindowMenuOverlay(")
            .substringBefore("private fun ChatConversationOverflowMenu(")

        val call = toolbar.indexOf("Icons.Rounded.Call")
        val overflow = toolbar.indexOf("Icons.Rounded.MoreVert")
        val menu = toolbar.indexOf("private fun ChatConversationOverflowMenu(")
        assertTrue(call >= 0 && call < overflow && overflow < menu)
        assertTrue(toolbar.contains("SplitButtonLayout("))
        assertTrue(toolbar.contains("SplitButtonDefaults.TonalLeadingButton("))
        assertTrue(toolbar.contains("SplitButtonDefaults.TonalTrailingButton("))
        assertTrue(toolbar.contains("checked = menuOpen"))
        assertTrue(toolbar.contains("focusManager.clearFocus(force = true)"))
        assertTrue(toolbar.contains("awaitChatMenuPlacement("))
        assertTrue(toolbar.contains("onMenuToggle()"))
        assertTrue(toolbar.contains("SplitButtonDefaults.LeadingIconSize"))
        assertTrue(toolbar.contains("SplitButtonDefaults.TrailingIconSize"))
        assertTrue(toolbar.contains("private fun ChatInWindowMenuOverlay("))
        assertTrue(toolbar.contains("BoxWithConstraints(Modifier.fillMaxSize())"))
        assertTrue(toolbar.contains("DynamicBackdropMotionTracker { menuScrollState.value }"))
        assertTrue(menuOverlay.contains("var menuVisible by remember { mutableStateOf(false) }"))
        assertTrue(menuOverlay.contains("LaunchedEffect(Unit) { menuVisible = true }"))
        assertTrue(menuOverlay.contains("AnimatedVisibility("))
        assertTrue(menuOverlay.contains("visible = menuVisible"))
        assertTrue(menuOverlay.contains("fadeIn("))
        assertTrue(menuOverlay.contains("scaleIn("))
        assertTrue(menuOverlay.contains("initialScale = 0.86f"))
        assertTrue(menuOverlay.contains("TransformOrigin(1f, 0f)"))
        assertTrue(menuOverlay.contains("motionSpring(reduceMotion)"))
        assertTrue(menuOverlay.contains("TranslucentBackdropSurface("))
        assertTrue(menuOverlay.contains("shape = menuShape"))
        assertTrue(menuOverlay.contains("RoundedCornerShape(20.dp)"))
        assertTrue(menuOverlay.contains("tint = MaterialTheme.colorScheme.secondaryContainer"))
        assertFalse(menuOverlay.contains("tint = settingsCardTint()"))
        assertTrue(toolbar.contains("DynamicBackdropLayer.SHEET_FLOATING_CONTENT"))
        assertTrue(toolbar.contains(".widthIn(min = 220.dp, max = 280.dp)"))
        assertTrue(toolbar.contains(".verticalScroll(menuScrollState)"))
        assertTrue(toolbar.contains(".padding(8.dp)"))
        assertTrue(toolbar.contains("Arrangement.spacedBy(SettingsLayout.ROW_GAP)"))
        assertTrue(toolbar.contains("segmentedListPosition(itemIndex++, itemCount)"))
        assertTrue(toolbar.contains("position = nextMenuPosition()"))
        assertTrue(toolbar.contains("ChatClassicMenuItem("))
        assertFalse(toolbar.contains("ChatFabMenuItem("))
        assertFalse(toolbar.contains("DropdownMenu("))
        assertTrue(chat.contains("DropdownMenuItem("))
        assertFalse(toolbar.contains("val backdropRoot = LocalView.current.rootView"))
        assertTrue(menuItem.contains("DropdownMenuItem("))
        assertTrue(menuItem.contains("position: RowPosition"))
        assertTrue(menuItem.contains("TranslucentBackdropSurface("))
        assertTrue(menuItem.contains("shape = segmentedListShape(position)"))
        assertTrue(menuItem.contains("tint = settingsCardTint()"))
        assertTrue(menuItem.contains("blurEnabled = false"))
        assertTrue(menuItem.contains("tintAlpha = LocalSettingsCardAlpha.current"))
        assertTrue(menuItem.contains("style = MaterialTheme.typography.bodyLarge"))
        assertTrue(menuItem.contains("leadingIcon = icon"))
        assertTrue(menuItem.contains("trailingIcon = trailing"))
        assertTrue(menuItem.contains("contentPadding = PaddingValues(horizontal = 16.dp)"))
        assertFalse(menuItem.contains("delay(order * 45L)"))
        assertFalse(menuItem.contains(".dynamicBackdropEffect("))
        assertFalse(menuItem.contains("shape = CircleShape"))
        assertTrue(chat.contains("onMenuToggle = { menuOpen = !menuOpen }"))
        assertTrue(chat.contains("onMenuAnchorPositioned = { menuAnchorEnd = it }"))
        assertTrue(chat.contains("ChatInWindowMenuOverlay("))
        assertTrue(chat.contains("ChatConversationOverflowMenu("))
        assertTrue(chat.contains("MessageSelectionOverflowMenu("))
        assertFalse(chat.contains("DropdownMenu("))
        assertTrue(chat.contains("A DropdownMenu is an Android popup with a separate"))
        assertTrue(chat.contains("private suspend fun awaitChatMenuPlacement("))
        assertTrue(chat.contains("snapshotFlow { imeInsets.getBottom(density) }"))
        assertTrue(chat.contains("withFrameNanos { }"))
        assertTrue(chat.contains("onLongPress = {\n                                // Selection replaces"))
        assertTrue(toolbar.contains("\"split left=\$left top=\$top right=\$right bottom=\$bottom\""))
        assertTrue(versions.contains("material3 = \"1.5.0\""))
        assertTrue(
            versions.contains(
                "androidx-material3 = { group = \"androidx.compose.material3\", " +
                    "name = \"material3\", version.ref = \"material3\" }"
            )
        )
    }

    @Test
    fun dynamicGlassUsesTheSameMiuixLayerBackdropAsBakaSuManager() {
        val blur = File(
            root,
            "app/src/main/java/com/anindra/messages/ui/DynamicBackdropBlur.kt"
        ).readText()

        assertTrue(versions.contains("miuix = \"0.9.5-rc02\""))
        assertTrue(versions.contains("name = \"miuix-blur-android\""))
        assertTrue(appBuild.contains("implementation(libs.miuix.blur)"))
        assertFalse(appBuild.contains("implementation(libs.haze)"))
        assertTrue(blur.contains("rememberLayerBackdrop("))
        assertTrue(blur.contains("graph.registerSource(owner, layer, backdrop)"))
        assertTrue(blur.contains("const val SHEET_BACKGROUND = 5.5f"))
        assertTrue(blur.contains("source.layer <= DynamicBackdropLayer.SHEET_CONTENT"))
        assertTrue(blur.contains("source.zIndex <= DynamicBackdropLayer.SHEET_CONTENT"))
        assertTrue(blur.contains("HazeInputSharing.Never"))
        assertTrue(blur.contains("HazePerformanceMode.Quality"))
        assertFalse(blur.contains("val sheetFallback ="))
        assertTrue(blur.contains("downscaleFactor: Float"))
        assertTrue(blur.contains("override val backdropCoordinates: LayoutCoordinates?"))
        assertTrue(blur.contains("textureBlurEffect("))
        assertTrue(blur.contains("noiseCoefficient = BlurDefaults.NoiseCoefficient"))
        assertFalse(blur.contains("noiseCoefficient = 0f"))
        assertFalse(blur.contains("if (layer == DynamicBackdropLayer.SHEET)"))
        assertFalse(blur.contains("downscaleFactor = 1"))
        assertFalse(blur.contains("import androidx.compose.ui.graphics.BlurEffect"))
    }

    @Test
    fun material3AndMiuixCompileAgainstTheirRequiredAndroidApi() {
        listOf(appBuild, mmsBuild).forEach { build ->
            assertTrue(build.contains("compileSdk {"))
            assertTrue(build.contains("version = release(37)"))
            assertTrue(build.contains("minorApiLevel = 2"))
        }
        assertTrue(appBuild.contains("targetSdk = 36"))
    }

    @Test
    fun previewsCoverClosedAndOpenHeaderMenuStates() {
        val preview = previews.substringAfter("private fun ChatTopBarPreview()")
            .substringBefore("private fun ChatSearchBarPreview()")

        assertTrue(preview.contains("menuOpen = false"))
        assertTrue(preview.contains("menuOpen = true"))
        assertTrue(preview.split("FloatingChatHeader {").size - 1 >= 2)
    }

    @Test
    fun composerGroupsTheInputAndVoiceButtonInsideARoundedRectangle() {
        val composer = chat.substringAfter("internal fun InputBar(")
            .substringBefore("internal fun SuggestionChips(")

        assertTrue(composer.contains(".padding(horizontal = 12.dp, vertical = 8.dp)"))
        assertTrue(composer.contains("shape = RoundedCornerShape(28.dp)"))
        assertTrue(composer.contains("color = MaterialTheme.colorScheme.inputPill"))
        assertTrue(composer.contains("shape = RoundedCornerShape(32.dp)"))
        assertTrue(composer.contains("color = MaterialTheme.colorScheme.surfaceContainer,"))
        assertTrue(composer.contains("shadowElevation = 4.dp"))
        assertTrue(composer.contains("modifier = Modifier.fillMaxWidth().padding(4.dp)"))
    }

    @Test
    fun messagesUseTheFullViewportBehindTheFloatingChrome() {
        val screen = chat.substringAfter("fun ChatScreen(")
            .substringBefore("internal fun FloatingChatHeader(")
        val bottomBar = screen.substringAfter("bottomBar = {")
            .substringBefore(") { padding ->")

        assertTrue(screen.contains("Scaffold(\n        modifier = Modifier.fillMaxSize()"))
        assertTrue(screen.contains("DynamicBackdropLayer.SHEET_BACKGROUND"))
        assertTrue(screen.contains("DynamicBackdropLayer.SHEET_CONTENT"))
        assertTrue(
            screen.contains(
                ") { padding ->\n" +
                    "        Box(\n" +
                    "            Modifier\n" +
                    "                .fillMaxSize()\n" +
                    "                .dynamicBackdropSource("
            )
        )
        assertFalse(screen.contains(".fillMaxSize().padding(padding)"))
        assertTrue(screen.contains("top = padding.calculateTopPadding() + 12.dp"))
        assertTrue(screen.contains("bottom = padding.calculateBottomPadding() + 12.dp"))
        assertTrue(bottomBar.contains("Modifier.navigationBarsPadding()"))
        assertFalse(
            bottomBar.substringBefore("AnimatedVisibility(").contains(".background(")
        )
    }

    @Test
    fun conversationSheetDoesNotShowARedundantBackButton() {
        assertTrue(activity.contains("showBackButton = !chatUsesSheet"))
        assertTrue(chat.contains("if (showBackButton) {\n                IconButton(onClick = onBack)"))
        assertFalse(activity.contains("showBackButton = false"))
    }

    @Test
    fun floatingBoundsRemainObservableForDeviceRegression() {
        assertTrue(chat.contains("\"header left=\$left top=\$top right=\$right bottom=\$bottom\""))
        assertTrue(chat.contains("\"composer left=\$left top=\$top right=\$right bottom=\$bottom\""))
        assertTrue(chat.contains("\"messages top=\$top bottom=\$bottom\""))
    }
}
