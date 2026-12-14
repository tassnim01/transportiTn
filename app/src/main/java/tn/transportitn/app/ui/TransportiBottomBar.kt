package tn.transportitn.app.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tn.transportitn.app.ui.theme.BrandBlue
import tn.transportitn.app.ui.theme.BrandNavy

/** Barre d'onglets de la maquette : fond blanc, coins hauts arrondis, ombre, onglet actif en bleu gras. */
@Composable
fun TransportiBottomBar(
    items: List<BottomBarItem>,
    isSelected: (BottomBarItem) -> Boolean,
    onItemClick: (BottomBarItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color.White,
        shadowElevation = 16.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp
        ) {
            items.forEach { item ->
                val selected = isSelected(item)
                NavigationBarItem(
                    selected = selected,
                    onClick = { onItemClick(item) },
                    icon = { Icon(item.icon, contentDescription = null) },
                    label = {
                        Text(
                            text = stringResource(item.labelRes),
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandBlue,
                        selectedTextColor = BrandBlue,
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = BrandNavy,
                        unselectedTextColor = BrandNavy
                    )
                )
            }
        }
    }
}
