package com.mse.expensesplit.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import com.mse.expensesplit.data.Expense
import com.mse.expensesplit.data.Group
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.data.Member
import com.mse.expensesplit.data.SettlementCalculator
import com.mse.expensesplit.ui.components.NumberInput
import com.mse.expensesplit.ui.components.PrimaryButton
import com.mse.expensesplit.ui.components.SecondaryButton
import com.mse.expensesplit.ui.components.SelectInput
import com.mse.expensesplit.ui.components.TextInput
import com.mse.expensesplit.ui.theme.Dimens
import java.text.NumberFormat
import java.util.Locale

private enum class GroupPage {
    Receipt,
    AddExpense
}

/**
 * One open group. The reference uses two LTR screens: Add expense and Receipt.
 * Persian member names and Persian digits are accepted as field content.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupScreen(
    groupId: String,
    onBack: () -> Unit = {}
) {
    val group = GroupStore.groupById(groupId)
    var page by rememberSaveable {
        mutableStateOf(
            if (group?.expenses.isNullOrEmpty()) GroupPage.AddExpense.name else GroupPage.Receipt.name
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        if (group == null) {
            MissingGroup(onBack = onBack)
        } else if (page == GroupPage.AddExpense.name) {
            AddExpensePage(
                group = group,
                onBack = {
                    if (group.expenses.isEmpty()) onBack() else page = GroupPage.Receipt.name
                },
                onSaved = { page = GroupPage.Receipt.name }
            )
        } else {
            ReceiptPage(
                group = group,
                onBack = onBack,
                onAddExpense = { page = GroupPage.AddExpense.name }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MissingGroup(onBack: () -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = { Text("Group") },
                navigationIcon = { BackButton(onBack) },
                colors = barColors()
            )
        }
    ) { padding ->
        Text(
            text = "Group not found",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .padding(padding)
                .padding(Dimens.ScreenPadding)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExpensePage(
    group: Group,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var amountText by rememberSaveable { mutableStateOf("0") }
    var payerId by rememberSaveable { mutableStateOf<String?>(null) }
    var participantIds by rememberSaveable { mutableStateOf(listOf<String>()) }
    var memberName by rememberSaveable { mutableStateOf("") }

    var titleError by rememberSaveable { mutableStateOf<String?>(null) }
    var amountError by rememberSaveable { mutableStateOf<String?>(null) }
    var payerError by rememberSaveable { mutableStateOf<String?>(null) }
    var participantError by rememberSaveable { mutableStateOf<String?>(null) }
    var memberError by rememberSaveable { mutableStateOf<String?>(null) }
    var showExpenseErrors by rememberSaveable { mutableStateOf(false) }

    val members = group.members
    val optionById = remember(members) { members.associate { it.id to memberOptionLabel(it, members) } }
    val idByOption = remember(optionById) { optionById.entries.associate { (id, label) -> label to id } }
    val selectedPayer = payerId?.let { optionById[it] }
    val hasMembers = members.isNotEmpty()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = screenInsets(),
        topBar = {
            TopAppBar(
                title = { Text("Add expense") },
                navigationIcon = { BackButton(onBack) },
                colors = barColors()
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(Dimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingSm)
        ) {
            Text(
                text = group.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = Dimens.spacingSm)
            )

            ErrorOutline(show = titleError != null) {
                TextInput(
                    label = "Expense title",
                    value = title,
                    onValueChange = {
                        title = it
                        if (showExpenseErrors) titleError = titleErrorOf(it)
                    }
                )
            }
            FieldError(titleError)

            ErrorOutline(show = amountError != null) {
                NumberInput(
                    label = "Amount (tomans)",
                    value = amountText,
                    onValueChange = { raw ->
                        // NumberInput already accepted these characters as digits,
                        // including Persian and Arabic decimal digits.
                        amountText = normalizeDecimalDigits(raw)
                        if (showExpenseErrors) amountError = amountErrorOf(amountText)
                    }
                )
            }
            FieldError(amountError)

            ErrorOutline(show = payerError != null) {
                SelectInput(
                    label = "Payer",
                    options = members.map { optionById.getValue(it.id) },
                    selectedOption = selectedPayer,
                    onOptionSelected = { label ->
                        payerId = idByOption[label]
                        if (showExpenseErrors) payerError = payerErrorOf(payerId, members)
                    },
                    enabled = hasMembers
                )
            }
            FieldError(payerError)

            Text(
                text = "Split among",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = Dimens.spacingSm)
            )
            Text(
                text = if (hasMembers) {
                    "Split equally among selected members."
                } else {
                    "Add at least one member first."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            members.forEach { member ->
                ParticipantRow(
                    label = member.name,
                    checked = member.id in participantIds,
                    error = participantError != null,
                    onCheckedChange = { checked ->
                        participantIds = if (checked) {
                            members.map { it.id }.filter { it == member.id || it in participantIds }
                        } else {
                            participantIds.filterNot { it == member.id }
                        }
                        if (showExpenseErrors) participantError = participantErrorOf(participantIds)
                    }
                )
            }
            FieldError(participantError)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Dimens.spacingSm),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ErrorOutline(
                    show = memberError != null,
                    modifier = Modifier.weight(1f)
                ) {
                    TextInput(
                        label = "Member name",
                        value = memberName,
                        onValueChange = {
                            memberName = it
                            if (memberError != null) memberError = null
                        }
                    )
                }
                SecondaryButton(
                    text = "Add member",
                    onClick = {
                        val trimmed = memberName.trim()
                        if (trimmed.isEmpty()) {
                            memberError = "Enter a name to add a member."
                        } else {
                            GroupStore.addMember(group.id, trimmed)
                            memberName = ""
                            memberError = null
                        }
                    }
                )
            }
            FieldError(memberError)

            PrimaryButton(
                text = "Save expense",
                onClick = {
                    val nextTitle = titleErrorOf(title)
                    val nextAmount = amountErrorOf(amountText)
                    val nextPayer = if (hasMembers) payerErrorOf(payerId, members) else null
                    val nextParticipants = if (hasMembers) participantErrorOf(participantIds) else null
                    titleError = nextTitle
                    amountError = nextAmount
                    payerError = nextPayer
                    participantError = nextParticipants
                    showExpenseErrors = true
                    if (!hasMembers || nextTitle != null || nextAmount != null || nextPayer != null || nextParticipants != null) {
                        return@PrimaryButton
                    }
                    val amount = parseWholeAmount(amountText) ?: return@PrimaryButton
                    val paidBy = payerId ?: return@PrimaryButton
                    GroupStore.addExpense(
                        group.id,
                        Expense(
                            title = title.trim(),
                            amount = amount,
                            paidById = paidBy,
                            participantIds = members.map { it.id }.filter { it in participantIds }
                        )
                    )
                    title = ""
                    amountText = "0"
                    payerId = null
                    participantIds = emptyList()
                    showExpenseErrors = false
                    titleError = null
                    amountError = null
                    payerError = null
                    participantError = null
                    onSaved()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Dimens.spacingLg)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReceiptPage(
    group: Group,
    onBack: () -> Unit,
    onAddExpense: () -> Unit
) {
    val transfers = SettlementCalculator.calculateTransfers(group.members, group.expenses)
    val membersById = group.members.associateBy { it.id }
    val total = group.expenses.sumOf { it.amount }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = screenInsets(),
        topBar = {
            TopAppBar(
                title = { Text("Receipt") },
                navigationIcon = { BackButton(onBack) },
                colors = barColors()
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(Dimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingSm)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.spacingMd),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spacingXs)
                ) {
                    Text(text = group.name, style = MaterialTheme.typography.titleMedium)
                    Text(text = "Total spent", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "${formatTomans(total)} tomans",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            Text(
                text = "Expenses",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = Dimens.spacingSm)
            )
            if (group.expenses.isEmpty()) {
                Text(
                    text = "No expenses yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                group.expenses.forEach { expense ->
                    val payerName = membersById[expense.paidById]?.name ?: "Unknown"
                    ReceiptCard {
                        AdaptiveAmountRow(
                            title = expense.title,
                            detail = "Paid by $payerName · ${participantCountLabel(expense.participantIds.size)}",
                            amount = "${formatTomans(expense.amount)} tomans",
                            amountColor = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Text(
                text = "Who pays whom",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = Dimens.spacingSm)
            )
            Text(
                text = "Payments that settle all balances.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (group.expenses.isEmpty()) {
                Text(
                    text = "Settlement appears after an expense is saved.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (transfers.isEmpty()) {
                Text(
                    text = "No payments needed. Everyone is settled.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                transfers.forEach { transfer ->
                    val fromName = membersById[transfer.fromId]?.name ?: "Unknown"
                    val toName = membersById[transfer.toId]?.name ?: "Unknown"
                    ReceiptCard {
                        AdaptiveAmountRow(
                            title = "$fromName pays $toName",
                            detail = null,
                            amount = "${formatTomans(transfer.amount)} tomans",
                            amountColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            PrimaryButton(
                text = "Add expense",
                onClick = onAddExpense,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Dimens.spacingLg)
            )
        }
    }
}

@Composable
private fun ParticipantRow(
    label: String,
    checked: Boolean,
    error: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSm)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = if (error) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                checkmarkColor = MaterialTheme.colorScheme.onPrimary
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ReceiptCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(modifier = Modifier.padding(Dimens.spacingMd)) {
            content()
        }
    }
}

/**
 * Locked inputs draw OutlinedTextField colors from the theme and expose no
 * error parameter. Around one invalid field, the screen points the existing
 * outline and label colors at the theme error color. No extra border or
 * padding is added, so the field keeps its normal bounds and label cutout.
 */
