package com.ttstream.plus.domain.usecase.channel

import com.ttstream.plus.domain.repository.ChannelRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: ChannelRepository
) {
    suspend operator fun invoke(channelId: Long) =
        repository.toggleFavorite(channelId)
}