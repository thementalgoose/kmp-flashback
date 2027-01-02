package tmg.flashback.composeApp.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import flashback.presentation.localisation.generated.resources.Res.string
import flashback.presentation.localisation.generated.resources.settings_experimental
import flashback.presentation.localisation.generated.resources.settings_header_about
import flashback.presentation.localisation.generated.resources.settings_header_appearance
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import tmg.flashback.style.AppTheme
import tmg.flashback.style.ApplicationThemePreview
import tmg.flashback.style.badge.Badge
import tmg.flashback.style.badge.BadgeView
import tmg.flashback.style.input.InputRadio
import tmg.flashback.style.input.InputSwitch
import tmg.flashback.style.modifiers.appearDisabled
import tmg.flashback.style.preview.PreviewTheme
import tmg.flashback.style.text.TextBody2
import tmg.flashback.style.text.TextSection
import tmg.flashback.style.text.TextTitle

private val categoryIconSize: Dp = 24.dp

private val defaultSettingModifier: Modifier
    @Composable
    get() = Modifier
        .clip(RoundedCornerShape(AppTheme.dimens.radiusSmall))
        .background(AppTheme.colors.surfaceContainer3)
        .padding(
            horizontal = AppTheme.dimens.medium,
            vertical = AppTheme.dimens.nsmall
        )

private val defaultHeaderModifier: Modifier
    @Composable
    get() = Modifier
        .padding(
            vertical = AppTheme.dimens.small
        )


fun LazyListScope.PrefSection(
    title: StringResource,
    content: @Composable ColumnScope.() -> Unit
) {
    this.PrefSection(
        title = title,
        key = title.key,
        content = content
    )
}

fun LazyListScope.PrefSection(
    title: StringResource? = null,
    key: String,
    content: @Composable ColumnScope.() -> Unit
) {
    item(key) {
        Column(
            modifier = Modifier.padding(
                start = AppTheme.dimens.medium,
                end = AppTheme.dimens.medium,
                bottom = AppTheme.dimens.small
            ),
            verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.xsmall)
        ) {
            if (title != null) {
                SettingHeader(title = title)
            }
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(AppTheme.dimens.radiusMedium)),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
fun SettingHeader(
    title: StringResource,
    modifier: Modifier = defaultHeaderModifier,
) {
    Box(modifier = modifier) {
        TextSection(
            brand = true,
            text = stringResource(title)
        )
    }
}

@Composable
fun SettingLink(
    item: Setting.Pref,
    itemClicked: (Setting.Pref) -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
) {
    SettingLink(
        item = item,
        isEnabled = isEnabled,
        modifier = modifier
            .clickable(
                role = Role.Button,
                enabled = isEnabled,
                onClick = {
                    itemClicked(item)
                }
            )
            .then(defaultSettingModifier),
        content = { }
    )
}

@Composable
fun SettingColor(
    item: Setting.Color,
    color: Color,
    itemClicked: (Setting.Color) -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
) {
    SettingLink(
        item = Setting.Pref(_id = item.id, title = item.title),
        isEnabled = isEnabled,
        modifier = modifier
            .clickable(
                role = Role.Button,
                enabled = isEnabled,
                onClick = { itemClicked(item) }
            )
            .then(defaultSettingModifier),
        content = {
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 32.dp)
                    .clip(RoundedCornerShape(AppTheme.dimens.radiusSmall))
                    .background(color)
                    .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(AppTheme.dimens.radiusSmall))
            )
        }
    )
}

@Composable
fun SettingRadio(
    item: Setting.Pref,
    itemClicked: (Setting.Pref) -> Unit,
    isChecked: Boolean,
    isEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    SettingLink(
        item = item,
        isEnabled = isEnabled,
        modifier = modifier
            .toggleable(
                value = isChecked,
                role = Role.RadioButton,
                onValueChange = { itemClicked(item) },
                enabled = isEnabled
            )
            .then(defaultSettingModifier),
        content = {
            InputRadio(
                isChecked = isChecked,
            )
        }
    )
}

@Composable
fun SettingSwitch(
    item: Setting.Pref,
    itemClicked: (Setting.Pref) -> Unit,
    isChecked: Boolean,
    isEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    SettingLink(
        item = item,
        isEnabled = isEnabled,
        modifier = modifier
            .toggleable(
                value = isChecked,
                role = Role.Switch,
                onValueChange = { itemClicked(item) },
                enabled = isEnabled
            )
            .then(defaultSettingModifier),
        content = {
            InputSwitch(
                isChecked = isChecked,
            )
        }
    )
}

@Composable
private fun SettingLink(
    item: Setting.Pref,
    isEnabled: Boolean,
    modifier: Modifier,
    content: @Composable () -> Unit = { }
) {
    Row(modifier = modifier
        .appearDisabled(isEnabled)
        .semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
                .padding(end = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextTitle(
                    text = stringResource(resource = item.title),
                    bold = true
                )
                if (item.isBeta) {
                    Spacer(Modifier.width(AppTheme.dimens.small))
                    ExperimentalLabel()
                }
            }
            item.subtitle?.let {
                TextBody2(
                    text = stringResource(resource = it),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                )
            }
            item.subtitleString?.let {
                TextBody2(
                    text = it,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                )
            }
            item.subtitleResolver?.let {
                TextBody2(
                    text = it(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                )
            }
        }
        content()
    }
}

