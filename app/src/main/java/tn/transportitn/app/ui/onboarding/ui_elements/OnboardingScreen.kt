package tn.transportitn.app.ui.onboarding.ui_elements

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.annotation.DrawableRes
import kotlinx.coroutines.launch
import tn.transportitn.app.R
import tn.transportitn.app.ui.onboarding.state_holder.OnboardingState
import tn.transportitn.app.ui.theme.BrandOrange

private enum class OnboardingPage(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int
) {
    TRANSPORT_MODES(R.string.onboarding_title_1, R.string.onboarding_desc_1),
    FIND_STATION(R.string.onboarding_title_2, R.string.onboarding_desc_2),
    NEARBY_STATIONS(R.string.onboarding_title_3, R.string.onboarding_desc_3)
}

@DrawableRes
private fun OnboardingPage.illustrationRes(): Int = when (this) {
    OnboardingPage.TRANSPORT_MODES -> R.drawable.transport_bus
    OnboardingPage.FIND_STATION -> R.drawable.transport_metro
    OnboardingPage.NEARBY_STATIONS -> R.drawable.transport_train
}

/**
 * Présentation de l'application en trois pages.
 * [onFinishClick] enregistre « onboarding vu » ; quand l'état le confirme, [onFinished] ouvre l'accueil.
 */
@Composable
fun OnboardingScreen(
    state: OnboardingState,
    onFinishClick: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(state.isFinished) {
        if (state.isFinished) onFinished()
    }

    val pages = OnboardingPage.entries
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == pages.lastIndex

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(bottom = 16.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { index ->
            OnboardingPageContent(pages[index])
        }

        PageIndicator(
            pageCount = pages.size,
            currentPage = pagerState.currentPage,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                if (isLastPage) {
                    onFinishClick()
                } else {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .height(52.dp)
        ) {
            Text(
                text = stringResource(
                    if (isLastPage) R.string.onboarding_start else R.string.onboarding_next
                ),
                style = MaterialTheme.typography.titleMedium
            )
        }

        // « Passer » disparaît à la dernière page, mais garde sa place pour ne pas faire sauter la mise en page
        if (isLastPage) {
            Spacer(Modifier.height(48.dp))
        } else {
            TextButton(
                onClick = onFinishClick,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(stringResource(R.string.onboarding_skip))
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(page.illustrationRes()),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 280.dp)
        )
        Spacer(Modifier.height(40.dp))
        Text(
            text = stringResource(page.titleRes),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(page.descriptionRes),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PageIndicator(pageCount: Int, currentPage: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            val width = animateDpAsState(if (selected) 24.dp else 8.dp, label = "dot").value
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .size(width = width, height = 8.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) BrandOrange else MaterialTheme.colorScheme.outline
                    )
            )
        }
    }
}
