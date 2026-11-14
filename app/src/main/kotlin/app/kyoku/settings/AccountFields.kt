package app.kyoku.settings

import androidx.annotation.StringRes
import androidx.compose.ui.text.input.KeyboardType
import app.kyoku.R
import app.kyoku.booru.Booru

private const val GELBOORU_ID = "gelbooru"

internal class AccountFields(
    @StringRes val userLabel: Int,
    val userKeyboard: KeyboardType,
    @StringRes val keyHelp: Int,
)

private val DanbooruFields = AccountFields(R.string.account_username, KeyboardType.Text, R.string.account_key_help_danbooru)

private val GelbooruFields = AccountFields(R.string.account_user_id, KeyboardType.Number, R.string.account_key_help_gelbooru)

internal val Booru.accountFields: AccountFields
    get() = if (id == GELBOORU_ID) GelbooruFields else DanbooruFields

internal val Booru.requiresAccount: Boolean
    get() = id == GELBOORU_ID