@Composable
fun SettingCategory(
    item: Setting.Category,
    itemClicked: (Setting.Category) -> Unit,
    isEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier
        .clickable(
            role = Role.Button,
            enabled = isEnabled,
            onClick = {
                itemClicked(item)
            }
        )
        .then(defaultSettingModifier)
        .appearDisabled(isEnabled)
        .semantics(mergeDescendants = true) { }
    ) {
        if (item.icon != null) {
            Icon(
                modifier = Modifier
                    .size(categoryIconSize)
                    .align(Alignment.CenterVertically),
                painter = painterResource(resource = item.icon),
                contentDescription = null,
                tint = AppTheme.colors.onSurfaceVariant
            )
        } else {
            Spacer(Modifier.size(categoryIconSize))
        }
        Spacer(Modifier.width(AppTheme.dimens.medium))
        Column(Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextTitle(
                    text = stringResource(resource = item.title),
                    bold = true
                )
                if (item.isBeta) {
                    Spacer(Modifier.width(AppTheme.dimens.small))
                    ExperimentalLabel()
                }
            }
            TextBody2(
                text = stringResource(resource = item.subtitle),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun ExperimentalLabel(
    modifier: Modifier = Modifier
) {
    BadgeView(
        model = Badge(label = stringResource(string.settings_experimental)),
        modifier = modifier
    )
}


@PreviewTheme
@Composable
private fun PreviewCompleteSection() {
    ApplicationThemePreview {
        LazyColumn(
            modifier = Modifier.fillMaxWidth()
        ) {
            PrefSection(
                title = string.settings_header_appearance,
                content = {
                    SettingLink(
                        item = Settings.Theme.ThemeMaterialYou.copy(isEnabled = false),
                        itemClicked = { }
                    )
                    SettingCategory(
                        item = Settings.AboutCategory,
                        itemClicked = { }
                    )
                }
            )
            PrefSection(
                title = string.settings_header_about,
                content = {
                    SettingRadio(
                        item = Settings.DarkMode.DarkModeDark,
                        itemClicked = { },
                        isChecked = false
                    )
                    SettingRadio(
                        item = Settings.DarkMode.DarkModeLight,
                        itemClicked = { },
                        isChecked = true
                    )
                }
            )
        }
    }
}

@PreviewTheme
@Composable
private fun PreviewHeader() {
    ApplicationThemePreview {
        SettingHeader(string.settings_header_appearance)
    }
}


@PreviewTheme
@Composable
private fun PreviewCategory() {
    ApplicationThemePreview {
        SettingCategory(
            item = Settings.AboutCategory,
            itemClicked = { }
        )
    }
}

@PreviewTheme
@Composable
private fun PreviewCategoryBeta() {
    ApplicationThemePreview {
        SettingCategory(
            item = Settings.AboutCategory.copy(isBeta = true),
            itemClicked = { }
        )
    }
}


@PreviewTheme
@Composable
private fun PreviewCategoryDisabled() {
    ApplicationThemePreview {
        SettingCategory(
            item = Settings.AboutCategory.copy(isEnabled = false),
            itemClicked = { }
        )
    }
}

@PreviewTheme
@Composable
private fun PreviewCategoryNoIcon() {
    ApplicationThemePreview {
        SettingCategory(
            item = Settings.NotificationsUpcomingCategory,
            itemClicked = { }
        )
    }
}

@PreviewTheme
@Composable
private fun PreviewLink() {
    ApplicationThemePreview {
        SettingLink(
            item = Settings.DarkMode.DarkModeAuto,
            itemClicked = { }
        )
    }
}

@PreviewTheme
@Composable
private fun PreviewLinkNoSubtitle() {
    ApplicationThemePreview {
        SettingSwitch(
            item = Settings.DarkMode.DarkModeAuto.copy(subtitle = null),
            itemClicked = { },
            isChecked = true
        )
    }
}

@PreviewTheme
@Composable
private fun PreviewLinkRadioOption() {
    ApplicationThemePreview {
        Column {
            SettingRadio(
                item = Settings.DarkMode.DarkModeDark,
                itemClicked = { },
                isChecked = false
            )
            SettingRadio(
                item = Settings.DarkMode.DarkModeLight,
                itemClicked = { },
                isChecked = true
            )
        }
    }
}

@PreviewTheme
@Composable
private fun PreviewLinkSwitch() {
    ApplicationThemePreview {
        Column {
            SettingSwitch(
                item = Settings.DarkMode.DarkModeDark,
                itemClicked = { },
                isChecked = false
            )
            SettingSwitch(
                item = Settings.DarkMode.DarkModeLight,
                itemClicked = { },
                isChecked = true
            )
        }
    }
}

@PreviewTheme
@Composable
private fun PreviewLinkBeta() {
    ApplicationThemePreview {
        SettingLink(
            item = Settings.Theme.ThemeMaterialYou.copy(isBeta = true),
            itemClicked = { }
        )
    }
}

@PreviewTheme
@Composable
private fun PreviewLinkDisabled() {
    ApplicationThemePreview {
        SettingLink(
            item = Settings.Theme.ThemeMaterialYou.copy(isEnabled = false),
            itemClicked = { }
        )
    }
}

@PreviewTheme
@Composable
private fun PreviewColor() {
    ApplicationThemePreview {
        SettingColor(
            item = Settings.Theme.CustomPrimary,
            color = Color(0xFF0274D1),
            itemClicked = { }
        )
    }
}
