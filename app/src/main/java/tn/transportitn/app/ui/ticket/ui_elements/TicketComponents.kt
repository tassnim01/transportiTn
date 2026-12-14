package tn.transportitn.app.ui.ticket.ui_elements

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import tn.transportitn.app.R
import tn.transportitn.app.domain.models.PaymentStatus
import tn.transportitn.app.domain.models.TicketStatus
import tn.transportitn.app.ui.theme.BrandOrange
import java.util.Locale
import kotlin.math.abs

@Composable
fun TicketDemoBadge(modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(6.dp), color = BrandOrange, modifier = modifier) {
        Text(
            text = stringResource(R.string.reservation_demo_badge),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun TicketStatusChip(status: TicketStatus) {
    val (bg, textRes) = when (status) {
        TicketStatus.VALID -> Color(0xFF2E7D32).copy(alpha = 0.15f) to R.string.ticket_status_valid
        TicketStatus.USED -> Color(0xFF1976D2).copy(alpha = 0.15f) to R.string.ticket_status_used
        TicketStatus.EXPIRED -> Color(0xFFD32F2F).copy(alpha = 0.15f) to R.string.ticket_status_expired
        TicketStatus.CANCELLED -> Color(0xFF757575).copy(alpha = 0.15f) to R.string.ticket_status_cancelled
    }
    val contentColor = when (status) {
        TicketStatus.VALID -> Color(0xFF2E7D32)
        TicketStatus.USED -> Color(0xFF1976D2)
        TicketStatus.EXPIRED -> Color(0xFFD32F2F)
        TicketStatus.CANCELLED -> Color(0xFF757575)
    }
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = stringResource(textRes).uppercase(Locale.getDefault()),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PaymentStatusChip(status: PaymentStatus) {
    val (bg, textRes) = when (status) {
        PaymentStatus.PENDING -> Color(0xFFED6C02).copy(alpha = 0.15f) to R.string.payment_status_pending
        PaymentStatus.PAID -> Color(0xFF2E7D32).copy(alpha = 0.15f) to R.string.payment_status_paid
        PaymentStatus.CANCELLED -> Color(0xFF757575).copy(alpha = 0.15f) to R.string.ticket_status_cancelled
    }
    val contentColor = when (status) {
        PaymentStatus.PENDING -> Color(0xFFED6C02)
        PaymentStatus.PAID -> Color(0xFF2E7D32)
        PaymentStatus.CANCELLED -> Color(0xFF757575)
    }
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = stringResource(textRes).uppercase(Locale.getDefault()),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/** Rendu Canvas déterministe d'un QR code basé sur le jeton de vérification. */
@Composable
fun QRCodeView(token: String, modifier: Modifier = Modifier) {
    val hash = abs(token.hashCode())
    Canvas(modifier = modifier) {
        val size = size.minDimension
        val cells = 21
        val cellSize = size / cells
        drawRect(color = Color.White)
        
        // Corners (finders)
        val finderSize = 7
        drawFinderPattern(0f, 0f, finderSize * cellSize, cellSize)
        drawFinderPattern((cells - finderSize) * cellSize, 0f, finderSize * cellSize, cellSize)
        drawFinderPattern(0f, (cells - finderSize) * cellSize, finderSize * cellSize, cellSize)

        // Data cells
        for (i in 0 until cells) {
            for (j in 0 until cells) {
                val inTopLeft = i < 8 && j < 8
                val inTopRight = i < 8 && j >= cells - 8
                val inBottomLeft = i >= cells - 8 && j < 8
                if (!inTopLeft && !inTopRight && !inBottomLeft) {
                    val bit = ((hash + i * 31 + j * 17) % 3) == 0
                    if (bit) {
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(j * cellSize, i * cellSize),
                            size = Size(cellSize, cellSize)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawFinderPattern(x: Float, y: Float, totalSize: Float, cellSize: Float) {
    drawRect(Color.Black, topLeft = Offset(x, y), size = Size(totalSize, totalSize))
    drawRect(Color.White, topLeft = Offset(x + cellSize, y + cellSize), size = Size(totalSize - 2 * cellSize, totalSize - 2 * cellSize))
    drawRect(Color.Black, topLeft = Offset(x + 2 * cellSize, y + 2 * cellSize), size = Size(totalSize - 4 * cellSize, totalSize - 4 * cellSize))
}
