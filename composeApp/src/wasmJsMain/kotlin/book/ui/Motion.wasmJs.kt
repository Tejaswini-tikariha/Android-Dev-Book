package book.ui

actual fun platformPrefersReducedMotion(): Boolean = prefersReducedMotion()

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun prefersReducedMotion(): Boolean =
    js("window.matchMedia('(prefers-reduced-motion: reduce)').matches")