@Composable
private fun ErrorOutline(
    show: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val base = MaterialTheme.colorScheme
    val colors = if (show) {
        base.copy(
            primary = base.error,
            outline = base.error,
            onSurfaceVariant = base.error
        )
    } else {
        base
    }
    MaterialTheme(
        colorScheme = colors,
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes
    ) {
        Box(modifier = modifier) {
            content()
        }
    }
}

@Composable
private fun FieldError(message: String?) {
    if (message != null) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(start = Dimens.spacingSm)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BackButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back"
        )
    }
}

/**
 * Side-by-side while the description still has room. When the amount would
 * leave the description narrower than the amount, the amount moves below.
 */
@Composable
private fun AdaptiveAmountRow(
    title: String,
    detail: String?,
    amount: String,
    amountColor: androidx.compose.ui.graphics.Color
) {
    val description = @Composable {
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacingXs)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (detail != null) {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
    val amountText = @Composable {
        Text(
            text = amount,
            style = MaterialTheme.typography.bodyLarge,
            color = amountColor
        )
    }
    val textMeasurer = rememberTextMeasurer()
    val amountStyle = MaterialTheme.typography.bodyLarge
    val density = LocalDensity.current
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val amountWidth = with(density) {
            textMeasurer.measure(
                text = amount,
                style = amountStyle,
                constraints = Constraints(maxWidth = constraints.maxWidth)
            ).size.width.toDp()
        }
        val gap = Dimens.spacingMd
        val stacked = maxWidth < amountWidth + gap + amountWidth
        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacingXs)) {
                description()
                amountText()
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) { description() }
                amountText()
            }
        }
    }
}

