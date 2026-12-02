package app.kyoku.store

import app.kyoku.booru.MediaKind
import app.kyoku.booru.Post
import app.kyoku.booru.Rating
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File
import java.time.Instant

data class SavedPost(
    val sourceId: String,
    val post: Post,
    val savedAt: Long,
    val thumbnailFile: String? = null,
    val mediaFile: String? = null,
) {
    val key: String get() = keyOf(sourceId, post.id)
}

fun keyOf(sourceId: String, postId: Long): String = "$sourceId/$postId"

class LocalFavorites(private val file: File) {
    private val saved = MutableStateFlow<List<SavedPost>?>(null)
    private val mutex = Mutex()

    val posts: StateFlow<List<SavedPost>?> = saved.asStateFlow()

    suspend fun all(): List<SavedPost> = saved.value ?: mutex.withLock { saved.value ?: read().also { saved.value = it } }

    suspend fun save(post: SavedPost) = edit { current -> listOf(post) + current.filterNot { it.key == post.key } }

    suspend fun update(key: String, transform: (SavedPost) -> SavedPost) = edit { current ->
        current.map { if (it.key == key) transform(it) else it }
    }

    suspend fun remove(key: String): SavedPost? {
        var removed: SavedPost? = null
        edit { current ->
            removed = current.firstOrNull { it.key == key }
            current.filterNot { it.key == key }
        }
        return removed
    }

    private suspend fun edit(change: (List<SavedPost>) -> List<SavedPost>) {
        all()
        mutex.withLock {
            val next = change(saved.value.orEmpty())
            saved.update { next }
            write(next)
        }
    }

    private suspend fun read(): List<SavedPost> = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext emptyList()
        runCatching { json.decodeFromString(ListSerializer(StoredSave.serializer()), file.readText()) }
            .getOrDefault(emptyList())
            .map(StoredSave::toSavedPost)
    }

    private suspend fun write(posts: List<SavedPost>) = withContext(Dispatchers.IO) {
        val temporary = File(file.parentFile, "${file.name}.tmp")
        temporary.writeText(json.encodeToString(ListSerializer(StoredSave.serializer()), posts.map(::StoredSave)))
        if (!temporary.renameTo(file)) {
            file.delete()
            temporary.renameTo(file)
        }
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}

@Serializable
private class StoredTag(val name: String, val category: String)

@Serializable
private class StoredSave(
    val sourceId: String,
    val savedAt: Long,
    val thumbnailFile: String? = null,
    val mediaFile: String? = null,
    val id: Long,
    val pageUrl: String,
    val rating: String,
    val media: String,
    val tags: List<StoredTag>,
    val score: Int,
    val upvotes: Int,
    val downvotes: Int,
    val favorites: Int? = null,
    val width: Int,
    val height: Int,
    val fileSize: Long? = null,
    val fileExtension: String,
    val source: String? = null,
    val createdAt: Long? = null,
    val parentId: Long? = null,
    val hasChildren: Boolean,
    val hasNotes: Boolean,
    val previewUrl: String,
    val sampleUrl: String,
    val originalUrl: String,
) {
    constructor(saved: SavedPost) : this(
        sourceId = saved.sourceId,
        savedAt = saved.savedAt,
        thumbnailFile = saved.thumbnailFile,
        mediaFile = saved.mediaFile,
        id = saved.post.id,
        pageUrl = saved.post.pageUrl,
        rating = saved.post.rating.name,
        media = saved.post.media.name,
        tags = saved.post.tags.map { StoredTag(it.name, it.category.name) },
        score = saved.post.score,
        upvotes = saved.post.upvotes,
        downvotes = saved.post.downvotes,
        favorites = saved.post.favorites,
        width = saved.post.width,
        height = saved.post.height,
        fileSize = saved.post.fileSize,
        fileExtension = saved.post.fileExtension,
        source = saved.post.source,
        createdAt = saved.post.createdAt?.toEpochMilli(),
        parentId = saved.post.parentId,
        hasChildren = saved.post.hasChildren,
        hasNotes = saved.post.hasNotes,
        previewUrl = saved.post.previewUrl,
        sampleUrl = saved.post.sampleUrl,
        originalUrl = saved.post.originalUrl,
    )

    fun toSavedPost() = SavedPost(
        sourceId = sourceId,
        savedAt = savedAt,
        thumbnailFile = thumbnailFile,
        mediaFile = mediaFile,
        post = Post(
            id = id,
            pageUrl = pageUrl,
            rating = Rating.entries.firstOrNull { it.name == rating } ?: Rating.Explicit,
            media = MediaKind.entries.firstOrNull { it.name == media } ?: MediaKind.Image,
            tags = tags.map { tag -> Tag(tag.name, TagCategory.entries.firstOrNull { it.name == tag.category } ?: TagCategory.General) },
            score = score,
            upvotes = upvotes,
            downvotes = downvotes,
            favorites = favorites,
            width = width,
            height = height,
            fileSize = fileSize,
            fileExtension = fileExtension,
            source = source,
            createdAt = createdAt?.let(Instant::ofEpochMilli),
            parentId = parentId,
            hasChildren = hasChildren,
            hasNotes = hasNotes,
            previewUrl = previewUrl,
            sampleUrl = sampleUrl,
            originalUrl = originalUrl,
        ),
    )
}
