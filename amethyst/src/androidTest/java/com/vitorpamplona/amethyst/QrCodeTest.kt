/**
 * Copyright (c) 2024 Vitor Pamplona
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in
 * the Software without restriction, including without limitation the rights to use,
 * copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the
 * Software, and to permit persons to whom the Software is furnished to do so,
 * subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS
 * FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR
 * COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN
 * AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
 * WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package com.vitorpamplona.amethyst

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.core.graphics.toColor
import com.vitorpamplona.amethyst.ui.qrcode.QrCodeDrawer
import org.junit.Rule
import org.junit.Test

class QrCodeTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testDarkColorSchemeDoesNotInfluenceQrCode() {
        val tag = "QrCodeDrawer"
        composeTestRule.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                QrCodeDrawer(
                    contents = "Test QR data",
                    modifier = Modifier.testTag(tag),
                )
            }
        }

        val pixelMap =
            composeTestRule
                .onNodeWithTag(tag)
                .captureToImage()
                .toPixelMap()

        val allPixelsSequence =
            sequence {
                for (y in 0 until pixelMap.height) {
                    for (x in 0 until pixelMap.width) {
                        yield(pixelMap[x, y].toArgb())
                    }
                }
            }

        val commonPixels = // get the most occurring pixels
            allPixelsSequence
                .groupBy { it }
                .toList()
                .sortedByDescending { (_, pixels) -> pixels.size }
                .map { (color, _) -> color.toColor() }

        val backgroundColor = pixelMap[3, 3].toArgb() // get a border color - should be background
        assert(backgroundColor.toColor().luminance() >= 0.9f)

        assert(commonPixels.size >= 2)
        val (firstColor, secondColor) = commonPixels
        // The visual presentation of text and images of text has a contrast ratio of at least 7:1
        assert(contrastRatio(firstColor.luminance(), secondColor.luminance()) >= 7f)
    }

    // Calculate WCAG contrast ratio.
    // Documentation: https://www.w3.org/TR/WCAG21/#dfn-contrast-ratio
    fun contrastRatio(
        l1: Float,
        l2: Float,
    ): Float {
        val (maxL, minL) = if (l1 >= l2) l1 to l2 else l2 to l1
        return (maxL + 0.05f) / (minL + 0.05f)
    }
}
