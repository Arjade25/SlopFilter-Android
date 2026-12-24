package io.github.arjade25.slopfilter.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import io.github.arjade25.slopfilter.domain.KeywordMatcher
import io.github.arjade25.slopfilter.domain.ReelTextParser
import io.github.arjade25.slopfilter.domain.UserRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

private val Context.settingsStore by preferencesDataStore(name = "settings")

/** Single place the UI and the accessibility service read and write the user's rules. */
class RulesRepository(private val context: Context, private val dao: RulesDao) {

    private object Keys {
        val FILTER_ENABLED = booleanPreferencesKey("filter_enabled")
        val HIDE_AI_LABELLED = booleanPreferencesKey("hide_ai_labelled")
        val DISCLOSURE_ACCEPTED = booleanPreferencesKey("disclosure_accepted")
    }

    private val prefs: Flow<Preferences> = context.settingsStore.data

    val disclosureAccepted: Flow<Boolean> = prefs.map { it[Keys.DISCLOSURE_ACCEPTED] ?: false }

    val rules: Flow<UserRules> = combine(prefs, dao.blockedCreators(), dao.keywords()) { p, creators, keywords ->
        UserRules(
            filterEnabled = p[Keys.FILTER_ENABLED] ?: true,
            hideAiLabelled = p[Keys.HIDE_AI_LABELLED] ?: false,
            blockedHandles = creators.map { it.handle }.toSet(),
            keywords = keywords.map { it.keyword }.toSet(),
        )
    }

    val blockedCreators: Flow<List<BlockedCreator>> = dao.blockedCreators()
    val keywords: Flow<List<KeywordRule>> = dao.keywords()

    suspend fun setDisclosureAccepted(accepted: Boolean) =
        context.settingsStore.edit { it[Keys.DISCLOSURE_ACCEPTED] = accepted }

    suspend fun setFilterEnabled(enabled: Boolean) =
        context.settingsStore.edit { it[Keys.FILTER_ENABLED] = enabled }

    suspend fun setHideAiLabelled(enabled: Boolean) =
        context.settingsStore.edit { it[Keys.HIDE_AI_LABELLED] = enabled }

    suspend fun blockCreator(rawHandle: String) {
        val handle = ReelTextParser.normalizeHandle(rawHandle)
        if (handle.isNotEmpty()) dao.addCreator(BlockedCreator(handle))
    }

    suspend fun unblockCreator(handle: String) = dao.removeCreator(handle)

    suspend fun addKeyword(raw: String) {
        val keyword = KeywordMatcher.normalize(raw)
        if (keyword.isNotEmpty() && keyword != "#" && keyword != "*") dao.addKeyword(KeywordRule(keyword))
    }

    suspend fun removeKeyword(keyword: String) = dao.removeKeyword(keyword)
}
