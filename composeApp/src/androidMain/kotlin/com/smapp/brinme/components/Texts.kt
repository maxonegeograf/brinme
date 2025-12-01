package com.smapp.brinme.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smapp.brinme.utils.getItemFromStatistics
import com.smapp.brinme.utils.getScoreFromList
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun WelcomeText() {
    val welcomeMessage = buildAnnotatedString {
        append(stringResource(Res.string.welcome_to))
        withStyle(
            style = SpanStyle(color = MaterialTheme.colorScheme.primary)
        ) {
            append(stringResource(Res.string.hh))
        }
    }

    Text(
        text = welcomeMessage,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(vertical = 10.dp)
    )
}

@Composable
fun HelloText(name: String) {
    val helloMessage = buildAnnotatedString {
        append(stringResource(Res.string.hello) + ", ")
        withStyle(
            style = SpanStyle(color = MaterialTheme.colorScheme.primary)
        ) {
            append(name)
        }
    }

    Text(
        text = helloMessage,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
fun PlaceholderText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun XText() {
    Text(
        text = "x",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 8.dp)
    )
}

@Composable
fun ProfileStatistics(statistics: List<Int>) {
    Text(
        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
        text = stringResource(Res.string.statistics),
        style = MaterialTheme.typography.displayMedium,
        color = MaterialTheme.colorScheme.onBackground
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        StatisticsItem(
            icon = { CarIcon() },
            value = getItemFromStatistics(statistics, 0),
            label = stringResource(Res.string.hikes),
            Modifier.weight(1f)
        )

        StatisticsItem(
            icon = { PeopleIcon() },
            value = getItemFromStatistics(statistics, 1),
            label = stringResource(Res.string.passengers),
            Modifier.weight(1f)
        )

        StatisticsItem(
            icon = { PackageIcon() },
            value = getItemFromStatistics(statistics, 2),
            label = stringResource(Res.string.packages),
            Modifier.weight(1f)
        )
    }
}

@Composable
fun StatisticsItem(
    icon: @Composable () -> Unit,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally)
    {
        icon()

        Text(
            text = label,
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = value,
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ProfileScoreReviews(scores: List<Int>, reviews: List<String>) {
    val annotatedText = buildAnnotatedString {
        withStyle(
            style = SpanStyle(MaterialTheme.colorScheme.onBackground, 20.sp)
        ) {
            append(getScoreFromList(scores))
        }
        withStyle(
            style = SpanStyle(MaterialTheme.colorScheme.onSurfaceVariant)
        ) {
            append("/5")
        }
    }

    Text(
        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
        text = stringResource(Res.string.score_and_reviews),
        style = MaterialTheme.typography.displayMedium,
        color = MaterialTheme.colorScheme.onBackground
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        val rating =
            if (scores.isNotEmpty()) String.format("%.1f", scores.average()).toDouble()
            else 0.0

        repeat(5) { index ->
            PartialStarIcon((rating - index).coerceIn(0.0, 1.0).toFloat(), 20.dp)
        }

        Text(
            modifier = Modifier.padding(start = 8.dp),
            text = annotatedText,
            style = MaterialTheme.typography.titleSmall
        )
    }

    LinkListButton(reviews.size, stringResource(Res.string.reviews_button)) { }
}

@Composable
fun NoItemsText(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        InfoIcon()

        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Composable
fun TermsText() {
    val uriHandler = LocalUriHandler.current
    val annotatedString = buildAnnotatedString {
        append(stringResource(Res.string.agree_text))

        pushStringAnnotation(tag = "terms", annotation = stringResource(Res.string.terms_and_conditions_link))
        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary)) {
            append(stringResource(Res.string.terms_and_conditions))
        }
        pop()

        append(stringResource(Res.string.and_text))

        pushStringAnnotation(tag = "privacy", annotation = stringResource(Res.string.privacy_policy_link))
        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary)) {
            append(stringResource(Res.string.privacy_policy))
        }
        pop()
    }

    ClickableText(
        modifier = Modifier.padding(end = 16.dp),
        text = annotatedString,
        style = MaterialTheme.typography.displaySmall.copy(color = MaterialTheme.colorScheme.onSurface),
        onClick = { offset ->
            annotatedString.getStringAnnotations(start = offset, end = offset)
                .firstOrNull()?.let { annotation ->
                    uriHandler.openUri(annotation.item)
                }
        }
    )
}