@Composable
private fun screenInsets(): WindowInsets =
    ScaffoldDefaults.contentWindowInsets.exclude(WindowInsets.navigationBars)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun barColors() = TopAppBarDefaults.topAppBarColors(
    containerColor = MaterialTheme.colorScheme.surface,
    titleContentColor = MaterialTheme.colorScheme.onSurface,
    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
)

private fun titleErrorOf(title: String): String? =
    if (title.trim().isEmpty()) "Enter an expense title." else null

private fun amountErrorOf(amountText: String): String? {
    val amount = parseWholeAmount(amountText)
    return if (amount == null || amount <= 0L) {
        "Enter a whole amount greater than zero."
    } else {
        null
    }
}

private fun payerErrorOf(payerId: String?, members: List<Member>): String? =
    if (payerId == null || members.none { it.id == payerId }) "Select who paid." else null

private fun participantErrorOf(participantIds: List<String>): String? =
    if (participantIds.isEmpty()) "Select at least one participant." else null

private fun participantCountLabel(count: Int): String =
    if (count == 1) "1 participant" else "$count participants"

private fun parseWholeAmount(raw: String): Long? {
    val digits = normalizeDecimalDigits(raw).filter { it in '0'..'9' }
    if (digits.isEmpty()) return null
    return digits.toLongOrNull()
}

private fun normalizeDecimalDigits(raw: String): String {
    val persian = "۰۱۲۳۴۵۶۷۸۹"
    val arabic = "٠١٢٣٤٥٦٧٨٩"
    return buildString(raw.length) {
        for (char in raw) {
            val persianIndex = persian.indexOf(char)
            val arabicIndex = arabic.indexOf(char)
            append(
                when {
                    persianIndex >= 0 -> '0' + persianIndex
                    arabicIndex >= 0 -> '0' + arabicIndex
                    else -> char
                }
            )
        }
    }
}

private fun memberOptionLabel(member: Member, members: List<Member>): String {
    val duplicate = members.count { it.name == member.name } > 1
    return if (duplicate) "${member.name} (${member.id.take(4)})" else member.name
}

private fun formatTomans(amount: Long): String =
    NumberFormat.getIntegerInstance(Locale.US).format(amount)
