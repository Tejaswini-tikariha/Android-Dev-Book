package book.ui

actual fun platformPrefersReducedMotion(): Boolean {
    val os = System.getProperty("os.name").orEmpty()
    if (!os.contains("win", ignoreCase = true)) return false
    return windowsAnimationsDisabled()
}

private fun windowsAnimationsDisabled(): Boolean = runCatching {
    val script = """
        Add-Type -Namespace BookMotion -Name Native -MemberDefinition '[DllImport("user32.dll")] public static extern bool SystemParametersInfo(uint uiAction, uint uiParam, ref bool pvParam, uint fWinIni);'
        ${'$'}enabled = ${'$'}true
        [void][BookMotion.Native]::SystemParametersInfo(0x1042, 0, [ref]${'$'}enabled, 0)
        if (${'$'}enabled) { 'motion' } else { 'reduced' }
    """.trimIndent()
    val process = ProcessBuilder("powershell", "-NoProfile", "-NonInteractive", "-Command", script)
        .redirectErrorStream(true)
        .start()
    val output = process.inputStream.bufferedReader().readText()
    process.waitFor()
    output.contains("reduced")
}.getOrDefault(false)
