package app.kyoku.tag

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kyoku.booru.Booru
import app.kyoku.booru.Tag
import app.kyoku.booru.TagProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TagViewModel(private val booru: Booru, tag: Tag) : ViewModel() {
    private val mutableProfile = MutableStateFlow(TagProfile(tag))
    val profile: StateFlow<TagProfile> = mutableProfile.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching { booru.tagProfile(tag) }.onSuccess { mutableProfile.value = it }
        }
    }
}
