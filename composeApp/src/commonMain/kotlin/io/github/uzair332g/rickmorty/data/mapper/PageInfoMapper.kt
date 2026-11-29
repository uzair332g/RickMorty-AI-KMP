package io.github.uzair332g.rickmorty.data.mapper

import io.github.uzair332g.rickmorty.data.remote.dto.PageInfoDto
import io.ktor.http.Url

/** Page number from the API's `next` link, or null on the last page. */
fun PageInfoDto.nextPageNumber(): Int? =
    next?.let { Url(it).parameters["page"]?.toIntOrNull() }
