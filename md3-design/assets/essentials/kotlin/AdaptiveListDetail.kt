// MIT License — Copyright (c) 2025 Sameera Sandakelum (pattern inspiration: sameerasw/essentials)
// Rewritten and state-hoisted for the md3-design optional Essentials patterns.
// See NOTICE.md in this directory for the full license text.
package __PACKAGE__.ui.essentials

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Optional adaptive list/detail scaffold. Below 840dp it shows either the list
 * or the detail (the caller owns navigation); at 840dp and wider it shows both
 * panes with a 360dp list column constrained to 280..420dp.
 *
 * Use only for an explicitly requested Essentials-style adaptive layout.
 */
@Composable
fun AdaptiveListDetail(
    hasDetail: Boolean,
    modifier: Modifier = Modifier,
    list: @Composable () -> Unit,
    detail: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val wide = maxWidth >= 840.dp
        if (wide) {
            Row(Modifier.fillMaxSize()) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .widthIn(min = 280.dp, max = 420.dp)
                        .fillMaxHeight()
                        .weight(0.36f, fill = false),
                ) {
                    list()
                }
                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    detail()
                }
            }
        } else if (hasDetail) {
            detail()
        } else {
            list()
        }
    }
}
