package book.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

expect fun platformPrefersReducedMotion(): Boolean

@Composable
fun rememberReducedMotion(): Boolean = remember { platformPrefersReducedMotion() }
