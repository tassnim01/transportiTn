package tn.transportitn.app.domain.use_cases

import kotlinx.coroutines.flow.Flow
import tn.transportitn.app.data.repositories.FavoritesRepository
import javax.inject.Inject

class ObserveFavoriteKeysUseCase @Inject constructor(
    private val repository: FavoritesRepository
) {
    operator fun invoke(): Flow<List<String>> = repository.observeFavoriteKeys()
}