package com.ttstream.plus.domain.usecase.channel

import com.ttstream.plus.domain.model.Channel
import com.ttstream.plus.domain.repository.ChannelRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavoritesUseCase @Inject constructor(
    private val repository: ChannelRepository
) {
    operator fun invoke(): Flow<List<Channel>> =
        repository.getFavoriteChannels()
}