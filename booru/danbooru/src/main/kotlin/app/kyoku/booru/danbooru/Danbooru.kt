package app.kyoku.booru.danbooru

import app.kyoku.booru.Booru
import app.kyoku.booru.Credentials
import app.kyoku.booru.Note
import app.kyoku.booru.Post
import app.kyoku.booru.PostOrder
import app.kyoku.booru.PostQuery
import app.kyoku.booru.Social
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import app.kyoku.booru.TagProfile
import app.kyoku.booru.TagSuggestion
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.builtins.ListSerializer
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient

class Danbooru(
    httpClient: OkHttpClient,
    credentials: () -> Credentials? = { null },
    private val baseUrl: HttpUrl = DEFAULT_URL.toHttpUrl(),
    override val id: String = "danbooru",
    override val name: String = "Danbooru",
) : Booru {
    private val api = DanbooruApi(httpClient, credentials, baseUrl)

    override val social: Social = DanbooruSocial(api)

    suspend fun probe() {
        api.get("posts.json", ListSerializer(DanbooruPost.serializer()), "limit" to "1")
    }

    override suspend fun suggestTags(prefix: String): List<TagSuggestion> = api.suggestTags(prefix)

    override suspend fun posts(query: PostQuery, page: Int): List<Post> {
        val tags = listOf(query.tags, ratingFilterOf(query.ratings), orderTagOf(query.order))
            .filter(String::isNotBlank)
            .joinToString(" ")
        return api.get(
            path = "posts.json",
            deserializer = ListSerializer(DanbooruPost.serializer()),
            "tags" to tags,
            "page" to page.toString(),
            "limit" to PAGE_SIZE.toString(),
        ).mapNotNull { it.toPost(baseUrl) }
    }

    override suspend fun notes(post: Post): List<Note> = api.get(
        path = "notes.json",
        deserializer = ListSerializer(DanbooruNote.serializer()),
        "search[post_id]" to post.id.toString(),
        "search[is_active]" to "true",
        "limit" to NOTE_LIMIT.toString(),
    ).map(DanbooruNote::toNote)

    override suspend fun tagProfile(tag: Tag): TagProfile = coroutineScope {
        val otherNames = async { otherNamesOf(tag) }
        val postCount = async {
            api.get("tags.json", ListSerializer(DanbooruTag.serializer()), "search[name]" to tag.name)
                .firstOrNull()?.postCount
        }
        TagProfile(tag = tag, otherNames = otherNames.await(), postCount = postCount.await())
    }

    private suspend fun otherNamesOf(tag: Tag): List<String> = when (tag.category) {
        TagCategory.Artist ->
            api.get("artists.json", ListSerializer(DanbooruArtist.serializer()), "search[name]" to tag.name)
                .firstOrNull()?.otherNames
        else ->
            api.get("wiki_pages.json", ListSerializer(DanbooruWikiPage.serializer()), "search[title]" to tag.name)
                .firstOrNull()?.otherNames
    }.orEmpty()

    private fun orderTagOf(order: PostOrder): String = when (order) {
        PostOrder.Newest -> ""
        PostOrder.Popular -> "order:score"
    }

    private companion object {
        const val DEFAULT_URL = "https://danbooru.donmai.us"
        const val PAGE_SIZE = 40
        const val NOTE_LIMIT = 200
    }
}
